package vn.edu.ctu.rooms_gateway.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import vn.edu.ctu.rooms_gateway.dto.liferay.LiferayRoom;
import vn.edu.ctu.rooms_gateway.dto.liferay.LiferayRoomResponse;
import vn.edu.ctu.rooms_gateway.dto.ooapi.OOAPIRoom;
import vn.edu.ctu.rooms_gateway.dto.ooapi.OOAPIRoomResponse;
import vn.edu.ctu.rooms_gateway.service.LiferayService;
import vn.edu.ctu.rooms_gateway.service.TransformService;

@Slf4j
@RestController
@RequestMapping("/api/ooapi")
@RequiredArgsConstructor
public class RoomsController {

    private final TransformService transformService;
    private final LiferayService liferayService;

    /**
     * GET http://localhost:9091/api/ooapi/rooms
     * Trả về dữ liệu đã chuẩn hóa OOAPI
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
                .doOnSuccess(response -> log.info("✅ Successfully transformed and returned {} rooms.", response.getItems().size()));
    }

    /**
     * GET http://localhost:9091/api/ooapi/rooms/{roomId}
     * Trả về thông tin chi tiết 1 room theo OOAPI
     * 
     * @param roomId - có thể là externalReferenceCode (UUID) hoặc ID nội bộ Liferay
     * 
     * Ví dụ:
     * - http://localhost:9091/api/ooapi/rooms/622a44a4-94b5-ab2c-32b2-a39fdc789e4d (UUID)
     * - http://localhost:9091/api/ooapi/rooms/41779 (Liferay ID)
     */
    @GetMapping(value = "/rooms/{roomId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPIRoom> getRoomById(@PathVariable String roomId) {
        log.info("=== Received GET request for /api/ooapi/rooms/{} ===", roomId);
        return transformService.transformSingleRoom(roomId)
                .doOnSuccess(room -> log.info("✅ Successfully transformed room: {}", room.getName().get(0).getValue()));
    }

    /**
     * GET http://localhost:9091/api/debug/liferay/rooms
     * Xem dữ liệu gốc từ Liferay
     */
    @GetMapping("/debug/liferay/rooms")
    public Mono<LiferayRoomResponse> debugLiferayRooms() {
        return liferayService.getRooms(null, null, null, null, null);
    }

    /**
     * GET http://localhost:9091/api/debug/liferay/rooms/{roomId}
     * Xem dữ liệu gốc của 1 room từ Liferay
     */
    @GetMapping("/debug/liferay/rooms/{roomId}")
    public Mono<LiferayRoom> debugLiferayRoomById(@PathVariable String roomId) {
        log.info("=== Received GET request for /api/debug/liferay/rooms/{} ===", roomId);
        return liferayService.getRoomById(roomId);
    }
}

