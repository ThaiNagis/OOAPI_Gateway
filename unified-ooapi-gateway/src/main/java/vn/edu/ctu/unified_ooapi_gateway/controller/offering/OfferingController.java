package vn.edu.ctu.unified_ooapi_gateway.controller.offering;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.offering.ooapi.GroupsResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.offering.ooapi.OOAPIOffering;
import vn.edu.ctu.unified_ooapi_gateway.service.offering.GroupTransformService;
import vn.edu.ctu.unified_ooapi_gateway.service.offering.LiferayService;
import vn.edu.ctu.unified_ooapi_gateway.service.offering.TransformService;

@Slf4j
@RestController
@RequestMapping("/api/ooapi") // Endpoint theo chuÃƒÂ¡Ã‚ÂºÃ‚Â©n chung
@RequiredArgsConstructor
public class OfferingController {

    private final TransformService transformService;
    private final GroupTransformService groupTransformService;
    private final vn.edu.ctu.unified_ooapi_gateway.service.offering.AssociationTransformService associationTransformService;
    private final LiferayService liferayService; // ThÃƒÆ’Ã‚Âªm LiferayService cho endpoint debug

    /**
     * GET http://localhost:9099/api/ooapi/offerings/{offeringId}
     * TrÃƒÂ¡Ã‚ÂºÃ‚Â£ vÃƒÂ¡Ã‚Â»Ã‚Â mÃƒÂ¡Ã‚Â»Ã¢â€žÂ¢t Offering Ãƒâ€žÃ¢â‚¬ËœÃƒÆ’Ã‚Â£ chuÃƒÂ¡Ã‚ÂºÃ‚Â©n hÃƒÆ’Ã‚Â³a OOAPI
     * {offeringId} cÃƒÆ’Ã‚Â³ thÃƒÂ¡Ã‚Â»Ã†â€™ lÃƒÆ’Ã‚Â  ExternalReferenceCode hoÃƒÂ¡Ã‚ÂºÃ‚Â·c ID sÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœ
     */
    @GetMapping(value = "/offerings/{offeringId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<OOAPIOffering>> getOfferingById(@PathVariable String offeringId) {
        log.info("=== Received GET request for /api/ooapi/offerings/{} ===", offeringId);
        
        // KiÃƒÂ¡Ã‚Â»Ã†â€™m tra xem offeringId lÃƒÆ’Ã‚Â  sÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœ hay chuÃƒÂ¡Ã‚Â»Ã¢â‚¬â€i
        Mono<OOAPIOffering> result;
        try {
            Long id = Long.parseLong(offeringId);
            // NÃƒÂ¡Ã‚ÂºÃ‚Â¿u lÃƒÆ’Ã‚Â  sÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœ, gÃƒÂ¡Ã‚Â»Ã‚Âi theo ID
            log.debug("Detected numeric ID, fetching by ID: {}", id);
            result = transformService.transformOfferingById(id);
        } catch (NumberFormatException e) {
            // NÃƒÂ¡Ã‚ÂºÃ‚Â¿u khÃƒÆ’Ã‚Â´ng phÃƒÂ¡Ã‚ÂºÃ‚Â£i sÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœ, gÃƒÂ¡Ã‚Â»Ã‚Âi theo ERC
            log.debug("Detected ERC string, fetching by ERC: {}", offeringId);
            result = transformService.transformOfferingByErc(offeringId);
        }
        
        return result
                .map(ooapiOffering -> {
                    log.info("ÃƒÂ¢Ã…â€œÃ¢â‚¬Â¦ Successfully transformed offering with ID: {}", offeringId);
                    return ResponseEntity.ok(ooapiOffering);
                })
                .doOnError(e -> log.error("ÃƒÂ¢Ã‚ÂÃ…â€™ Error processing request for offering {}: {}", offeringId, e.getMessage()))
                // BÃƒÂ¡Ã‚ÂºÃ‚Â¯t lÃƒÂ¡Ã‚Â»Ã¢â‚¬â€i (vÃƒÆ’Ã‚Â­ dÃƒÂ¡Ã‚Â»Ã‚Â¥ 404 tÃƒÂ¡Ã‚Â»Ã‚Â« LiferayService) vÃƒÆ’Ã‚Â  trÃƒÂ¡Ã‚ÂºÃ‚Â£ vÃƒÂ¡Ã‚Â»Ã‚Â 404 cho client
                .onErrorResume(ResponseStatusException.class, 
                    ex -> Mono.just(ResponseEntity.status(ex.getStatusCode()).body(null)))
                // BÃƒÂ¡Ã‚ÂºÃ‚Â¯t cÃƒÆ’Ã‚Â¡c lÃƒÂ¡Ã‚Â»Ã¢â‚¬â€i chung khÃƒÆ’Ã‚Â¡c
                .onErrorResume(e -> Mono.just(ResponseEntity.status(500).body(null)));
    }

