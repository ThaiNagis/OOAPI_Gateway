package vn.edu.ctu.news_gateway.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import vn.edu.ctu.news_gateway.dto.liferay.LiferayNewsFeedResponse;
import vn.edu.ctu.news_gateway.dto.liferay.LiferayNewsItemResponse;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Slf4j
@Service
public class LiferayService {

    private final WebClient webClient;
    private final String authHeader;
    private final ObjectMapper objectMapper = new ObjectMapper(); // Dùng để parse JSON

    public LiferayService(WebClient.Builder builder,
                          @Value("${liferay.base-url}") String baseUrl,
                          @Value("${liferay.auth.username}") String username,
                          @Value("${liferay.auth.password}") String password) {
        this.webClient = builder.baseUrl(baseUrl).build();
        String auth = username + ":" + password;
        this.authHeader = "Basic " + Base64.getEncoder()
                .encodeToString(auth.getBytes(StandardCharsets.UTF_8));
        log.info("LiferayService initialized with base URL: {}", baseUrl);
    }

    /**
     * Lấy danh sách NewsFeed từ Liferay
     * @param pageSize Số lượng items trên mỗi trang (null = 200 default)
     * @param q Từ khóa tìm kiếm
     * @param newsFeedType Loại newsfeed để lọc
     * @param sort Sắp xếp theo trường
     * @return Mono chứa LiferayNewsFeedResponse
     */
    public Mono<LiferayNewsFeedResponse> getNewsFeeds(Integer pageSize, String q, String newsFeedType, String sort) {
        log.debug("Fetching news feeds from Liferay...");
        
        // Xây dựng URI với query parameters
        StringBuilder uriBuilder = new StringBuilder("/o/c/newsfeeds?");
        
        // PageSize - lấy nhiều item để xử lý filtering/pagination ở gateway
        int actualPageSize = (pageSize != null && pageSize > 0) ? Math.min(pageSize * 10, 1000) : 200;
        uriBuilder.append("pageSize=").append(actualPageSize);
        
        // Search query
        if (q != null && !q.isEmpty()) {
            uriBuilder.append("&search=").append(q);
        }
        
        // Filter by newsFeedType
        if (newsFeedType != null && !newsFeedType.isEmpty()) {
            uriBuilder.append("&filter=newsFeedType/key eq '").append(newsFeedType).append("'");
        }
        
        // Sort
        if (sort != null && !sort.isEmpty()) {
            String sortField = sort.startsWith("-") ? sort.substring(1) + ":desc" : sort + ":asc";
            uriBuilder.append("&sort=").append(sortField);
        }
        
        String uri = uriBuilder.toString();
        log.debug("Liferay URI: {}", uri);
        
        return webClient.get()
                .uri(uri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class) // Lấy JSON thô trước để log và xử lý lỗi parse
                .doOnNext(json -> log.debug("=== RAW Liferay NewsFeeds Response ===\n{}", json))
                .flatMap(json -> parseResponse(json, LiferayNewsFeedResponse.class))
                .doOnError(e -> log.error("❌ Error fetching news feeds from Liferay", e))
                // Trả về response rỗng nếu có lỗi xảy ra
                .onErrorResume(e -> Mono.just(new LiferayNewsFeedResponse()));
    }

