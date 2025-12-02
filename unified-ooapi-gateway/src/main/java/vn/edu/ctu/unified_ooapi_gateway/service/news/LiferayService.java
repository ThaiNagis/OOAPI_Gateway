package vn.edu.ctu.unified_ooapi_gateway.service.news;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.news.liferay.LiferayNewsFeedResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.news.liferay.LiferayNewsItemResponse;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Slf4j
@Service("newsLiferayService")
public class LiferayService {

    private final WebClient webClient;
    private final String authHeader;
    private final ObjectMapper objectMapper = new ObjectMapper(); // DÃ¹ng Ä‘á»ƒ parse JSON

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
     * Láº¥y danh sÃ¡ch NewsFeed tá»« Liferay
     * @param pageSize Sá»‘ lÆ°á»£ng items trÃªn má»—i trang (null = 200 default)
     * @param q Tá»« khÃ³a tÃ¬m kiáº¿m
     * @param newsFeedType Loáº¡i newsfeed Ä‘á»ƒ lá»c
     * @param sort Sáº¯p xáº¿p theo trÆ°á»ng
     * @return Mono chá»©a LiferayNewsFeedResponse
     */
    public Mono<LiferayNewsFeedResponse> getNewsFeeds(Integer pageSize, String q, String newsFeedType, String sort) {
        log.debug("Fetching news feeds from Liferay...");
        
        // XÃ¢y dá»±ng URI vá»›i query parameters
        StringBuilder uriBuilder = new StringBuilder("/o/c/newsfeeds?");
        
        // PageSize - láº¥y nhiá»u item Ä‘á»ƒ xá»­ lÃ½ filtering/pagination á»Ÿ gateway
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
                .bodyToMono(String.class) // Láº¥y JSON thÃ´ trÆ°á»›c Ä‘á»ƒ log vÃ  xá»­ lÃ½ lá»—i parse
                .doOnNext(json -> log.debug("=== RAW Liferay NewsFeeds Response ===\n{}", json))
                .flatMap(json -> parseResponse(json, LiferayNewsFeedResponse.class))
                .doOnError(e -> log.error("âŒ Error fetching news feeds from Liferay", e))
                // Tráº£ vá» response rá»—ng náº¿u cÃ³ lá»—i xáº£y ra
                .onErrorResume(e -> Mono.just(new LiferayNewsFeedResponse()));
    }

    /**
     * Láº¥y má»™t NewsFeed cá»¥ thá»ƒ tá»« Liferay theo ID
     * @param newsFeedId ID cá»§a newsfeed (cÃ³ thá»ƒ lÃ  id sá»‘ hoáº·c externalReferenceCode)
     * @return Mono chá»©a LiferayNewsFeed
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.news.liferay.LiferayNewsFeed> getNewsFeedById(String newsFeedId) {
        log.debug("Fetching single news feed from Liferay with ID: {}", newsFeedId);
        
        // Kiá»ƒm tra náº¿u lÃ  sá»‘ thÃ¬ dÃ¹ng endpoint /o/c/newsfeeds/{id}
        // Náº¿u khÃ´ng pháº£i sá»‘ (UUID/externalReferenceCode) thÃ¬ dÃ¹ng /by-external-reference-code/{erc}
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
                .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.news.liferay.LiferayNewsFeed.class))
                .doOnError(e -> log.error("âŒ Error fetching news feed with ID {} from Liferay", newsFeedId, e));
    }

    /**
     * Láº¥y danh sÃ¡ch NewsItem liÃªn káº¿t vá»›i NewsFeed
     * @param newsFeedId ID cá»§a newsfeed
     * @param q Tá»« khÃ³a tÃ¬m kiáº¿m
     * @param author Lá»c theo tÃ¡c giáº£
     * @param sort Sáº¯p xáº¿p theo trÆ°á»ng
     * @return Mono chá»©a LiferayNewsItemResponse
     */
    public Mono<LiferayNewsItemResponse> getNewsItemsByNewsFeedId(String newsFeedId, String q, String author, String sort) {
        log.debug("Fetching news items for newsFeed ID: {}", newsFeedId);
        
        // Náº¿u lÃ  externalReferenceCode (UUID), cáº§n fetch newsFeed trÆ°á»›c Ä‘á»ƒ láº¥y ID sá»‘
        if (!newsFeedId.matches("\\d+")) {
            log.debug("NewsFeedId is UUID, fetching newsFeed first to get numeric ID");
            return getNewsFeedById(newsFeedId)
                    .flatMap(newsFeed -> {
                        String numericId = String.valueOf(newsFeed.getId());
                        log.debug("Got numeric ID: {} for ERC: {}", numericId, newsFeedId);
                        return fetchNewsItemsByNumericId(numericId, q, author, sort);
                    });
        } else {
            // Náº¿u Ä‘Ã£ lÃ  ID sá»‘, fetch trá»±c tiáº¿p
            return fetchNewsItemsByNumericId(newsFeedId, q, author, sort);
        }
    }

    /**
     * Helper method Ä‘á»ƒ fetch newsItems báº±ng ID sá»‘
     */
    private Mono<LiferayNewsItemResponse> fetchNewsItemsByNumericId(String numericId, String q, String author, String sort) {
        StringBuilder uriBuilder = new StringBuilder("/o/c/newsfeeds/" + numericId + "/newsItems?");
        uriBuilder.append("pageSize=200");
        
        // Chá»‰ Ã¡p dá»¥ng sort á»Ÿ Liferay level, cÃ¡c filter khÃ¡c sáº½ Ä‘Æ°á»£c xá»­ lÃ½ á»Ÿ gateway
        // vÃ¬ Liferay cÃ³ thá»ƒ khÃ´ng há»— trá»£ filter má»™t sá»‘ field
        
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
                .doOnError(e -> log.error("âŒ Error fetching news items for newsFeed {}", numericId, e))
                .onErrorResume(e -> Mono.just(new LiferayNewsItemResponse()));
    }

    /**
     * Láº¥y má»™t NewsItem cá»¥ thá»ƒ tá»« Liferay theo ID
     * @param newsItemId ID cá»§a newsitem (cÃ³ thá»ƒ lÃ  id sá»‘ hoáº·c externalReferenceCode)
     * @return Mono chá»©a LiferayNewsItem
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.news.liferay.LiferayNewsItem> getNewsItemById(String newsItemId) {
        log.debug("Fetching single news item from Liferay with ID: {}", newsItemId);
        
        // Kiá»ƒm tra náº¿u lÃ  sá»‘ thÃ¬ dÃ¹ng endpoint /o/c/newsitems/{id}
        // Náº¿u khÃ´ng pháº£i sá»‘ (UUID/externalReferenceCode) thÃ¬ dÃ¹ng /by-external-reference-code/{erc}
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
                .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.news.liferay.LiferayNewsItem.class))
                .doOnError(e -> log.error("âŒ Error fetching news item with ID {} from Liferay", newsItemId, e));
    }

    /**
     * HÃ m tiá»‡n Ã­ch Ä‘á»ƒ parse JSON vÃ  xá»­ lÃ½ lá»—i
     */
    private <T> Mono<T> parseResponse(String json, Class<T> clazz) {
        try {
            return Mono.just(objectMapper.readValue(json, clazz));
        } catch (Exception e) {
            log.error("âŒ Error parsing Liferay JSON for {}", clazz.getSimpleName(), e);
            // Tráº£ vá» lá»—i Ä‘á»ƒ onErrorResume xá»­ lÃ½
            return Mono.error(new RuntimeException("Failed to parse Liferay response for " + clazz.getSimpleName(), e));
        }
    }
}
