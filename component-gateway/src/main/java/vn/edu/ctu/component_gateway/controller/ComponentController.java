package vn.edu.ctu.component_gateway.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import vn.edu.ctu.component_gateway.dto.ooapi.OOAPIComponent;
import vn.edu.ctu.component_gateway.service.TransformService;

@Slf4j
@RestController
@RequestMapping("/api/ooapi/components")
@RequiredArgsConstructor
public class ComponentController {

    private final TransformService transformService;

    /**
     * GET /api/ooapi/components/{componentId}
     * Lấy thông tin một component theo componentId (có thể là ERC hoặc ID số)
     * và chuyển đổi sang định dạng OOAPI
     * 
     * Ví dụ:
     * - /api/ooapi/components/27cf0627-23b8-648a-d489-639d4dc9dc77 (ERC)
     * - /api/ooapi/components/38983 (ID)
     */
    @GetMapping(value = "/{componentId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPIComponent> getComponentById(@PathVariable String componentId) {
        log.info("📥 Received request to get component with componentId: {}", componentId);
        
        // Kiểm tra xem componentId có phải là số (ID) hay UUID (ERC)
        if (componentId.matches("\\d+")) {
            // Nếu là số thì gọi theo ID
            log.debug("ComponentId is numeric, fetching by ID");
            return transformService.transformComponentById(componentId)
                    .doOnSuccess(result -> log.info("✅ Successfully transformed component ID: {}", componentId))
                    .doOnError(error -> log.error("❌ Error transforming component ID: {}", componentId, error));
        } else {
            // Nếu không phải số (có thể là UUID/ERC) thì gọi theo ERC
            log.debug("ComponentId is not numeric, fetching by ERC");
            return transformService.transformComponentByErc(componentId)
                    .doOnSuccess(result -> log.info("✅ Successfully transformed component ERC: {}", componentId))
                    .doOnError(error -> log.error("❌ Error transforming component ERC: {}", componentId, error));
        }
    }

    /**
     * GET /api/ooapi/components/{componentId}/offerings
     * Lấy danh sách offerings của một component và chuyển đổi sang định dạng OOAPI
     * 
     * Query Parameters:
     * - pageSize: Số lượng items trên mỗi page (default: 10)
     * - pageNumber: Số trang (default: 1)
     * - consumer: Filter theo consumer
     * - q: Search term cho name, abbreviation, description
     * - teachingLanguage: Filter theo teaching language (3 characters)
     * - resultExpected: Filter theo resultExpected (boolean)
     * - since: Filter offerings có start date >= since (date)
     * - until: Filter offerings có end date <= until (date)
     * - sort: Sort theo attributes (default: startDateTime)
     * 
     * Ví dụ:
     * - /api/ooapi/components/27cf0627-23b8-648a-d489-639d4dc9dc77/offerings?pageSize=20&pageNumber=1
     * - /api/ooapi/components/38983/offerings?teachingLanguage=nld&resultExpected=true
     */
    @GetMapping(value = "/{componentId}/offerings", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<vn.edu.ctu.component_gateway.dto.ooapi.OOAPIOfferingResponse> getComponentOfferings(
            @PathVariable String componentId,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false, defaultValue = "1") Integer pageNumber,
            @RequestParam(required = false) String consumer,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String teachingLanguage,
            @RequestParam(required = false) Boolean resultExpected,
            @RequestParam(required = false) String since,
            @RequestParam(required = false) String until,
            @RequestParam(required = false, defaultValue = "startDateTime") String sort) {
        log.info("📥 Received request to get offerings for component: {} with params: pageSize={}, pageNumber={}, consumer={}, q={}, teachingLanguage={}, resultExpected={}, since={}, until={}, sort={}", 
                componentId, pageSize, pageNumber, consumer, q, teachingLanguage, resultExpected, since, until, sort);
        return transformService.transformComponentOfferings(componentId, pageSize, pageNumber, consumer, q, teachingLanguage, resultExpected, since, until, sort)
                .doOnSuccess(result -> log.info("✅ Successfully transformed offerings for component: {}", componentId))
                .doOnError(error -> log.error("❌ Error transforming offerings for component: {}", componentId, error));
    }
}
