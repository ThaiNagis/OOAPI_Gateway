package vn.edu.ctu.unified_ooapi_gateway.controller.component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.component.ooapi.OOAPIComponent;
import vn.edu.ctu.unified_ooapi_gateway.service.component.TransformService;

@Slf4j
@RestController
@RequestMapping("/api/ooapi/components")
@RequiredArgsConstructor
public class ComponentController {

    private final TransformService transformService;

    /**
     * GET /api/ooapi/components/{componentId}
     * LÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â¥y thÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â´ng tin mÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢t component theo componentId (cÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â³ thÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€ Ã¢â‚¬â„¢ lÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â  ERC hoÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â·c ID sÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“)
     * vÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â  chuyÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€ Ã¢â‚¬â„¢n ÃƒÆ’Ã¢â‚¬Å¾ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¢i sang ÃƒÆ’Ã¢â‚¬Å¾ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¹nh dÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â¡ng OOAPI
     * 
     * VÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â­ dÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â¥:
     * - /api/ooapi/components/27cf0627-23b8-648a-d489-639d4dc9dc77 (ERC)
     * - /api/ooapi/components/38983 (ID)
     */
    @GetMapping(value = "/{componentId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPIComponent> getComponentById(@PathVariable String componentId) {
        log.info("ÃƒÆ’Ã‚Â°Ãƒâ€¦Ã‚Â¸ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œÃƒâ€šÃ‚Â¥ Received request to get component with componentId: {}", componentId);
        
        // KiÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€ Ã¢â‚¬â„¢m tra xem componentId cÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â³ phÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â£i lÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â  sÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ (ID) hay UUID (ERC)
        if (componentId.matches("\\d+")) {
            // NÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â¿u lÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â  sÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ thÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¬ gÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Âi theo ID
            log.debug("ComponentId is numeric, fetching by ID");
            return transformService.transformComponentById(componentId)
                    .doOnSuccess(result -> log.info("ÃƒÆ’Ã‚Â¢Ãƒâ€¦Ã¢â‚¬Å“ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¦ Successfully transformed component ID: {}", componentId))
                    .doOnError(error -> log.error("ÃƒÆ’Ã‚Â¢Ãƒâ€šÃ‚ÂÃƒâ€¦Ã¢â‚¬â„¢ Error transforming component ID: {}", componentId, error));
        } else {
            // NÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â¿u khÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â´ng phÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â£i sÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ (cÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â³ thÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€ Ã¢â‚¬â„¢ lÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â  UUID/ERC) thÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¬ gÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Âi theo ERC
            log.debug("ComponentId is not numeric, fetching by ERC");
            return transformService.transformComponentByErc(componentId)
                    .doOnSuccess(result -> log.info("ÃƒÆ’Ã‚Â¢Ãƒâ€¦Ã¢â‚¬Å“ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¦ Successfully transformed component ERC: {}", componentId))
                    .doOnError(error -> log.error("ÃƒÆ’Ã‚Â¢Ãƒâ€šÃ‚ÂÃƒâ€¦Ã¢â‚¬â„¢ Error transforming component ERC: {}", componentId, error));
        }
    }

    /**
     * GET /api/ooapi/components/{componentId}/offerings
     * LÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â¥y danh sÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¡ch offerings cÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â§a mÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢t component vÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â  chuyÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€ Ã¢â‚¬â„¢n ÃƒÆ’Ã¢â‚¬Å¾ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¢i sang ÃƒÆ’Ã¢â‚¬Å¾ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¹nh dÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â¡ng OOAPI
     * 
     * Query Parameters:
     * - pageSize: SÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ lÃƒÆ’Ã¢â‚¬Â Ãƒâ€šÃ‚Â°ÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â£ng items trÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Âªn mÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã¢â‚¬Âi page (default: 10)
     * - pageNumber: SÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ trang (default: 1)
     * - consumer: Filter theo consumer
     * - q: Search term cho name, abbreviation, description
     * - teachingLanguage: Filter theo teaching language (3 characters)
     * - resultExpected: Filter theo resultExpected (boolean)
     * - since: Filter offerings cÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â³ start date >= since (date)
     * - until: Filter offerings cÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â³ end date <= until (date)
     * - sort: Sort theo attributes (default: startDateTime)
     * 
     * VÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â­ dÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â¥:
     * - /api/ooapi/components/27cf0627-23b8-648a-d489-639d4dc9dc77/offerings?pageSize=20&pageNumber=1
     * - /api/ooapi/components/38983/offerings?teachingLanguage=nld&resultExpected=true
     */
    @GetMapping(value = "/{componentId}/offerings", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.component.ooapi.OOAPIOfferingResponse> getComponentOfferings(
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
        log.info("ÃƒÆ’Ã‚Â°Ãƒâ€¦Ã‚Â¸ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œÃƒâ€šÃ‚Â¥ Received request to get offerings for component: {} with params: pageSize={}, pageNumber={}, consumer={}, q={}, teachingLanguage={}, resultExpected={}, since={}, until={}, sort={}", 
                componentId, pageSize, pageNumber, consumer, q, teachingLanguage, resultExpected, since, until, sort);
        return transformService.transformComponentOfferings(componentId, pageSize, pageNumber, consumer, q, teachingLanguage, resultExpected, since, until, sort)
                .doOnSuccess(result -> log.info("ÃƒÆ’Ã‚Â¢Ãƒâ€¦Ã¢â‚¬Å“ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¦ Successfully transformed offerings for component: {}", componentId))
                .doOnError(error -> log.error("ÃƒÆ’Ã‚Â¢Ãƒâ€šÃ‚ÂÃƒâ€¦Ã¢â‚¬â„¢ Error transforming offerings for component: {}", componentId, error));
    }
}
