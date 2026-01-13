package vn.edu.ctu.news_gateway.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import vn.edu.ctu.news_gateway.dto.liferay.LiferayNewsFeed;
import vn.edu.ctu.news_gateway.dto.liferay.LiferayNewsFeedResponse;
import vn.edu.ctu.news_gateway.dto.liferay.LiferayNewsItem;
import vn.edu.ctu.news_gateway.dto.liferay.LiferayNewsItemResponse;
import vn.edu.ctu.news_gateway.dto.ooapi.OOAPINewsFeed;
import vn.edu.ctu.news_gateway.dto.ooapi.OOAPINewsFeedResponse;
import vn.edu.ctu.news_gateway.dto.ooapi.OOAPISingleNewsFeedResponse;
import vn.edu.ctu.news_gateway.dto.ooapi.OOAPINewsItem;
import vn.edu.ctu.news_gateway.dto.ooapi.OOAPINewsItemResponse;
import vn.edu.ctu.news_gateway.dto.ooapi.OOAPISingleNewsItemResponse;
import vn.edu.ctu.news_gateway.dto.ooapi.LocalizedString; // Giả sử bạn đã có DTO này

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransformService {

    private final LiferayService liferayService;

    /**
     * Chuyển đổi response từ Liferay sang chuẩn OOAPI
     * @param pageSize Số lượng items trên mỗi trang
     * @param pageNumber Số trang cần lấy
     * @param consumer Consumer ID để lọc
     * @param q Từ khóa tìm kiếm
     * @param newsFeedType Loại newsfeed để lọc
     * @param sort Sắp xếp theo trường
     * @return Mono chứa OOAPINewsFeedResponse
     */
    public Mono<OOAPINewsFeedResponse> transformToOOAPI(Integer pageSize, Integer pageNumber, 
                                                          String consumer, String q, 
                                                          String newsFeedType, String sort) {
        log.info("🚀 Starting NewsFeed transformation to OOAPI...");
        return liferayService.getNewsFeeds(pageSize, q, newsFeedType, sort)
                .flatMap(liferayResp -> {
                    // Xử lý trường hợp không có item nào
                    if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("⚠️ No news feeds received from Liferay or items list is null/empty.");
                        return Mono.just(buildEmptyResponse(pageSize, pageNumber)); // Trả về response rỗng
                    }

                    log.info("📦 Received {} news feed items from Liferay. Processing...", liferayResp.getItems().size());

                    // Dùng stream để xử lý và filter items
                    List<OOAPINewsFeed> ooapiItems = liferayResp.getItems().stream()
                            .map(this::transformSingleNewsFeed) // Gọi hàm chuyển đổi cho từng item
                            .filter(item -> filterByConsumer(item, consumer)) // Lọc theo consumer nếu có
                            .collect(Collectors.toList());

                    // Áp dụng pagination sau khi đã filter
                    List<OOAPINewsFeed> paginatedItems = applyPagination(ooapiItems, pageSize, pageNumber);
                    
                    log.info("✅ Successfully transformed and filtered {} news feed items (page {}/{}).", 
                            paginatedItems.size(), pageNumber, calculateTotalPages(ooapiItems.size(), pageSize));
                    return Mono.just(buildResponse(liferayResp, paginatedItems, ooapiItems.size(), pageSize, pageNumber)); // Xây dựng response cuối cùng
                });
    }

    /**
     * Chuyển đổi một LiferayNewsFeed sang OOAPI (cho endpoint lấy theo ID)
     * @param newsFeedId ID của newsfeed cần lấy
     * @return Mono chứa OOAPISingleNewsFeedResponse với ext wrapper
     */
    public Mono<OOAPISingleNewsFeedResponse> transformSingleToOOAPI(String newsFeedId) {
        log.info("🚀 Starting single NewsFeed transformation to OOAPI for ID: {}", newsFeedId);
        return liferayService.getNewsFeedById(newsFeedId)
                .map(liferayNewsFeed -> {
                    log.info("✅ Successfully fetched and transforming news feed: {}", liferayNewsFeed.getName());
                    OOAPINewsFeed newsFeed = transformSingleNewsFeed(liferayNewsFeed);
                    
                    // Wrap với ext ngoài cùng
                    return OOAPISingleNewsFeedResponse.builder()
                            .newsFeed(newsFeed)
                            .ext(new HashMap<>()) // ext ngoài cùng
                            .build();
                })
                .doOnError(e -> log.error("❌ Error transforming single news feed with ID: {}", newsFeedId, e));
    }

    /**
     * Chuyển đổi một LiferayNewsFeed thành OOAPINewsFeed
     */
    private OOAPINewsFeed transformSingleNewsFeed(LiferayNewsFeed lfNews) {
        if (lfNews == null) {
            return null; // Hoặc xử lý khác nếu cần
        }
        log.debug("Transforming news feed: '{}' (ID: {})", lfNews.getName(), lfNews.getId());

        // Lấy newsFeedType từ picklist key
        String ooapiType = "general"; // Giá trị mặc định nếu không có
        if (lfNews.getNewsFeedType() != null && lfNews.getNewsFeedType().containsKey("key")) {
            ooapiType = lfNews.getNewsFeedType().get("key");
        }

        // Tạo danh sách tên đa ngôn ngữ (hiện chỉ có tiếng Việt)
        List<LocalizedString> names = Collections.singletonList(
                LocalizedString.builder()
                        .language("vi-VN")
                        .value(lfNews.getName())
                        .build()
        );

        // Tạo danh sách mô tả đa ngôn ngữ (hiện chỉ có tiếng Việt)
        List<LocalizedString> descriptions = Collections.singletonList(
                LocalizedString.builder()
                        .language("vi-VN")
                        .value(lfNews.getDescription())
                        .build()
        );

        // Sử dụng externalReferenceCode làm ID chính, nếu không có thì dùng ID số
        String ooapiId = lfNews.getExternalReferenceCode() != null ?
                lfNews.getExternalReferenceCode() :
                String.valueOf(lfNews.getId());

        return OOAPINewsFeed.builder()
                .newsFeedId(ooapiId)
                .newsFeedType(ooapiType)
                .name(names)
                .description(descriptions)
                .consumers(Collections.emptyList()) // Để rỗng theo mẫu OOAPI
                .ext(new HashMap<>()) // Để rỗng theo mẫu OOAPI
                .build();
    }

    /**
     * Xây dựng response OOAPI hoàn chỉnh
     */
    private OOAPINewsFeedResponse buildResponse(LiferayNewsFeedResponse lf, List<OOAPINewsFeed> items, 
                                                 int totalItems, int pageSize, int pageNumber) {
        int totalPages = calculateTotalPages(totalItems, pageSize);

        return OOAPINewsFeedResponse.builder()
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .totalPages(totalPages)
                .hasNextPage(pageNumber < totalPages)
                .hasPreviousPage(pageNumber > 1)
                .items(items)
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Filter items theo consumer
     */
    private boolean filterByConsumer(OOAPINewsFeed item, String consumer) {
        if (consumer == null || consumer.isEmpty()) {
            return true; // Không filter nếu không có consumer
        }
        // Kiểm tra xem item có chứa consumer này không
        return item.getConsumers() != null && item.getConsumers().stream()
                .anyMatch(c -> c.getConsumerKey().equals(consumer));
    }

    /**
     * Áp dụng pagination cho danh sách items
     */
    private List<OOAPINewsFeed> applyPagination(List<OOAPINewsFeed> items, int pageSize, int pageNumber) {
        int fromIndex = (pageNumber - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, items.size());
        
        if (fromIndex >= items.size()) {
            return Collections.emptyList();
        }
        
        return items.subList(fromIndex, toIndex);
    }

    /**
     * Tính tổng số trang
     */
    private int calculateTotalPages(int totalItems, int pageSize) {
        return (int) Math.ceil((double) totalItems / pageSize);
    }

    /**
     * Xây dựng response OOAPI rỗng
     */
    private OOAPINewsFeedResponse buildEmptyResponse(int pageSize, int pageNumber) {
        return OOAPINewsFeedResponse.builder()
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .totalPages(0)
                .hasNextPage(false)
                .hasPreviousPage(pageNumber > 1)
                .items(Collections.emptyList())
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Chuyển đổi danh sách NewsItem từ Liferay sang OOAPI
     * @param newsFeedId ID của newsFeed
     * @param pageSize Số lượng items trên mỗi trang
     * @param pageNumber Số trang cần lấy
     * @param consumer Consumer ID để lọc
     * @param q Từ khóa tìm kiếm
     * @param author Lọc theo tác giả
     * @param sort Sắp xếp theo trường
     * @return Mono chứa OOAPINewsItemResponse
     */
    public Mono<OOAPINewsItemResponse> transformNewsItemsToOOAPI(String newsFeedId, Integer pageSize, 
                                                                   Integer pageNumber, String consumer, 
                                                                   String q, String author, String sort) {
        log.info("🚀 Starting NewsItems transformation to OOAPI for newsFeed: {}", newsFeedId);
        return liferayService.getNewsItemsByNewsFeedId(newsFeedId, q, author, sort)
                .flatMap(liferayResp -> {
                    if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("⚠️ No news items found for newsFeed: {}", newsFeedId);
                        return Mono.just(buildEmptyNewsItemResponse(pageSize, pageNumber));
                    }

                    log.info("📦 Received {} news item(s) from Liferay. Processing...", liferayResp.getItems().size());

                    // Transform và filter items
                    List<OOAPINewsItem> ooapiItems = liferayResp.getItems().stream()
                            .map(item -> transformSingleNewsItem(item, newsFeedId))
                            .filter(item -> filterNewsItemByConsumer(item, consumer))
                            .filter(item -> filterNewsItemByAuthor(item, author))
                            .filter(item -> filterNewsItemByQuery(item, q))
                            .collect(Collectors.toList());

                    // Áp dụng pagination
                    List<OOAPINewsItem> paginatedItems = applyNewsItemPagination(ooapiItems, pageSize, pageNumber);

                    log.info("✅ Successfully transformed and filtered {} news items (page {}/{}).", 
                            paginatedItems.size(), pageNumber, calculateTotalPages(ooapiItems.size(), pageSize));
                    return Mono.just(buildNewsItemResponse(liferayResp, paginatedItems, ooapiItems.size(), pageSize, pageNumber));
                });
    }

    /**
     * Chuyển đổi một LiferayNewsItem thành OOAPINewsItem
     */
    private OOAPINewsItem transformSingleNewsItem(LiferayNewsItem lfItem, String newsFeedId) {
        if (lfItem == null) {
            return null;
        }
        log.debug("Transforming news item: '{}' (ID: {})", lfItem.getName(), lfItem.getId());

        // Lấy newsItemType từ picklist key
        String ooapiType = "announcement"; // Giá trị mặc định
        if (lfItem.getNewsItemType() != null && lfItem.getNewsItemType().containsKey("key")) {
            ooapiType = lfItem.getNewsItemType().get("key");
        }

        // Tạo danh sách tên đa ngôn ngữ
        List<LocalizedString> names = Collections.singletonList(
                LocalizedString.builder()
                        .language("vi-VN")
                        .value(lfItem.getName())
                        .build()
        );

        // Tạo danh sách content đa ngôn ngữ
        List<LocalizedString> contents = Collections.singletonList(
                LocalizedString.builder()
                        .language("vi-VN")
                        .value(lfItem.getContent() != null ? lfItem.getContent() : "")
                        .build()
        );

        // Xử lý authors - chuyển từ String sang List<String>
        List<String> authors = Collections.emptyList();
        if (lfItem.getAuthors() != null && !lfItem.getAuthors().isEmpty()) {
            authors = Collections.singletonList(lfItem.getAuthors());
        }

        // Sử dụng externalReferenceCode làm ID chính
        String ooapiId = lfItem.getExternalReferenceCode() != null ?
                lfItem.getExternalReferenceCode() :
                String.valueOf(lfItem.getId());

        // Tạo list newsFeeds chứa newsFeedId
        List<String> newsFeeds = Collections.singletonList(newsFeedId);

        return OOAPINewsItem.builder()
                .newsItemId(ooapiId)
                .newsItemType(ooapiType)
                .name(names)
                .authors(authors)
                .image(lfItem.getImage())
                .link(lfItem.getLink())
                .content(contents)
                .newsFeeds(newsFeeds)
                .validFrom(lfItem.getValidFrom())
                .validUntil(lfItem.getValidUntil())
                .lastModified(lfItem.getLastModified())
                .consumers(Collections.emptyList())
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Xây dựng NewsItem response OOAPI hoàn chỉnh
     */
    private OOAPINewsItemResponse buildNewsItemResponse(LiferayNewsItemResponse lf, List<OOAPINewsItem> items,
                                                          int totalItems, int pageSize, int pageNumber) {
        int totalPages = calculateTotalPages(totalItems, pageSize);

        return OOAPINewsItemResponse.builder()
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .totalPages(totalPages)
                .hasNextPage(pageNumber < totalPages)
                .hasPreviousPage(pageNumber > 1)
                .items(items)
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Filter news items theo consumer
     */
    private boolean filterNewsItemByConsumer(OOAPINewsItem item, String consumer) {
        if (consumer == null || consumer.isEmpty()) {
            return true;
        }
        return item.getConsumers() != null && item.getConsumers().stream()
                .anyMatch(c -> c.getConsumerKey().equals(consumer));
    }

    /**
     * Filter news items theo author
     */
    private boolean filterNewsItemByAuthor(OOAPINewsItem item, String author) {
        if (author == null || author.isEmpty()) {
            return true;
        }
        // Kiểm tra xem author có trong danh sách authors không (case-insensitive, trim whitespace)
        String normalizedAuthor = author.trim().toLowerCase();
        return item.getAuthors() != null && item.getAuthors().stream()
                .anyMatch(a -> a != null && a.trim().toLowerCase().contains(normalizedAuthor));
    }

    /**
     * Filter news items theo query (tìm trong name và content)
     */
    private boolean filterNewsItemByQuery(OOAPINewsItem item, String query) {
        if (query == null || query.isEmpty()) {
            return true;
        }
        String lowerQuery = query.toLowerCase();
        
        // Tìm trong name
        boolean foundInName = item.getName() != null && item.getName().stream()
                .anyMatch(n -> n.getValue() != null && n.getValue().toLowerCase().contains(lowerQuery));
        
        // Tìm trong content
        boolean foundInContent = item.getContent() != null && item.getContent().stream()
                .anyMatch(c -> c.getValue() != null && c.getValue().toLowerCase().contains(lowerQuery));
        
        return foundInName || foundInContent;
    }

    /**
     * Áp dụng pagination cho danh sách news items
     */
    private List<OOAPINewsItem> applyNewsItemPagination(List<OOAPINewsItem> items, int pageSize, int pageNumber) {
        int fromIndex = (pageNumber - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, items.size());
        
        if (fromIndex >= items.size()) {
            return Collections.emptyList();
        }
        
        return items.subList(fromIndex, toIndex);
    }

    /**
     * Xây dựng NewsItem response OOAPI rỗng
     */
    private OOAPINewsItemResponse buildEmptyNewsItemResponse(int pageSize, int pageNumber) {
        return OOAPINewsItemResponse.builder()
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .totalPages(0)
                .hasNextPage(false)
                .hasPreviousPage(pageNumber > 1)
                .items(Collections.emptyList())
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Chuyển đổi một NewsItem từ Liferay sang OOAPI (cho endpoint lấy theo ID)
     * @param newsItemId ID của newsItem cần lấy
     * @return Mono chứa OOAPISingleNewsItemResponse
     */
    public Mono<OOAPISingleNewsItemResponse> transformSingleNewsItemToOOAPI(String newsItemId) {
        log.info("🚀 Starting single NewsItem transformation to OOAPI for ID: {}", newsItemId);
        return liferayService.getNewsItemById(newsItemId)
                .map(liferayNewsItem -> {
                    log.info("✅ Successfully fetched and transforming news item: {}", liferayNewsItem.getName());
                    
                    // Lấy newsFeedId từ relation field
                    String newsFeedId = liferayNewsItem.getR_newsItems_c_newsFeedERC();
                    if (newsFeedId == null || newsFeedId.isEmpty()) {
                        // Fallback to numeric ID nếu không có ERC
                        Long numericFeedId = liferayNewsItem.getR_newsItems_c_newsFeedId();
                        newsFeedId = numericFeedId != null ? String.valueOf(numericFeedId) : "";
                    }
                    
                    OOAPINewsItem newsItem = transformSingleNewsItem(liferayNewsItem, newsFeedId);
                    
                    // Wrap với ext ngoài cùng
                    return OOAPISingleNewsItemResponse.builder()
                            .newsItem(newsItem)
                            .ext(new HashMap<>()) // ext ngoài cùng
                            .build();
                })
                .doOnError(e -> log.error("❌ Error transforming single news item with ID: {}", newsItemId, e));
    }
}
