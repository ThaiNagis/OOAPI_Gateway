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
     */
    @GetMapping(value = "/rooms", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPIRoomResponse> getRooms() {
        log.info("=== Received GET request for /api/ooapi/rooms ===");
        return transformService.transformToOOAPI()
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
        return liferayService.getRooms();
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