    /**
     * GET http://localhost:9099/api/ooapi/offerings/{offeringId}/groups
     * TrÃƒÂ¡Ã‚ÂºÃ‚Â£ vÃƒÂ¡Ã‚Â»Ã‚Â danh sÃƒÆ’Ã‚Â¡ch Groups cÃƒÂ¡Ã‚Â»Ã‚Â§a mÃƒÂ¡Ã‚Â»Ã¢â€žÂ¢t Offering Ãƒâ€žÃ¢â‚¬ËœÃƒÆ’Ã‚Â£ chuÃƒÂ¡Ã‚ÂºÃ‚Â©n hÃƒÆ’Ã‚Â³a OOAPI
     * {offeringId} cÃƒÆ’Ã‚Â³ thÃƒÂ¡Ã‚Â»Ã†â€™ lÃƒÆ’Ã‚Â  ExternalReferenceCode hoÃƒÂ¡Ã‚ÂºÃ‚Â·c ID sÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœ
     * 
     * Query Parameters:
     * - pageSize: SÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœ lÃƒâ€ Ã‚Â°ÃƒÂ¡Ã‚Â»Ã‚Â£ng items trÃƒÆ’Ã‚Âªn mÃƒÂ¡Ã‚Â»Ã¢â‚¬â€i trang (default: 10, enum: 10, 20, 50, 100, 250)
     * - pageNumber: SÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœ trang (bÃƒÂ¡Ã‚ÂºÃ‚Â¯t Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚ÂºÃ‚Â§u tÃƒÂ¡Ã‚Â»Ã‚Â« 1)
     * - consumer: LÃƒÂ¡Ã‚Â»Ã‚Âc theo consumer key
     * - q: TÃƒÆ’Ã‚Â¬m kiÃƒÂ¡Ã‚ÂºÃ‚Â¿m theo name, abbreviation, description
     * - groupType: LÃƒÂ¡Ã‚Â»Ã‚Âc theo loÃƒÂ¡Ã‚ÂºÃ‚Â¡i group (learning group, class, team)
     * - sort: SÃƒÂ¡Ã‚ÂºÃ‚Â¯p xÃƒÂ¡Ã‚ÂºÃ‚Â¿p (vÃƒÆ’Ã‚Â­ dÃƒÂ¡Ã‚Â»Ã‚Â¥: name, -startDate)
     */
    @GetMapping(value = "/offerings/{offeringId}/groups", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<GroupsResponse>> getGroupsForOffering(
            @PathVariable String offeringId,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) Integer pageNumber,
            @RequestParam(required = false) String consumer,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String groupType,
            @RequestParam(required = false) String sort) {
        
        log.info("=== Received GET request for /api/ooapi/offerings/{}/groups with params: pageSize={}, pageNumber={}, consumer={}, q={}, groupType={}, sort={} ===", 
                 offeringId, pageSize, pageNumber, consumer, q, groupType, sort);
        
        // KiÃƒÂ¡Ã‚Â»Ã†â€™m tra xem offeringId lÃƒÆ’Ã‚Â  sÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœ hay chuÃƒÂ¡Ã‚Â»Ã¢â‚¬â€i
        Mono<GroupsResponse> result;
        try {
            Long id = Long.parseLong(offeringId);
            // NÃƒÂ¡Ã‚ÂºÃ‚Â¿u lÃƒÆ’Ã‚Â  sÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœ, gÃƒÂ¡Ã‚Â»Ã‚Âi theo ID
            log.debug("Detected numeric ID, fetching groups by offering ID: {}", id);
            result = groupTransformService.transformGroupsForOffering(id, pageSize, pageNumber, consumer, q, groupType, sort);
        } catch (NumberFormatException e) {
            // NÃƒÂ¡Ã‚ÂºÃ‚Â¿u khÃƒÆ’Ã‚Â´ng phÃƒÂ¡Ã‚ÂºÃ‚Â£i sÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœ, gÃƒÂ¡Ã‚Â»Ã‚Âi theo ERC
            log.debug("Detected ERC string, fetching groups by offering ERC: {}", offeringId);
            result = groupTransformService.transformGroupsForOfferingByErc(offeringId, pageSize, pageNumber, consumer, q, groupType, sort);
        }
        
        return result
                .map(groupsResponse -> {
                    log.info("ÃƒÂ¢Ã…â€œÃ¢â‚¬Â¦ Successfully transformed {} groups for offering: {}", 
                             groupsResponse.getItems() != null ? groupsResponse.getItems().size() : 0, offeringId);
                    return ResponseEntity.ok(groupsResponse);
                })
                .doOnError(e -> log.error("ÃƒÂ¢Ã‚ÂÃ…â€™ Error processing groups request for offering {}: {}", offeringId, e.getMessage()))
                .onErrorResume(ResponseStatusException.class, 
                    ex -> Mono.just(ResponseEntity.status(ex.getStatusCode()).body(null)))
                .onErrorResume(e -> Mono.just(ResponseEntity.status(500).body(null)));
    }

