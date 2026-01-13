package vn.edu.ctu.offering_gateway.controller;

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
import vn.edu.ctu.offering_gateway.dto.ooapi.GroupsResponse;
import vn.edu.ctu.offering_gateway.dto.ooapi.OOAPIOffering;
import vn.edu.ctu.offering_gateway.service.GroupTransformService;
import vn.edu.ctu.offering_gateway.service.LiferayService;
import vn.edu.ctu.offering_gateway.service.TransformService;

@Slf4j
@RestController
@RequestMapping("/api/ooapi") // Endpoint theo chuẩn chung
@RequiredArgsConstructor
public class OfferingController {

    private final TransformService transformService;
    private final GroupTransformService groupTransformService;
    private final vn.edu.ctu.offering_gateway.service.AssociationTransformService associationTransformService;
    private final LiferayService liferayService; // Thêm LiferayService cho endpoint debug

    /**
     * GET http://localhost:9099/api/ooapi/offerings/{offeringId}
     * Trả về một Offering đã chuẩn hóa OOAPI
     * {offeringId} có thể là ExternalReferenceCode hoặc ID số
     */
    @GetMapping(value = "/offerings/{offeringId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<OOAPIOffering>> getOfferingById(@PathVariable String offeringId) {
        log.info("=== Received GET request for /api/ooapi/offerings/{} ===", offeringId);
        
        // Kiểm tra xem offeringId là số hay chuỗi
        Mono<OOAPIOffering> result;
        try {
            Long id = Long.parseLong(offeringId);
            // Nếu là số, gọi theo ID
            log.debug("Detected numeric ID, fetching by ID: {}", id);
            result = transformService.transformOfferingById(id);
        } catch (NumberFormatException e) {
            // Nếu không phải số, gọi theo ERC
            log.debug("Detected ERC string, fetching by ERC: {}", offeringId);
            result = transformService.transformOfferingByErc(offeringId);
        }
        
        return result
                .map(ooapiOffering -> {
                    log.info("✅ Successfully transformed offering with ID: {}", offeringId);
                    return ResponseEntity.ok(ooapiOffering);
                })
                .doOnError(e -> log.error("❌ Error processing request for offering {}: {}", offeringId, e.getMessage()))
                // Bắt lỗi (ví dụ 404 từ LiferayService) và trả về 404 cho client
                .onErrorResume(ResponseStatusException.class, 
                    ex -> Mono.just(ResponseEntity.status(ex.getStatusCode()).body(null)))
                // Bắt các lỗi chung khác
                .onErrorResume(e -> Mono.just(ResponseEntity.status(500).body(null)));
    }

