package vn.edu.ctu.unified_ooapi_gateway.controller.news;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.news.ooapi.OOAPINewsFeedResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.news.ooapi.OOAPISingleNewsFeedResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.news.ooapi.OOAPINewsItemResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.news.ooapi.OOAPISingleNewsItemResponse;
import vn.edu.ctu.unified_ooapi_gateway.service.news.LiferayService; // Import LiferayService cho debug
import vn.edu.ctu.unified_ooapi_gateway.service.news.TransformService;

@Slf4j
@RestController
@RequestMapping("/api/ooapi") // Endpoint theo chuÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â©n chung
@RequiredArgsConstructor
public class NewsFeedController {

    private final TransformService transformService;
    private final LiferayService liferayService; // ThÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Âªm LiferayService cho endpoint debug

    /**
     * GET http://localhost:9093/api/ooapi/news-feeds
     * TrÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â£ vÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â danh sÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¡ch NewsFeed ÃƒÆ’Ã¢â‚¬Å¾ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â£ chuÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â©n hÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â³a OOAPI
     * 
     * @param pageSize SÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ lÃƒÆ’Ã¢â‚¬Â Ãƒâ€šÃ‚Â°ÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â£ng items trÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Âªn mÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã¢â‚¬Âi trang (default: 10, allowed: 10, 20, 50, 100, 250)
     * @param pageNumber SÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ trang cÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â§n lÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â¥y (bÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â¯t ÃƒÆ’Ã¢â‚¬Å¾ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â§u tÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â« 1)
     * @param consumer Consumer ID ÃƒÆ’Ã¢â‚¬Å¾ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€ Ã¢â‚¬â„¢ lÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Âc (theo chuÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â©n OOAPI)
     * @param q TÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â« khÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â³a tÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¬m kiÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â¿m (tÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¬m trong name, description)
     * @param newsFeedType LoÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â¡i newsfeed ÃƒÆ’Ã¢â‚¬Å¾ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€ Ã¢â‚¬â„¢ lÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Âc (organization, program, course, component, person, building, room)
     * @param sort SÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â¯p xÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â¿p theo trÃƒÆ’Ã¢â‚¬Â Ãƒâ€šÃ‚Â°ÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Âng (e.g., "name", "-name", "newsFeedId")
     * @return Mono chÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â©a OOAPINewsFeedResponse vÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‚Âºi pagination
     */
    @GetMapping(value = "/news-feeds", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPINewsFeedResponse> getNewsFeeds(
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false, defaultValue = "1") Integer pageNumber,
            @RequestParam(required = false) String consumer,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String newsFeedType,
            @RequestParam(required = false) String sort) {
        log.info("=== Received GET request for /api/ooapi/news-feeds ===");
        log.debug("Query params - pageSize: {}, pageNumber: {}, consumer: {}, q: {}, newsFeedType: {}, sort: {}",
                pageSize, pageNumber, consumer, q, newsFeedType, sort);
        return transformService.transformToOOAPI(pageSize, pageNumber, consumer, q, newsFeedType, sort)
                .doOnSuccess(resp -> log.info("ÃƒÆ’Ã‚Â¢Ãƒâ€¦Ã¢â‚¬Å“ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¦ Returned {} news feed items.", resp.getItems().size()))
                .doOnError(e -> log.error("ÃƒÆ’Ã‚Â¢Ãƒâ€šÃ‚ÂÃƒâ€¦Ã¢â‚¬â„¢ Error processing request for news-feeds", e));
    }

    /**
     * GET http://localhost:9093/api/ooapi/news-feeds/{newsFeedId}
     * TrÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â£ vÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â mÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢t NewsFeed cÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â¥ thÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€ Ã¢â‚¬â„¢ ÃƒÆ’Ã¢â‚¬Å¾ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â£ chuÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â©n hÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â³a OOAPI
     * @param newsFeedId ID cÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â§a newsfeed (cÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â³ thÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€ Ã¢â‚¬â„¢ lÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â  id sÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ hoÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â·c externalReferenceCode)
     * @return Mono chÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â©a OOAPISingleNewsFeedResponse vÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‚Âºi ext wrapper
     */
    @GetMapping(value = "/news-feeds/{newsFeedId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPISingleNewsFeedResponse> getNewsFeedById(@PathVariable String newsFeedId) {
        log.info("=== Received GET request for /api/ooapi/news-feeds/{} ===", newsFeedId);
        return transformService.transformSingleToOOAPI(newsFeedId)
                .doOnSuccess(item -> log.info("ÃƒÆ’Ã‚Â¢Ãƒâ€¦Ã¢â‚¬Å“ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¦ Returned news feed with wrapper ext"))
                .doOnError(e -> log.error("ÃƒÆ’Ã‚Â¢Ãƒâ€šÃ‚ÂÃƒâ€¦Ã¢â‚¬â„¢ Error processing request for news-feed with ID: {}", newsFeedId, e));
    }

