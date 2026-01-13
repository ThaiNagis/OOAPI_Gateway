package vn.edu.ctu.unified_ooapi_gateway.service.news;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.news.liferay.LiferayNewsFeed;
import vn.edu.ctu.unified_ooapi_gateway.dto.news.liferay.LiferayNewsFeedResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.news.liferay.LiferayNewsItem;
import vn.edu.ctu.unified_ooapi_gateway.dto.news.liferay.LiferayNewsItemResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.news.ooapi.OOAPINewsFeed;
import vn.edu.ctu.unified_ooapi_gateway.dto.news.ooapi.OOAPINewsFeedResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.news.ooapi.OOAPISingleNewsFeedResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.news.ooapi.OOAPINewsItem;
import vn.edu.ctu.unified_ooapi_gateway.dto.news.ooapi.OOAPINewsItemResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.news.ooapi.OOAPISingleNewsItemResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.news.ooapi.LocalizedString; // GiÃ¡ÂºÂ£ sÃ¡Â»Â­ bÃ¡ÂºÂ¡n Ã„â€˜ÃƒÂ£ cÃƒÂ³ DTO nÃƒÂ y

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service("newsTransformService")
@RequiredArgsConstructor
public class TransformService {

    private final LiferayService liferayService;

    /**
     * ChuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i response tÃ¡Â»Â« Liferay sang chuÃ¡ÂºÂ©n OOAPI
     * @param pageSize SÃ¡Â»â€˜ lÃ†Â°Ã¡Â»Â£ng items trÃƒÂªn mÃ¡Â»â€”i trang
     * @param pageNumber SÃ¡Â»â€˜ trang cÃ¡ÂºÂ§n lÃ¡ÂºÂ¥y
     * @param consumer Consumer ID Ã„â€˜Ã¡Â»Æ’ lÃ¡Â»Âc
     * @param q TÃ¡Â»Â« khÃƒÂ³a tÃƒÂ¬m kiÃ¡ÂºÂ¿m
     * @param newsFeedType LoÃ¡ÂºÂ¡i newsfeed Ã„â€˜Ã¡Â»Æ’ lÃ¡Â»Âc
     * @param sort SÃ¡ÂºÂ¯p xÃ¡ÂºÂ¿p theo trÃ†Â°Ã¡Â»Âng
     * @return Mono chÃ¡Â»Â©a OOAPINewsFeedResponse
     */
    public Mono<OOAPINewsFeedResponse> transformToOOAPI(Integer pageSize, Integer pageNumber, 
                                                          String consumer, String q, 
                                                          String newsFeedType, String sort) {
        log.info("Ã°Å¸Å¡â‚¬ Starting NewsFeed transformation to OOAPI...");
        return liferayService.getNewsFeeds(pageSize, q, newsFeedType, sort)
                .flatMap(liferayResp -> {
                    // XÃ¡Â»Â­ lÃƒÂ½ trÃ†Â°Ã¡Â»Âng hÃ¡Â»Â£p khÃƒÂ´ng cÃƒÂ³ item nÃƒÂ o
                    if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("Ã¢Å¡Â Ã¯Â¸Â No news feeds received from Liferay or items list is null/empty.");
                        return Mono.just(buildEmptyResponse(pageSize, pageNumber)); // TrÃ¡ÂºÂ£ vÃ¡Â»Â response rÃ¡Â»â€”ng
                    }

                    log.info("Ã°Å¸â€œÂ¦ Received {} news feed items from Liferay. Processing...", liferayResp.getItems().size());

                    // DÃƒÂ¹ng stream Ã„â€˜Ã¡Â»Æ’ xÃ¡Â»Â­ lÃƒÂ½ vÃƒÂ  filter items
                    List<OOAPINewsFeed> ooapiItems = liferayResp.getItems().stream()
                            .map(this::transformSingleNewsFeed) // GÃ¡Â»Âi hÃƒÂ m chuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i cho tÃ¡Â»Â«ng item
                            .filter(item -> filterByConsumer(item, consumer)) // LÃ¡Â»Âc theo consumer nÃ¡ÂºÂ¿u cÃƒÂ³
                            .collect(Collectors.toList());

                    // ÃƒÂp dÃ¡Â»Â¥ng pagination sau khi Ã„â€˜ÃƒÂ£ filter
                    List<OOAPINewsFeed> paginatedItems = applyPagination(ooapiItems, pageSize, pageNumber);
                    
                    log.info("Ã¢Å“â€¦ Successfully transformed and filtered {} news feed items (page {}/{}).", 
                            paginatedItems.size(), pageNumber, calculateTotalPages(ooapiItems.size(), pageSize));
                    return Mono.just(buildResponse(liferayResp, paginatedItems, ooapiItems.size(), pageSize, pageNumber)); // XÃƒÂ¢y dÃ¡Â»Â±ng response cuÃ¡Â»â€˜i cÃƒÂ¹ng
                });
    }

    /**
     * ChuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i mÃ¡Â»â„¢t LiferayNewsFeed sang OOAPI (cho endpoint lÃ¡ÂºÂ¥y theo ID)
     * @param newsFeedId ID cÃ¡Â»Â§a newsfeed cÃ¡ÂºÂ§n lÃ¡ÂºÂ¥y
     * @return Mono chÃ¡Â»Â©a OOAPISingleNewsFeedResponse vÃ¡Â»â€ºi ext wrapper
     */
    public Mono<OOAPISingleNewsFeedResponse> transformSingleToOOAPI(String newsFeedId) {
        log.info("Ã°Å¸Å¡â‚¬ Starting single NewsFeed transformation to OOAPI for ID: {}", newsFeedId);
        return liferayService.getNewsFeedById(newsFeedId)
                .map(liferayNewsFeed -> {
                    log.info("Ã¢Å“â€¦ Successfully fetched and transforming news feed: {}", liferayNewsFeed.getName());
                    OOAPINewsFeed newsFeed = transformSingleNewsFeed(liferayNewsFeed);
                    
                    // Wrap vÃ¡Â»â€ºi ext ngoÃƒÂ i cÃƒÂ¹ng
                    return OOAPISingleNewsFeedResponse.builder()
                            .newsFeed(newsFeed)
                            .ext(new HashMap<>()) // ext ngoÃƒÂ i cÃƒÂ¹ng
                            .build();
                })
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error transforming single news feed with ID: {}", newsFeedId, e));
    }

    /**
     * ChuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i mÃ¡Â»â„¢t LiferayNewsFeed thÃƒÂ nh OOAPINewsFeed
     */
    private OOAPINewsFeed transformSingleNewsFeed(LiferayNewsFeed lfNews) {
        if (lfNews == null) {
            return null; // HoÃ¡ÂºÂ·c xÃ¡Â»Â­ lÃƒÂ½ khÃƒÂ¡c nÃ¡ÂºÂ¿u cÃ¡ÂºÂ§n
        }
        log.debug("Transforming news feed: '{}' (ID: {})", lfNews.getName(), lfNews.getId());

        // LÃ¡ÂºÂ¥y newsFeedType tÃ¡Â»Â« picklist key
        String ooapiType = "general"; // GiÃƒÂ¡ trÃ¡Â»â€¹ mÃ¡ÂºÂ·c Ã„â€˜Ã¡Â»â€¹nh nÃ¡ÂºÂ¿u khÃƒÂ´ng cÃƒÂ³
        if (lfNews.getNewsFeedType() != null && lfNews.getNewsFeedType().containsKey("key")) {
            ooapiType = lfNews.getNewsFeedType().get("key");
        }

        // TÃ¡ÂºÂ¡o danh sÃƒÂ¡ch tÃƒÂªn Ã„â€˜a ngÃƒÂ´n ngÃ¡Â»Â¯ (hiÃ¡Â»â€¡n chÃ¡Â»â€° cÃƒÂ³ tiÃ¡ÂºÂ¿ng ViÃ¡Â»â€¡t)
        List<LocalizedString> names = Collections.singletonList(
                LocalizedString.builder()
                        .language("vi-VN")
                        .value(lfNews.getName())
                        .build()
        );

        // TÃ¡ÂºÂ¡o danh sÃƒÂ¡ch mÃƒÂ´ tÃ¡ÂºÂ£ Ã„â€˜a ngÃƒÂ´n ngÃ¡Â»Â¯ (hiÃ¡Â»â€¡n chÃ¡Â»â€° cÃƒÂ³ tiÃ¡ÂºÂ¿ng ViÃ¡Â»â€¡t)
        List<LocalizedString> descriptions = Collections.singletonList(
                LocalizedString.builder()
                        .language("vi-VN")
                        .value(lfNews.getDescription())
                        .build()
        );

        // SÃ¡Â»Â­ dÃ¡Â»Â¥ng externalReferenceCode lÃƒÂ m ID chÃƒÂ­nh, nÃ¡ÂºÂ¿u khÃƒÂ´ng cÃƒÂ³ thÃƒÂ¬ dÃƒÂ¹ng ID sÃ¡Â»â€˜
        String ooapiId = lfNews.getExternalReferenceCode() != null ?
                lfNews.getExternalReferenceCode() :
                String.valueOf(lfNews.getId());

        return OOAPINewsFeed.builder()
                .newsFeedId(ooapiId)
                .newsFeedType(ooapiType)
                .name(names)
                .description(descriptions)
                .consumers(Collections.emptyList()) // Ã„ÂÃ¡Â»Æ’ rÃ¡Â»â€”ng theo mÃ¡ÂºÂ«u OOAPI
                .ext(new HashMap<>()) // Ã„ÂÃ¡Â»Æ’ rÃ¡Â»â€”ng theo mÃ¡ÂºÂ«u OOAPI
                .build();
    }

    /**
     * XÃƒÂ¢y dÃ¡Â»Â±ng response OOAPI hoÃƒÂ n chÃ¡Â»â€°nh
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
            return true; // KhÃƒÂ´ng filter nÃ¡ÂºÂ¿u khÃƒÂ´ng cÃƒÂ³ consumer
        }
        // KiÃ¡Â»Æ’m tra xem item cÃƒÂ³ chÃ¡Â»Â©a consumer nÃƒÂ y khÃƒÂ´ng
        return item.getConsumers() != null && item.getConsumers().stream()
                .anyMatch(c -> c.getConsumerKey().equals(consumer));
    }

    /**
     * ÃƒÂp dÃ¡Â»Â¥ng pagination cho danh sÃƒÂ¡ch items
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
     * TÃƒÂ­nh tÃ¡Â»â€¢ng sÃ¡Â»â€˜ trang
     */
    private int calculateTotalPages(int totalItems, int pageSize) {
        return (int) Math.ceil((double) totalItems / pageSize);
    }

    /**
     * XÃƒÂ¢y dÃ¡Â»Â±ng response OOAPI rÃ¡Â»â€”ng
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
     * ChuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i danh sÃƒÂ¡ch NewsItem tÃ¡Â»Â« Liferay sang OOAPI
     * @param newsFeedId ID cÃ¡Â»Â§a newsFeed
     * @param pageSize SÃ¡Â»â€˜ lÃ†Â°Ã¡Â»Â£ng items trÃƒÂªn mÃ¡Â»â€”i trang
     * @param pageNumber SÃ¡Â»â€˜ trang cÃ¡ÂºÂ§n lÃ¡ÂºÂ¥y
     * @param consumer Consumer ID Ã„â€˜Ã¡Â»Æ’ lÃ¡Â»Âc
     * @param q TÃ¡Â»Â« khÃƒÂ³a tÃƒÂ¬m kiÃ¡ÂºÂ¿m
     * @param author LÃ¡Â»Âc theo tÃƒÂ¡c giÃ¡ÂºÂ£
     * @param sort SÃ¡ÂºÂ¯p xÃ¡ÂºÂ¿p theo trÃ†Â°Ã¡Â»Âng
     * @return Mono chÃ¡Â»Â©a OOAPINewsItemResponse
     */
    public Mono<OOAPINewsItemResponse> transformNewsItemsToOOAPI(String newsFeedId, Integer pageSize, 
                                                                   Integer pageNumber, String consumer, 
                                                                   String q, String author, String sort) {
        log.info("Ã°Å¸Å¡â‚¬ Starting NewsItems transformation to OOAPI for newsFeed: {}", newsFeedId);
        return liferayService.getNewsItemsByNewsFeedId(newsFeedId, q, author, sort)
                .flatMap(liferayResp -> {
                    if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("Ã¢Å¡Â Ã¯Â¸Â No news items found for newsFeed: {}", newsFeedId);
                        return Mono.just(buildEmptyNewsItemResponse(pageSize, pageNumber));
                    }

                    log.info("Ã°Å¸â€œÂ¦ Received {} news item(s) from Liferay. Processing...", liferayResp.getItems().size());

                    // Transform vÃƒÂ  filter items
                    List<OOAPINewsItem> ooapiItems = liferayResp.getItems().stream()
                            .map(item -> transformSingleNewsItem(item, newsFeedId))
                            .filter(item -> filterNewsItemByConsumer(item, consumer))
                            .filter(item -> filterNewsItemByAuthor(item, author))
                            .filter(item -> filterNewsItemByQuery(item, q))
                            .collect(Collectors.toList());

                    // ÃƒÂp dÃ¡Â»Â¥ng pagination
                    List<OOAPINewsItem> paginatedItems = applyNewsItemPagination(ooapiItems, pageSize, pageNumber);

                    log.info("Ã¢Å“â€¦ Successfully transformed and filtered {} news items (page {}/{}).", 
                            paginatedItems.size(), pageNumber, calculateTotalPages(ooapiItems.size(), pageSize));
                    return Mono.just(buildNewsItemResponse(liferayResp, paginatedItems, ooapiItems.size(), pageSize, pageNumber));
                });
    }

    /**
     * ChuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i mÃ¡Â»â„¢t LiferayNewsItem thÃƒÂ nh OOAPINewsItem
     */
    private OOAPINewsItem transformSingleNewsItem(LiferayNewsItem lfItem, String newsFeedId) {
        if (lfItem == null) {
            return null;
        }
        log.debug("Transforming news item: '{}' (ID: {})", lfItem.getName(), lfItem.getId());

        // LÃ¡ÂºÂ¥y newsItemType tÃ¡Â»Â« picklist key
        String ooapiType = "announcement"; // GiÃƒÂ¡ trÃ¡Â»â€¹ mÃ¡ÂºÂ·c Ã„â€˜Ã¡Â»â€¹nh
        if (lfItem.getNewsItemType() != null && lfItem.getNewsItemType().containsKey("key")) {
            ooapiType = lfItem.getNewsItemType().get("key");
        }

        // TÃ¡ÂºÂ¡o danh sÃƒÂ¡ch tÃƒÂªn Ã„â€˜a ngÃƒÂ´n ngÃ¡Â»Â¯
        List<LocalizedString> names = Collections.singletonList(
                LocalizedString.builder()
                        .language("vi-VN")
                        .value(lfItem.getName())
                        .build()
        );

        // TÃ¡ÂºÂ¡o danh sÃƒÂ¡ch content Ã„â€˜a ngÃƒÂ´n ngÃ¡Â»Â¯
        List<LocalizedString> contents = Collections.singletonList(
                LocalizedString.builder()
                        .language("vi-VN")
                        .value(lfItem.getContent() != null ? lfItem.getContent() : "")
                        .build()
        );

        // XÃ¡Â»Â­ lÃƒÂ½ authors - chuyÃ¡Â»Æ’n tÃ¡Â»Â« String sang List<String>
        List<String> authors = Collections.emptyList();
        if (lfItem.getAuthors() != null && !lfItem.getAuthors().isEmpty()) {
            authors = Collections.singletonList(lfItem.getAuthors());
        }

        // SÃ¡Â»Â­ dÃ¡Â»Â¥ng externalReferenceCode lÃƒÂ m ID chÃƒÂ­nh
        String ooapiId = lfItem.getExternalReferenceCode() != null ?
                lfItem.getExternalReferenceCode() :
                String.valueOf(lfItem.getId());

        // TÃ¡ÂºÂ¡o list newsFeeds chÃ¡Â»Â©a newsFeedId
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
     * XÃƒÂ¢y dÃ¡Â»Â±ng NewsItem response OOAPI hoÃƒÂ n chÃ¡Â»â€°nh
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
        // KiÃ¡Â»Æ’m tra xem author cÃƒÂ³ trong danh sÃƒÂ¡ch authors khÃƒÂ´ng (case-insensitive, trim whitespace)
        String normalizedAuthor = author.trim().toLowerCase();
        return item.getAuthors() != null && item.getAuthors().stream()
                .anyMatch(a -> a != null && a.trim().toLowerCase().contains(normalizedAuthor));
    }

    /**
     * Filter news items theo query (tÃƒÂ¬m trong name vÃƒÂ  content)
     */
    private boolean filterNewsItemByQuery(OOAPINewsItem item, String query) {
        if (query == null || query.isEmpty()) {
            return true;
        }
        String lowerQuery = query.toLowerCase();
        
        // TÃƒÂ¬m trong name
        boolean foundInName = item.getName() != null && item.getName().stream()
                .anyMatch(n -> n.getValue() != null && n.getValue().toLowerCase().contains(lowerQuery));
        
        // TÃƒÂ¬m trong content
        boolean foundInContent = item.getContent() != null && item.getContent().stream()
                .anyMatch(c -> c.getValue() != null && c.getValue().toLowerCase().contains(lowerQuery));
        
        return foundInName || foundInContent;
    }

    /**
     * ÃƒÂp dÃ¡Â»Â¥ng pagination cho danh sÃƒÂ¡ch news items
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
     * XÃƒÂ¢y dÃ¡Â»Â±ng NewsItem response OOAPI rÃ¡Â»â€”ng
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
     * ChuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i mÃ¡Â»â„¢t NewsItem tÃ¡Â»Â« Liferay sang OOAPI (cho endpoint lÃ¡ÂºÂ¥y theo ID)
     * @param newsItemId ID cÃ¡Â»Â§a newsItem cÃ¡ÂºÂ§n lÃ¡ÂºÂ¥y
     * @return Mono chÃ¡Â»Â©a OOAPISingleNewsItemResponse
     */
    public Mono<OOAPISingleNewsItemResponse> transformSingleNewsItemToOOAPI(String newsItemId) {
        log.info("Ã°Å¸Å¡â‚¬ Starting single NewsItem transformation to OOAPI for ID: {}", newsItemId);
        return liferayService.getNewsItemById(newsItemId)
                .map(liferayNewsItem -> {
                    log.info("Ã¢Å“â€¦ Successfully fetched and transforming news item: {}", liferayNewsItem.getName());
                    
                    // LÃ¡ÂºÂ¥y newsFeedId tÃ¡Â»Â« relation field
                    String newsFeedId = liferayNewsItem.getR_newsItems_c_newsFeedERC();
                    if (newsFeedId == null || newsFeedId.isEmpty()) {
                        // Fallback to numeric ID nÃ¡ÂºÂ¿u khÃƒÂ´ng cÃƒÂ³ ERC
                        Long numericFeedId = liferayNewsItem.getR_newsItems_c_newsFeedId();
                        newsFeedId = numericFeedId != null ? String.valueOf(numericFeedId) : "";
                    }
                    
                    OOAPINewsItem newsItem = transformSingleNewsItem(liferayNewsItem, newsFeedId);
                    
                    // Wrap vÃ¡Â»â€ºi ext ngoÃƒÂ i cÃƒÂ¹ng
                    return OOAPISingleNewsItemResponse.builder()
                            .newsItem(newsItem)
                            .ext(new HashMap<>()) // ext ngoÃƒÂ i cÃƒÂ¹ng
                            .build();
                })
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error transforming single news item with ID: {}", newsItemId, e));
    }
}
