package vn.edu.ctu.group_gateway.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import vn.edu.ctu.group_gateway.dto.ooapi.OOAPIGroupResponse;
import vn.edu.ctu.group_gateway.service.LiferayService; // Import LiferayService cho debug
import vn.edu.ctu.group_gateway.service.TransformService;

@Slf4j
@RestController
@RequestMapping("/api/ooapi") // Endpoint theo chuẩn chung
@RequiredArgsConstructor
public class GroupController {

    private final TransformService transformService;
    private final LiferayService liferayService; // Thêm LiferayService cho endpoint debug
    private final vn.edu.ctu.group_gateway.service.PersonTransformService personTransformService;

    /**
     * GET http://localhost:9098/api/ooapi/groups
     * Trả về danh sách Groups đã chuẩn hóa OOAPI
     * 
     * @param primaryCode Filter by primaryCode
     * @param pageSize Số lượng items mỗi trang (default: 10, enum: 10, 20, 50, 100, 250)
     * @param pageNumber Số trang bắt đầu từ 1 (default: 1)
     * @param consumer Filter theo consumer key
     * @param q Search query (tìm trong name, abbreviation hoặc description)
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
        
        vn.edu.ctu.group_gateway.dto.GroupQueryParams params = vn.edu.ctu.group_gateway.dto.GroupQueryParams.builder()
                .primaryCode(primaryCode)
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .consumer(consumer)
                .q(q)
                .groupType(groupType)
                .sort(sort)
                .build();
        
        return transformService.transformToOOAPI(params)
                .doOnSuccess(resp -> log.info("✅ Returned {} group items.", resp.getItems().size()))
                .doOnError(e -> log.error("❌ Error processing request for groups", e));
    }

    /**
     * GET /api/ooapi/groups/{groupId}
     * Lấy một group theo ID (hỗ trợ cả numeric ID và ERC)
     * 
     * @param groupId Group ID (numeric hoặc ERC)
     */
    @GetMapping(value = "/groups/{groupId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<vn.edu.ctu.group_gateway.dto.ooapi.OOAPIGroup> getGroupById(
            @org.springframework.web.bind.annotation.PathVariable String groupId
    ) {
        log.info("=== GET /api/ooapi/groups/{} ===", groupId);
        return transformService.getGroupById(groupId)
                .doOnSuccess(group -> log.info("✅ Returned group: {}", group.getGroupId()))
                .doOnError(e -> log.error("❌ Error fetching group {}", groupId, e));
    }

    /**
     * GET /api/ooapi/groups/{groupId}/persons
     * Lấy danh sách persons trong một group theo chuẩn OOAPI
     * 
     * @param groupId Group ID (hỗ trợ cả numeric ID và ERC)
     * @param pageSize Số lượng items mỗi trang (default: 20)
     * @param pageNumber Số trang bắt đầu từ 1 (default: 1)
     * @param consumer Filter theo consumer key
     * @param q Search query (tìm trong givenName, surname, displayName, mail)
     * @param affiliations Filter theo affiliations (student, employee, etc.)
     * @param sort Sort by field(s), format: "field,direction" (direction: asc/desc, default: asc)
     */
    @GetMapping(value = "/groups/{groupId}/persons", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<vn.edu.ctu.group_gateway.dto.ooapi.OOAPIPersonResponse> getPersonsByGroupId(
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
        
        vn.edu.ctu.group_gateway.dto.GroupQueryParams params = vn.edu.ctu.group_gateway.dto.GroupQueryParams.builder()
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .consumer(consumer)
                .q(q)
                .affiliations(affiliations)
                .sort(sort)
                .build();
        
        return personTransformService.getPersonsByGroupId(groupId, params)
                .doOnSuccess(resp -> log.info("✅ Returned {} person items for group {}", 
                        resp.getItems().size(), groupId))
                .doOnError(e -> log.error("❌ Error fetching persons for group {}", groupId, e));
    }

    /**
     * GET http://localhost:9097/api/debug/liferay-groups
     * Endpoint để xem dữ liệu gốc trả về từ Liferay
     */
    @GetMapping(value = "/debug/liferay-groups", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<vn.edu.ctu.group_gateway.dto.liferay.LiferayGroupResponse> debugLiferayGroups() {
        log.info("=== Received GET request for /api/debug/liferay-groups ===");
        return liferayService.getGroups()
                 .doOnError(e -> log.error("❌ Error fetching raw groups from Liferay for debug", e));
    }
}