    /**
     * GET http://localhost:9093/api/ooapi/news-feeds/{newsFeedId}/news-items
     * TrÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â£ vÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â danh sÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¡ch NewsItems liÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Âªn kÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â¿t vÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‚Âºi NewsFeed ÃƒÆ’Ã¢â‚¬Å¾ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â£ chuÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â©n hÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â³a OOAPI
     * 
     * @param newsFeedId ID cÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â§a newsfeed
     * @param pageSize SÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ lÃƒÆ’Ã¢â‚¬Â Ãƒâ€šÃ‚Â°ÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â£ng items trÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Âªn mÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã¢â‚¬Âi trang (default: 10, allowed: 10, 20, 50, 100, 250)
     * @param pageNumber SÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ trang cÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â§n lÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â¥y (bÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â¯t ÃƒÆ’Ã¢â‚¬Å¾ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â§u tÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â« 1)
     * @param consumer Consumer ID ÃƒÆ’Ã¢â‚¬Å¾ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€ Ã¢â‚¬â„¢ lÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Âc
     * @param q TÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â« khÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â³a tÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¬m kiÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â¿m (tÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¬m trong name, content)
     * @param author LÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Âc theo tÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¡c giÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â£
     * @param sort SÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â¯p xÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â¿p theo trÃƒÆ’Ã¢â‚¬Â Ãƒâ€šÃ‚Â°ÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Âng
     * @return Mono chÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â©a OOAPINewsItemResponse
     */
    @GetMapping(value = "/news-feeds/{newsFeedId}/news-items", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPINewsItemResponse> getNewsItemsByNewsFeedId(
            @PathVariable String newsFeedId,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false, defaultValue = "1") Integer pageNumber,
            @RequestParam(required = false) String consumer,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String sort) {
        log.info("=== Received GET request for /api/ooapi/news-feeds/{}/news-items ===", newsFeedId);
        log.debug("Query params - pageSize: {}, pageNumber: {}, consumer: {}, q: {}, author: {}, sort: {}",
                pageSize, pageNumber, consumer, q, author, sort);
        return transformService.transformNewsItemsToOOAPI(newsFeedId, pageSize, pageNumber, consumer, q, author, sort)
                .doOnSuccess(resp -> log.info("ÃƒÆ’Ã‚Â¢Ãƒâ€¦Ã¢â‚¬Å“ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¦ Returned {} news items for newsFeed {}", resp.getItems().size(), newsFeedId))
                .doOnError(e -> log.error("ÃƒÆ’Ã‚Â¢Ãƒâ€šÃ‚ÂÃƒâ€¦Ã¢â‚¬â„¢ Error processing request for news-items of newsFeed: {}", newsFeedId, e));
    }

    /**
     * GET http://localhost:9093/api/ooapi/news-items/{newsItemId}
     * TrÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â£ vÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â mÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢t NewsItem cÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â¥ thÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€ Ã¢â‚¬â„¢ ÃƒÆ’Ã¢â‚¬Å¾ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â£ chuÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â©n hÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â³a OOAPI
     * @param newsItemId ID cÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â§a newsItem (cÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â³ thÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€ Ã¢â‚¬â„¢ lÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â  id sÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ hoÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â·c externalReferenceCode)
     * @return Mono chÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â©a OOAPISingleNewsItemResponse vÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‚Âºi ext wrapper
     */
    @GetMapping(value = "/news-items/{newsItemId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPISingleNewsItemResponse> getNewsItemById(@PathVariable String newsItemId) {
        log.info("=== Received GET request for /api/ooapi/news-items/{} ===", newsItemId);
        return transformService.transformSingleNewsItemToOOAPI(newsItemId)
                .doOnSuccess(item -> log.info("ÃƒÆ’Ã‚Â¢Ãƒâ€¦Ã¢â‚¬Å“ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¦ Returned news item with wrapper ext"))
                .doOnError(e -> log.error("ÃƒÆ’Ã‚Â¢Ãƒâ€šÃ‚ÂÃƒâ€¦Ã¢â‚¬â„¢ Error processing request for news-item with ID: {}", newsItemId, e));
    }

    /**
     * GET http://localhost:9093/api/debug/liferay-newsfeeds
     * Endpoint ÃƒÆ’Ã¢â‚¬Å¾ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€ Ã¢â‚¬â„¢ xem dÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â¯ liÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¡u gÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“c trÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â£ vÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â tÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â« Liferay
     */
    @GetMapping(value = "/debug/liferay-newsfeeds", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.news.liferay.LiferayNewsFeedResponse> getLiferayNewsFeeds() {
        log.info("=== Received GET request for /api/debug/liferay-newsfeeds ===");
        return liferayService.getNewsFeeds(null, null, null, null)
                 .doOnError(e -> log.error("ÃƒÆ’Ã‚Â¢Ãƒâ€šÃ‚ÂÃƒâ€¦Ã¢â‚¬â„¢ Error fetching raw news feeds from Liferay for debug", e));
    }
}
