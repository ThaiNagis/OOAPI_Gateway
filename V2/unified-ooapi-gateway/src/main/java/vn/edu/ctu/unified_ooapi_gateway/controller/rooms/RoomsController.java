package vn.edu.ctu.unified_ooapi_gateway.controller.rooms;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.rooms.liferay.LiferayRoom;
import vn.edu.ctu.unified_ooapi_gateway.dto.rooms.liferay.LiferayRoomResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.rooms.ooapi.OOAPIRoom;
import vn.edu.ctu.unified_ooapi_gateway.dto.rooms.ooapi.OOAPIRoomResponse;
import vn.edu.ctu.unified_ooapi_gateway.service.rooms.LiferayService;
import vn.edu.ctu.unified_ooapi_gateway.service.rooms.TransformService;

@Slf4j
@RestController
@RequestMapping("/api/ooapi")
@RequiredArgsConstructor
public class RoomsController {

    private final TransformService transformService;
    private final LiferayService liferayService;

    /**
     * GET http://localhost:9091/api/ooapi/rooms
     * Tráº£ vá» dá»¯ liá»‡u Ä‘Ã£ chuáº©n hÃ³a OOAPI
     * 
     * @param primaryCode The primaryCode of the requested item
     * @param pageSize The number of items per page (default: 10)
     * @param pageNumber The page number to get (default: 1)
     * @param consumer Request entities meant for a specific consumer
     * @param q Filter by items having a name, abbreviation or description containing the given search term
     * @param roomType Filter by room type
     * @param sort Sort by one or more attributes (e.g., "name", "-name" for descending)
     */
    @GetMapping(value = "/rooms", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPIRoomResponse> getRooms(
            @org.springframework.web.bind.annotation.RequestParam(required = false) String primaryCode,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer pageSize,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer pageNumber,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String consumer,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String q,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String roomType,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String sort) {
        log.info("=== Received GET request for /api/ooapi/rooms ===");
        log.info("Query params: primaryCode={}, pageSize={}, pageNumber={}, consumer={}, q={}, roomType={}, sort={}",
                primaryCode, pageSize, pageNumber, consumer, q, roomType, sort);
        return transformService.transformToOOAPI(primaryCode, pageSize, pageNumber, consumer, q, roomType, sort)
                .doOnSuccess(response -> log.info("âœ… Successfully transformed and returned {} rooms.", response.getItems().size()));
    }

    /**
     * GET http://localhost:9091/api/ooapi/rooms/{roomId}
     * Tráº£ vá» thÃ´ng tin chi tiáº¿t 1 room theo OOAPI
     * 
     * @param roomId - cÃ³ thá»ƒ lÃ  externalReferenceCode (UUID) hoáº·c ID ná»™i bá»™ Liferay
     * 
     * VÃ­ dá»¥:
     * - http://localhost:9091/api/ooapi/rooms/622a44a4-94b5-ab2c-32b2-a39fdc789e4d (UUID)
     * - http://localhost:9091/api/ooapi/rooms/41779 (Liferay ID)
     */
    @GetMapping(value = "/rooms/{roomId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPIRoom> getRoomById(@PathVariable String roomId) {
        log.info("=== Received GET request for /api/ooapi/rooms/{} ===", roomId);
        return transformService.transformSingleRoom(roomId)
                .doOnSuccess(room -> log.info("âœ… Successfully transformed room: {}", room.getName().get(0).getValue()));
    }

    /**
     * GET http://localhost:9091/api/debug/liferay/rooms
     * Xem dá»¯ liá»‡u gá»‘c tá»« Liferay
     */
    @GetMapping("/debug/liferay/rooms")
    public Mono<LiferayRoomResponse> debugLiferayRooms() {
        return liferayService.getRooms(null, null, null, null, null);
    }

    /**
     * GET http://localhost:9091/api/debug/liferay/rooms/{roomId}
     * Xem dá»¯ liá»‡u gá»‘c cá»§a 1 room tá»« Liferay
     */
    @GetMapping("/debug/liferay/rooms/{roomId}")
    public Mono<LiferayRoom> debugLiferayRoomById(@PathVariable String roomId) {
        log.info("=== Received GET request for /api/debug/liferay/rooms/{} ===", roomId);
        return liferayService.getRoomById(roomId);
    }
}

