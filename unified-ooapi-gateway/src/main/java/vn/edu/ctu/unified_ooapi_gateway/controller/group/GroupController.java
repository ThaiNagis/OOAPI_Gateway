package vn.edu.ctu.unified_ooapi_gateway.controller.group;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.group.ooapi.OOAPIGroupResponse;
import vn.edu.ctu.unified_ooapi_gateway.service.group.LiferayService; // Import LiferayService cho debug
import vn.edu.ctu.unified_ooapi_gateway.service.group.TransformService;

@Slf4j
@RestController
@RequestMapping("/api/ooapi") // Endpoint theo chuÃƒÂ¡Ã‚ÂºÃ‚Â©n chung
@RequiredArgsConstructor
public class GroupController {

    private final TransformService transformService;
    private final LiferayService liferayService; // ThÃƒÆ’Ã‚Âªm LiferayService cho endpoint debug
    private final vn.edu.ctu.unified_ooapi_gateway.service.group.PersonTransformService personTransformService;

    /**
     * GET http://localhost:9098/api/ooapi/groups
     * TrÃƒÂ¡Ã‚ÂºÃ‚Â£ vÃƒÂ¡Ã‚Â»Ã‚Â danh sÃƒÆ’Ã‚Â¡ch Groups Ãƒâ€žÃ¢â‚¬ËœÃƒÆ’Ã‚Â£ chuÃƒÂ¡Ã‚ÂºÃ‚Â©n hÃƒÆ’Ã‚Â³a OOAPI
     * 
     * @param primaryCode Filter by primaryCode
     * @param pageSize SÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœ lÃƒâ€ Ã‚Â°ÃƒÂ¡Ã‚Â»Ã‚Â£ng items mÃƒÂ¡Ã‚Â»Ã¢â‚¬â€i trang (default: 10, enum: 10, 20, 50, 100, 250)
     * @param pageNumber SÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœ trang bÃƒÂ¡Ã‚ÂºÃ‚Â¯t Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚ÂºÃ‚Â§u tÃƒÂ¡Ã‚Â»Ã‚Â« 1 (default: 1)
     * @param consumer Filter theo consumer key
     * @param q Search query (tÃƒÆ’Ã‚Â¬m trong name, abbreviation hoÃƒÂ¡Ã‚ÂºÃ‚Â·c description)
     * @param groupType Filter theo group type (learning group, class, team)
     * @param sort Sort by field(s), format: "groupId", "name", "startDate", "-groupId", "-name", "-startDate"
     */
    @GetMapping(value = "/groups", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPIGroupResponse> getGroups(
            @org.springframework.web.bind.annotation.RequestParam(required = false) String primaryCode,
            @org.springframework.web.bind.annotation.RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @org.springframework.web.bind.annotation.RequestParam(required = false, defaultValue = "1") Integer pageNumber,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String consumer,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String q,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String groupType,
            @org.springframework.web.bind.annotation.RequestParam(required = false) java.util.List<String> sort
    ) {
        log.info("=== Received GET request for /api/ooapi/groups ===");
        log.info("Parameters: primaryCode={}, pageSize={}, pageNumber={}, consumer={}, q={}, groupType={}, sort={}", 
                primaryCode, pageSize, pageNumber, consumer, q, groupType, sort);
        
        vn.edu.ctu.unified_ooapi_gateway.dto.group.GroupQueryParams params = vn.edu.ctu.unified_ooapi_gateway.dto.group.GroupQueryParams.builder()
                .primaryCode(primaryCode)
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .consumer(consumer)
                .q(q)
                .groupType(groupType)
                .sort(sort)
                .build();
        
        return transformService.transformToOOAPI(params)
                .doOnSuccess(resp -> log.info("ÃƒÂ¢Ã…â€œÃ¢â‚¬Â¦ Returned {} group items.", resp.getItems().size()))
                .doOnError(e -> log.error("ÃƒÂ¢Ã‚ÂÃ…â€™ Error processing request for groups", e));
    }

    /**
     * GET /api/ooapi/groups/{groupId}
     * LÃƒÂ¡Ã‚ÂºÃ‚Â¥y mÃƒÂ¡Ã‚Â»Ã¢â€žÂ¢t group theo ID (hÃƒÂ¡Ã‚Â»Ã¢â‚¬â€ trÃƒÂ¡Ã‚Â»Ã‚Â£ cÃƒÂ¡Ã‚ÂºÃ‚Â£ numeric ID vÃƒÆ’Ã‚Â  ERC)
     * 
     * @param groupId Group ID (numeric hoÃƒÂ¡Ã‚ÂºÃ‚Â·c ERC)
     */
    @GetMapping(value = "/groups/{groupId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.group.ooapi.OOAPIGroup> getGroupById(
            @org.springframework.web.bind.annotation.PathVariable String groupId
    ) {
        log.info("=== GET /api/ooapi/groups/{} ===", groupId);
        return transformService.getGroupById(groupId)
                .doOnSuccess(group -> log.info("ÃƒÂ¢Ã…â€œÃ¢â‚¬Â¦ Returned group: {}", group.getGroupId()))
                .doOnError(e -> log.error("ÃƒÂ¢Ã‚ÂÃ…â€™ Error fetching group {}", groupId, e));
    }

    /**
     * GET /api/ooapi/groups/{groupId}/persons
     * LÃƒÂ¡Ã‚ÂºÃ‚Â¥y danh sÃƒÆ’Ã‚Â¡ch persons trong mÃƒÂ¡Ã‚Â»Ã¢â€žÂ¢t group theo chuÃƒÂ¡Ã‚ÂºÃ‚Â©n OOAPI
     * 
     * @param groupId Group ID (hÃƒÂ¡Ã‚Â»Ã¢â‚¬â€ trÃƒÂ¡Ã‚Â»Ã‚Â£ cÃƒÂ¡Ã‚ÂºÃ‚Â£ numeric ID vÃƒÆ’Ã‚Â  ERC)
     * @param pageSize SÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœ lÃƒâ€ Ã‚Â°ÃƒÂ¡Ã‚Â»Ã‚Â£ng items mÃƒÂ¡Ã‚Â»Ã¢â‚¬â€i trang (default: 20)
     * @param pageNumber SÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœ trang bÃƒÂ¡Ã‚ÂºÃ‚Â¯t Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚ÂºÃ‚Â§u tÃƒÂ¡Ã‚Â»Ã‚Â« 1 (default: 1)
     * @param consumer Filter theo consumer key
     * @param q Search query (tÃƒÆ’Ã‚Â¬m trong givenName, surname, displayName, mail)
     * @param affiliations Filter theo affiliations (student, employee, etc.)
     * @param sort Sort by field(s), format: "field,direction" (direction: asc/desc, default: asc)
     */
    @GetMapping(value = "/groups/{groupId}/persons", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.group.ooapi.OOAPIPersonResponse> getPersonGroups(
            @org.springframework.web.bind.annotation.PathVariable String groupId,
            @org.springframework.web.bind.annotation.RequestParam(required = false, defaultValue = "20") Integer pageSize,
            @org.springframework.web.bind.annotation.RequestParam(required = false, defaultValue = "1") Integer pageNumber,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String consumer,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String q,
            @org.springframework.web.bind.annotation.RequestParam(required = false) java.util.List<String> affiliations,
            @org.springframework.web.bind.annotation.RequestParam(required = false) java.util.List<String> sort
    ) {
        log.info("=== GET /api/ooapi/groups/{}/persons ===", groupId);
        log.info("Parameters: pageSize={}, pageNumber={}, consumer={}, q={}, affiliations={}, sort={}", 
                pageSize, pageNumber, consumer, q, affiliations, sort);
        
        vn.edu.ctu.unified_ooapi_gateway.dto.group.GroupQueryParams params = vn.edu.ctu.unified_ooapi_gateway.dto.group.GroupQueryParams.builder()
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .consumer(consumer)
                .q(q)
                .affiliations(affiliations)
                .sort(sort)
                .build();
        
        return personTransformService.getPersonsByGroupId(groupId, params)
                .doOnSuccess(resp -> log.info("ÃƒÂ¢Ã…â€œÃ¢â‚¬Â¦ Returned {} person items for group {}", 
                        resp.getItems().size(), groupId))
                .doOnError(e -> log.error("ÃƒÂ¢Ã‚ÂÃ…â€™ Error fetching persons for group {}", groupId, e));
    }

    /**
     * GET http://localhost:9097/api/debug/liferay-groups
     * Endpoint Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã†â€™ xem dÃƒÂ¡Ã‚Â»Ã‚Â¯ liÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¡u gÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœc trÃƒÂ¡Ã‚ÂºÃ‚Â£ vÃƒÂ¡Ã‚Â»Ã‚Â tÃƒÂ¡Ã‚Â»Ã‚Â« Liferay
     */
    @GetMapping(value = "/debug/liferay-groups", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.group.liferay.LiferayGroupResponse> getLiferayGroups() {
        log.info("=== Received GET request for /api/debug/liferay-groups ===");
        return liferayService.getGroups()
                 .doOnError(e -> log.error("ÃƒÂ¢Ã‚ÂÃ…â€™ Error fetching raw groups from Liferay for debug", e));
    }
}