    /**
     * GET http://localhost:9099/api/ooapi/offerings/{offeringId}/groups
     * Trả về danh sách Groups của một Offering đã chuẩn hóa OOAPI
     * {offeringId} có thể là ExternalReferenceCode hoặc ID số
     * 
     * Query Parameters:
     * - pageSize: Số lượng items trên mỗi trang (default: 10, enum: 10, 20, 50, 100, 250)
     * - pageNumber: Số trang (bắt đầu từ 1)
     * - consumer: Lọc theo consumer key
     * - q: Tìm kiếm theo name, abbreviation, description
     * - groupType: Lọc theo loại group (learning group, class, team)
     * - sort: Sắp xếp (ví dụ: name, -startDate)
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
        
        // Kiểm tra xem offeringId là số hay chuỗi
        Mono<GroupsResponse> result;
        try {
            Long id = Long.parseLong(offeringId);
            // Nếu là số, gọi theo ID
            log.debug("Detected numeric ID, fetching groups by offering ID: {}", id);
            result = groupTransformService.transformGroupsForOffering(id, pageSize, pageNumber, consumer, q, groupType, sort);
        } catch (NumberFormatException e) {
            // Nếu không phải số, gọi theo ERC
            log.debug("Detected ERC string, fetching groups by offering ERC: {}", offeringId);
            result = groupTransformService.transformGroupsForOfferingByErc(offeringId, pageSize, pageNumber, consumer, q, groupType, sort);
        }
        
        return result
                .map(groupsResponse -> {
                    log.info("✅ Successfully transformed {} groups for offering: {}", 
                             groupsResponse.getItems() != null ? groupsResponse.getItems().size() : 0, offeringId);
                    return ResponseEntity.ok(groupsResponse);
                })
                .doOnError(e -> log.error("❌ Error processing groups request for offering {}: {}", offeringId, e.getMessage()))
                .onErrorResume(ResponseStatusException.class, 
                    ex -> Mono.just(ResponseEntity.status(ex.getStatusCode()).body(null)))
                .onErrorResume(e -> Mono.just(ResponseEntity.status(500).body(null)));
    }

    /**
     * GET http://localhost:9099/api/ooapi/offerings/{offeringId}/associations
     * Trả về danh sách Associations của một Offering đã chuẩn hóa OOAPI
     * {offeringId} có thể là ExternalReferenceCode hoặc ID số
     * 
     * Query Parameters:
     * - pageSize: Số lượng items trên mỗi trang (default: 20)
     * - pageNumber: Số trang (bắt đầu từ 1)
     * - associationType: Lọc theo loại association
     * - state: Lọc theo trạng thái
     * - q: Tìm kiếm
     * - sort: Sắp xếp
     * - consumer: Lọc theo consumer key
     */
    @GetMapping(value = "/offerings/{offeringId}/associations", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<vn.edu.ctu.offering_gateway.dto.ooapi.AssociationsResponse>> getAssociationsForOffering(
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
        
        // Kiểm tra xem offeringId là số hay chuỗi
        Mono<vn.edu.ctu.offering_gateway.dto.ooapi.AssociationsResponse> result;
        try {
            Long id = Long.parseLong(offeringId);
            // Nếu là số, gọi theo ID
            log.debug("Detected numeric ID, fetching associations by offering ID: {}", id);
            result = associationTransformService.transformAssociationsForOffering(
                    id, pageSize, pageNumber, associationType, role, state, resultState, q, sort, consumer);
        } catch (NumberFormatException e) {
            // Nếu không phải số, gọi theo ERC (UUID)
            log.debug("Detected ERC format, fetching associations by offering ERC: {}", offeringId);
            result = associationTransformService.transformAssociationsForOfferingByErc(
                    offeringId, pageSize, pageNumber, associationType, role, state, resultState, q, sort, consumer);
        }
        
        return result
                .map(associationsResponse -> {
                    log.info("✅ Successfully transformed {} associations for offering: {}", 
                             associationsResponse.getItems() != null ? associationsResponse.getItems().size() : 0, offeringId);
                    return ResponseEntity.ok(associationsResponse);
                })
                .doOnError(e -> log.error("❌ Error processing associations request for offering {}: {}", offeringId, e.getMessage()))
                .onErrorResume(ResponseStatusException.class, 
                    ex -> Mono.just(ResponseEntity.status(ex.getStatusCode()).body(null)))
                .onErrorResume(e -> Mono.just(ResponseEntity.status(500).body(null)));
    }

    /**
     * GET http://localhost:9099/api/debug/liferay-offerings/{offeringId}
     * Endpoint để xem dữ liệu gốc trả về từ Liferay
     */
    @GetMapping(value = "/debug/liferay-offerings/{offeringId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<vn.edu.ctu.offering_gateway.dto.liferay.LiferayOffering> debugLiferayOffering(@PathVariable String offeringId) {
        log.info("=== Received GET request for /api/debug/liferay-offerings/{} ===", offeringId);
        
        try {
            Long id = Long.parseLong(offeringId);
            return liferayService.getOfferingById(id)
                    .doOnError(e -> log.error("❌ Error fetching raw offering from Liferay for debug", e));
        } catch (NumberFormatException e) {
            return liferayService.getOfferingByErc(offeringId)
                    .doOnError(err -> log.error("❌ Error fetching raw offering from Liferay for debug", err));
        }
    }
}