    /**
     * GET http://localhost:9099/api/ooapi/offerings/{offeringId}/associations
     * TrÃƒÂ¡Ã‚ÂºÃ‚Â£ vÃƒÂ¡Ã‚Â»Ã‚Â danh sÃƒÆ’Ã‚Â¡ch Associations cÃƒÂ¡Ã‚Â»Ã‚Â§a mÃƒÂ¡Ã‚Â»Ã¢â€žÂ¢t Offering Ãƒâ€žÃ¢â‚¬ËœÃƒÆ’Ã‚Â£ chuÃƒÂ¡Ã‚ÂºÃ‚Â©n hÃƒÆ’Ã‚Â³a OOAPI
     * {offeringId} cÃƒÆ’Ã‚Â³ thÃƒÂ¡Ã‚Â»Ã†â€™ lÃƒÆ’Ã‚Â  ExternalReferenceCode hoÃƒÂ¡Ã‚ÂºÃ‚Â·c ID sÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœ
     * 
     * Query Parameters:
     * - pageSize: SÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœ lÃƒâ€ Ã‚Â°ÃƒÂ¡Ã‚Â»Ã‚Â£ng items trÃƒÆ’Ã‚Âªn mÃƒÂ¡Ã‚Â»Ã¢â‚¬â€i trang (default: 20)
     * - pageNumber: SÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœ trang (bÃƒÂ¡Ã‚ÂºÃ‚Â¯t Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚ÂºÃ‚Â§u tÃƒÂ¡Ã‚Â»Ã‚Â« 1)
     * - associationType: LÃƒÂ¡Ã‚Â»Ã‚Âc theo loÃƒÂ¡Ã‚ÂºÃ‚Â¡i association
     * - state: LÃƒÂ¡Ã‚Â»Ã‚Âc theo trÃƒÂ¡Ã‚ÂºÃ‚Â¡ng thÃƒÆ’Ã‚Â¡i
     * - q: TÃƒÆ’Ã‚Â¬m kiÃƒÂ¡Ã‚ÂºÃ‚Â¿m
     * - sort: SÃƒÂ¡Ã‚ÂºÃ‚Â¯p xÃƒÂ¡Ã‚ÂºÃ‚Â¿p
     * - consumer: LÃƒÂ¡Ã‚Â»Ã‚Âc theo consumer key
     */
    @GetMapping(value = "/offerings/{offeringId}/associations", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<vn.edu.ctu.unified_ooapi_gateway.dto.offering.ooapi.AssociationsResponse>> getAssociationsForOffering(
            @PathVariable String offeringId,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) Integer pageNumber,
            @RequestParam(required = false) String associationType,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String state,
            @RequestParam(name = "result-state", required = false) String resultState,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String consumer) {
        
        log.info("=== Received GET request for /api/ooapi/offerings/{}/associations with params: pageSize={}, pageNumber={}, associationType={}, role={}, state={}, resultState={}, q={}, sort={}, consumer={} ===", 
                 offeringId, pageSize, pageNumber, associationType, role, state, resultState, q, sort, consumer);
        
        // KiÃƒÂ¡Ã‚Â»Ã†â€™m tra xem offeringId lÃƒÆ'Ã‚Â  sÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœ hay chuÃƒÂ¡Ã‚Â»Ã¢â‚¬â€i
        Mono<vn.edu.ctu.unified_ooapi_gateway.dto.offering.ooapi.AssociationsResponse> result;
        try {
            Long id = Long.parseLong(offeringId);
            // NÃƒÂ¡Ã‚ÂºÃ‚Â¿u lÃƒÆ’Ã‚Â  sÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœ, gÃƒÂ¡Ã‚Â»Ã‚Âi theo ID
            log.debug("Detected numeric ID, fetching associations by offering ID: {}", id);
            result = associationTransformService.transformAssociationsForOffering(
                    id, pageSize, pageNumber, associationType, role, state, resultState, q, sort, consumer);
        } catch (NumberFormatException e) {
            // NÃƒÂ¡Ã‚ÂºÃ‚Â¿u khÃƒÆ’Ã‚Â´ng phÃƒÂ¡Ã‚ÂºÃ‚Â£i sÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœ, gÃƒÂ¡Ã‚Â»Ã‚Âi theo ERC (UUID)
            log.debug("Detected ERC format, fetching associations by offering ERC: {}", offeringId);
            result = associationTransformService.transformAssociationsForOfferingByErc(
                    offeringId, pageSize, pageNumber, associationType, role, state, resultState, q, sort, consumer);
        }
        
        return result
                .map(associationsResponse -> {
                    log.info("ÃƒÂ¢Ã…â€œÃ¢â‚¬Â¦ Successfully transformed {} associations for offering: {}", 
                             associationsResponse.getItems() != null ? associationsResponse.getItems().size() : 0, offeringId);
                    return ResponseEntity.ok(associationsResponse);
                })
                .doOnError(e -> log.error("ÃƒÂ¢Ã‚ÂÃ…â€™ Error processing associations request for offering {}: {}", offeringId, e.getMessage()))
                .onErrorResume(ResponseStatusException.class, 
                    ex -> Mono.just(ResponseEntity.status(ex.getStatusCode()).body(null)))
                .onErrorResume(e -> Mono.just(ResponseEntity.status(500).body(null)));
    }

    /**
     * GET http://localhost:9099/api/debug/liferay-offerings/{offeringId}
     * Endpoint Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã†â€™ xem dÃƒÂ¡Ã‚Â»Ã‚Â¯ liÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¡u gÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœc trÃƒÂ¡Ã‚ÂºÃ‚Â£ vÃƒÂ¡Ã‚Â»Ã‚Â tÃƒÂ¡Ã‚Â»Ã‚Â« Liferay
     */
    @GetMapping(value = "/debug/liferay-offerings/{offeringId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.offering.liferay.LiferayOffering> debugLiferayOffering(@PathVariable String offeringId) {
        log.info("=== Received GET request for /api/debug/liferay-offerings/{} ===", offeringId);
        
        try {
            Long id = Long.parseLong(offeringId);
            return liferayService.getOfferingById(id)
                    .doOnError(e -> log.error("ÃƒÂ¢Ã‚ÂÃ…â€™ Error fetching raw offering from Liferay for debug", e));
        } catch (NumberFormatException e) {
            return liferayService.getOfferingByErc(offeringId)
                    .doOnError(err -> log.error("ÃƒÂ¢Ã‚ÂÃ…â€™ Error fetching raw offering from Liferay for debug", err));
        }
    }
}