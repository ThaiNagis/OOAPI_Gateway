package vn.edu.ctu.news_gateway.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import vn.edu.ctu.news_gateway.dto.ooapi.OOAPINewsFeedResponse;
import vn.edu.ctu.news_gateway.dto.ooapi.OOAPISingleNewsFeedResponse;
import vn.edu.ctu.news_gateway.dto.ooapi.OOAPINewsItemResponse;
import vn.edu.ctu.news_gateway.dto.ooapi.OOAPISingleNewsItemResponse;
import vn.edu.ctu.news_gateway.service.LiferayService; // Import LiferayService cho debug
import vn.edu.ctu.news_gateway.service.TransformService;

@Slf4j
@RestController
@RequestMapping("/api/ooapi") // Endpoint theo chuẩn chung
@RequiredArgsConstructor
public class NewsFeedController {

    private final TransformService transformService;
    private final LiferayService liferayService; // Thêm LiferayService cho endpoint debug

    /**
     * GET http://localhost:9093/api/ooapi/news-feeds
     * Trả về danh sách NewsFeed đã chuẩn hóa OOAPI
     * 
     * @param pageSize Số lượng items trên mỗi trang (default: 10, allowed: 10, 20, 50, 100, 250)
     * @param pageNumber Số trang cần lấy (bắt đầu từ 1)
     * @param consumer Consumer ID để lọc (theo chuẩn OOAPI)
     * @param q Từ khóa tìm kiếm (tìm trong name, description)
     * @param newsFeedType Loại newsfeed để lọc (organization, program, course, component, person, building, room)
     * @param sort Sắp xếp theo trường (e.g., "name", "-name", "newsFeedId")
     * @return Mono chứa OOAPINewsFeedResponse với pagination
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
                .doOnSuccess(resp -> log.info("✅ Returned {} news feed items.", resp.getItems().size()))
                .doOnError(e -> log.error("❌ Error processing request for news-feeds", e));
    }

    /**
     * GET http://localhost:9093/api/ooapi/news-feeds/{newsFeedId}
     * Trả về một NewsFeed cụ thể đã chuẩn hóa OOAPI
     * @param newsFeedId ID của newsfeed (có thể là id số hoặc externalReferenceCode)
     * @return Mono chứa OOAPISingleNewsFeedResponse với ext wrapper
     */
    @GetMapping(value = "/news-feeds/{newsFeedId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPISingleNewsFeedResponse> getNewsFeedById(@PathVariable String newsFeedId) {
        log.info("=== Received GET request for /api/ooapi/news-feeds/{} ===", newsFeedId);
        return transformService.transformSingleToOOAPI(newsFeedId)
                .doOnSuccess(item -> log.info("✅ Returned news feed with wrapper ext"))
                .doOnError(e -> log.error("❌ Error processing request for news-feed with ID: {}", newsFeedId, e));
    }

    /**
     * GET http://localhost:9093/api/ooapi/news-feeds/{newsFeedId}/news-items
     * Trả về danh sách NewsItems liên kết với NewsFeed đã chuẩn hóa OOAPI
     * 
     * @param newsFeedId ID của newsfeed
     * @param pageSize Số lượng items trên mỗi trang (default: 10, allowed: 10, 20, 50, 100, 250)
     * @param pageNumber Số trang cần lấy (bắt đầu từ 1)
     * @param consumer Consumer ID để lọc
     * @param q Từ khóa tìm kiếm (tìm trong name, content)
     * @param author Lọc theo tác giả
     * @param sort Sắp xếp theo trường
     * @return Mono chứa OOAPINewsItemResponse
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
                .doOnSuccess(resp -> log.info("✅ Returned {} news items for newsFeed {}", resp.getItems().size(), newsFeedId))
                .doOnError(e -> log.error("❌ Error processing request for news-items of newsFeed: {}", newsFeedId, e));
    }

    /**
     * GET http://localhost:9093/api/ooapi/news-items/{newsItemId}
     * Trả về một NewsItem cụ thể đã chuẩn hóa OOAPI
     * @param newsItemId ID của newsItem (có thể là id số hoặc externalReferenceCode)
     * @return Mono chứa OOAPISingleNewsItemResponse với ext wrapper
     */
    @GetMapping(value = "/news-items/{newsItemId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPISingleNewsItemResponse> getNewsItemById(@PathVariable String newsItemId) {
        log.info("=== Received GET request for /api/ooapi/news-items/{} ===", newsItemId);
        return transformService.transformSingleNewsItemToOOAPI(newsItemId)
                .doOnSuccess(item -> log.info("✅ Returned news item with wrapper ext"))
                .doOnError(e -> log.error("❌ Error processing request for news-item with ID: {}", newsItemId, e));
    }

    /**
     * GET http://localhost:9093/api/debug/liferay-newsfeeds
     * Endpoint để xem dữ liệu gốc trả về từ Liferay
     */
    @GetMapping(value = "/debug/liferay-newsfeeds", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<vn.edu.ctu.news_gateway.dto.liferay.LiferayNewsFeedResponse> debugLiferayNewsFeeds() {
        log.info("=== Received GET request for /api/debug/liferay-newsfeeds ===");
        return liferayService.getNewsFeeds(null, null, null, null)
                 .doOnError(e -> log.error("❌ Error fetching raw news feeds from Liferay for debug", e));
    }
}