    /**
     * Lấy một NewsFeed cụ thể từ Liferay theo ID
     * @param newsFeedId ID của newsfeed (có thể là id số hoặc externalReferenceCode)
     * @return Mono chứa LiferayNewsFeed
     */
    public Mono<vn.edu.ctu.news_gateway.dto.liferay.LiferayNewsFeed> getNewsFeedById(String newsFeedId) {
        log.debug("Fetching single news feed from Liferay with ID: {}", newsFeedId);
        
        // Kiểm tra nếu là số thì dùng endpoint /o/c/newsfeeds/{id}
        // Nếu không phải số (UUID/externalReferenceCode) thì dùng /by-external-reference-code/{erc}
        String uri;
        if (newsFeedId.matches("\\d+")) {
            uri = "/o/c/newsfeeds/" + newsFeedId;
            log.debug("Using numeric ID endpoint: {}", uri);
        } else {
            uri = "/o/c/newsfeeds/by-external-reference-code/" + newsFeedId;
            log.debug("Using externalReferenceCode endpoint: {}", uri);
        }
        
        return webClient.get()
                .uri(uri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay NewsFeed Response (ID: {}) ===\n{}", newsFeedId, json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.news_gateway.dto.liferay.LiferayNewsFeed.class))
                .doOnError(e -> log.error("❌ Error fetching news feed with ID {} from Liferay", newsFeedId, e));
    }

    /**
     * Lấy danh sách NewsItem liên kết với NewsFeed
     * @param newsFeedId ID của newsfeed
     * @param q Từ khóa tìm kiếm
     * @param author Lọc theo tác giả
     * @param sort Sắp xếp theo trường
     * @return Mono chứa LiferayNewsItemResponse
     */
    public Mono<LiferayNewsItemResponse> getNewsItemsByNewsFeedId(String newsFeedId, String q, String author, String sort) {
        log.debug("Fetching news items for newsFeed ID: {}", newsFeedId);
        
        // Nếu là externalReferenceCode (UUID), cần fetch newsFeed trước để lấy ID số
        if (!newsFeedId.matches("\\d+")) {
            log.debug("NewsFeedId is UUID, fetching newsFeed first to get numeric ID");
            return getNewsFeedById(newsFeedId)
                    .flatMap(newsFeed -> {
                        String numericId = String.valueOf(newsFeed.getId());
                        log.debug("Got numeric ID: {} for ERC: {}", numericId, newsFeedId);
                        return fetchNewsItemsByNumericId(numericId, q, author, sort);
                    });
        } else {
            // Nếu đã là ID số, fetch trực tiếp
            return fetchNewsItemsByNumericId(newsFeedId, q, author, sort);
        }
    }

    /**
     * Helper method để fetch newsItems bằng ID số
     */
    private Mono<LiferayNewsItemResponse> fetchNewsItemsByNumericId(String numericId, String q, String author, String sort) {
        StringBuilder uriBuilder = new StringBuilder("/o/c/newsfeeds/" + numericId + "/newsItems?");
        uriBuilder.append("pageSize=200");
        
        // Chỉ áp dụng sort ở Liferay level, các filter khác sẽ được xử lý ở gateway
        // vì Liferay có thể không hỗ trợ filter một số field
        
        // Sort
        if (sort != null && !sort.isEmpty()) {
            String sortField = sort.startsWith("-") ? sort.substring(1) + ":desc" : sort + ":asc";
            uriBuilder.append("&sort=").append(sortField);
        }
        
        String uri = uriBuilder.toString();
        log.debug("Fetching newsItems from: {}", uri);
        
        return webClient.get()
                .uri(uri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay NewsItems Response ===\n{}", json))
                .flatMap(json -> parseResponse(json, LiferayNewsItemResponse.class))
                .doOnError(e -> log.error("❌ Error fetching news items for newsFeed {}", numericId, e))
                .onErrorResume(e -> Mono.just(new LiferayNewsItemResponse()));
    }

    /**
     * Lấy một NewsItem cụ thể từ Liferay theo ID
     * @param newsItemId ID của newsitem (có thể là id số hoặc externalReferenceCode)
     * @return Mono chứa LiferayNewsItem
     */
    public Mono<vn.edu.ctu.news_gateway.dto.liferay.LiferayNewsItem> getNewsItemById(String newsItemId) {
        log.debug("Fetching single news item from Liferay with ID: {}", newsItemId);
        
        // Kiểm tra nếu là số thì dùng endpoint /o/c/newsitems/{id}
        // Nếu không phải số (UUID/externalReferenceCode) thì dùng /by-external-reference-code/{erc}
        String uri;
        if (newsItemId.matches("\\d+")) {
            uri = "/o/c/newsitems/" + newsItemId;
            log.debug("Using numeric ID endpoint: {}", uri);
        } else {
            uri = "/o/c/newsitems/by-external-reference-code/" + newsItemId;
            log.debug("Using externalReferenceCode endpoint: {}", uri);
        }
        
        return webClient.get()
                .uri(uri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay NewsItem Response (ID: {}) ===\n{}", newsItemId, json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.news_gateway.dto.liferay.LiferayNewsItem.class))
                .doOnError(e -> log.error("❌ Error fetching news item with ID {} from Liferay", newsItemId, e));
    }

    /**
     * Hàm tiện ích để parse JSON và xử lý lỗi
     */
    private <T> Mono<T> parseResponse(String json, Class<T> clazz) {
        try {
            return Mono.just(objectMapper.readValue(json, clazz));
        } catch (Exception e) {
            log.error("❌ Error parsing Liferay JSON for {}", clazz.getSimpleName(), e);
            // Trả về lỗi để onErrorResume xử lý
            return Mono.error(new RuntimeException("Failed to parse Liferay response for " + clazz.getSimpleName(), e));
        }
    }
}
