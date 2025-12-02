package vn.edu.ctu.unified_ooapi_gateway.controller.buildings;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import vn.edu.ctu.unified_ooapi_gateway.dto.buildings.ooapi.OOAPIRoomResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.buildings.ooapi.OOAPIBuildingResponse;
import vn.edu.ctu.unified_ooapi_gateway.service.buildings.*;

@Slf4j
@RestController
@RequestMapping("/api/ooapi")
@RequiredArgsConstructor

public class BuildingsController {

    private final TransformService transformService;
    private final LiferayService liferayService;

    /**
     * GET http://localhost:9090/api/ooapi/buildings
     * TrÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â£ vÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â dÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â¯ liÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¡u ÃƒÆ’Ã¢â‚¬Å¾ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â£ chuÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â©n hÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â³a OOAPI
     * 
     * Query Parameters:
     * - primaryCode: Filter by primary code
     * - pageSize: Number of items per page (default: 10)
     * - pageNumber: Page number starting at 1 (default: 1)
     * - consumer: Filter by consumer
     * - q: Search term for name/abbreviation/description
     * - sort: Sort by attributes (e.g., "name", "-buildingId")
     */
    @GetMapping(value = "/buildings", produces = MediaType.APPLICATION_JSON_VALUE)
    public OOAPIBuildingResponse getBuildings(
            @RequestParam(required = false) String primaryCode,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false, defaultValue = "1") Integer pageNumber,
            @RequestParam(required = false) String consumer,
            @RequestParam(required = false) String q,
            @RequestParam(required = false, defaultValue = "name") String sort) {
        log.info("=== GET /api/ooapi/buildings (primaryCode={}, pageSize={}, pageNumber={}, consumer={}, q={}, sort={}) ===",
                primaryCode, pageSize, pageNumber, consumer, q, sort);
        OOAPIBuildingResponse response = transformService.transformToOOAPI(
                primaryCode, pageSize, pageNumber, consumer, q, sort).block();
        if (response != null) {
            log.info("ÃƒÆ’Ã‚Â¢Ãƒâ€¦Ã¢â‚¬Å“ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¦ Returned {} buildings", response.getItems().size());
        }
        return response;
    }

    /**
     * GET http://localhost:9090/api/ooapi/buildings/{buildingId}
     * TrÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚ÂºÃƒâ€šÃ‚Â£ vÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â mÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢t building theo buildingId (externalReferenceCode)
     */
    @GetMapping(value = "/buildings/{buildingId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public vn.edu.ctu.unified_ooapi_gateway.dto.buildings.ooapi.OOAPIBuilding getBuildingById(
            @PathVariable String buildingId) {
        log.info("=== GET /api/ooapi/buildings/{} ===", buildingId);
        try {
            vn.edu.ctu.unified_ooapi_gateway.dto.buildings.ooapi.OOAPIBuilding building = 
                transformService.transformBuildingById(buildingId).block();
            if (building != null) {
                log.info("ÃƒÆ’Ã‚Â¢Ãƒâ€¦Ã¢â‚¬Å“ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¦ Returned building: {}", building.getBuildingId());
            }
            return building;
        } catch (Exception e) {
            log.error("ÃƒÆ’Ã‚Â¢Ãƒâ€šÃ‚ÂÃƒâ€¦Ã¢â‚¬â„¢ Error getting building {}: {}", buildingId, e.getMessage());
            throw e;
        }
    }

    /**
     * GET http://localhost:9090/api/ooapi/buildings/{buildingId}/rooms
     * 
     * Query Parameters:
     * - pageSize: Number of items per page (default: 10)
     * - pageNumber: Page number starting at 1 (default: 1)
     * - consumer: Filter by consumer
     * - q: Search term for room name/abbreviation
     * - roomType: Filter by room type (e.g., "lecture hall", "laboratory")
     * - sort: Sort by attributes (e.g., "name", "-roomId")
     */
    @GetMapping(value = "/buildings/{buildingId}/rooms", produces = MediaType.APPLICATION_JSON_VALUE)
    public OOAPIRoomResponse getRoomsByBuildingId(
            @PathVariable String buildingId,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false, defaultValue = "1") Integer pageNumber,
            @RequestParam(required = false) String consumer,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String roomType,
            @RequestParam(required = false, defaultValue = "name") String sort) {
        log.info("=== GET /api/ooapi/buildings/{}/rooms (pageSize={}, pageNumber={}, consumer={}, q={}, roomType={}, sort={}) ===",
                buildingId, pageSize, pageNumber, consumer, q, roomType, sort);
        try {
            OOAPIRoomResponse response = transformService.transformRoomsByBuildingId(
                    buildingId, pageSize, pageNumber, consumer, q, roomType, sort).block();
            if (response != null) {
                log.info("ÃƒÆ’Ã‚Â¢Ãƒâ€¦Ã¢â‚¬Å“ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¦ Returned {} rooms for building {}", response.getItems().size(), buildingId);
            }
            return response;
        } catch (Exception e) {
            log.error("ÃƒÆ’Ã‚Â¢Ãƒâ€šÃ‚ÂÃƒâ€¦Ã¢â‚¬â„¢ Error getting rooms for building {}: {}", buildingId, e.getMessage());
            throw e;
        }
    }

    /**
     * GET http://localhost:9090/api/debug/liferay
     * Xem dÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â¯ liÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¡u gÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»ÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“c tÃƒÆ’Ã‚Â¡Ãƒâ€šÃ‚Â»Ãƒâ€šÃ‚Â« Liferay
     */
    @GetMapping("/debug/liferay")
    public String debugLiferay() {
        var resp = liferayService.getBuildings(null, null, null, null).block();
        if (resp == null) return "No data";
        
        StringBuilder sb = new StringBuilder();
        sb.append("Total Count: ").append(resp.getTotalCount()).append("\n");
        sb.append("Page: ").append(resp.getPage()).append("\n");
        sb.append("Buildings:\n");
        if (resp.getItems() != null) {
            resp.getItems().forEach(b -> {
                sb.append("  - ID: ").append(b.getId())
                  .append(", Name: ").append(b.getName())
                  .append(", BuildingID: ").append(b.getBuildingID())
                  .append(", Status: ").append(b.getStatus())
                  .append("\n");
            });
        }
        return sb.toString();
    }

}