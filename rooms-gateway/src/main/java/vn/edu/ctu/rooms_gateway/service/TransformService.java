package vn.edu.ctu.rooms_gateway.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.edu.ctu.rooms_gateway.dto.liferay.LiferayGeolocation;
import vn.edu.ctu.rooms_gateway.dto.liferay.LiferayRoom;
import vn.edu.ctu.rooms_gateway.dto.liferay.LiferayRoomResponse;
import vn.edu.ctu.rooms_gateway.dto.ooapi.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransformService {

    private final LiferayService liferayService;

    public Mono<OOAPIRoomResponse> transformToOOAPI(String primaryCode, Integer pageSize, Integer pageNumber,
                                                     String consumer, String q, String roomType, String sort) {
        return liferayService.getRooms(primaryCode, pageSize, pageNumber, q, sort)
                .flatMap(liferayResp -> {
                    // Transform từng room với geolocation (async)
                    Flux<OOAPIRoom> roomFlux = Flux.fromIterable(liferayResp.getItems())
                            .flatMap(this::transformRoomWithGeolocation);
                    
                    // Filter by roomType nếu có (xử lý ở tầng Gateway)
                    if (StringUtils.hasText(roomType)) {
                        final String normalizedRoomType = roomType.toLowerCase().replace(" ", "");
                        roomFlux = roomFlux.filter(room -> {
                            if (room.getRoomType() == null) return false;
                            String roomTypeNormalized = room.getRoomType().toLowerCase().replace(" ", "");
                            return roomTypeNormalized.contains(normalizedRoomType) || 
                                   normalizedRoomType.contains(roomTypeNormalized);
                        });
                    }
                    
                    // Filter by consumer nếu có (xử lý ở tầng OOAPI)
                    if (StringUtils.hasText(consumer)) {
                        roomFlux = roomFlux.filter(room -> 
                            room.getConsumers() != null && 
                            room.getConsumers().stream()
                                .anyMatch(c -> consumer.equals(c.getConsumerKey()))
                        );
                    }
                    
                    return roomFlux.collectList()
                            .map(ooapiItems -> buildResponse(liferayResp, ooapiItems));
                });
    }

    /**
     * Transform 1 room từ Liferay sang OOAPI (bao gồm geolocation)
     */
    public Mono<OOAPIRoom> transformSingleRoom(String roomId) {
        log.info("🔄 Transforming single room: {}", roomId);
        return liferayService.getRoomById(roomId)
                .flatMap(this::transformRoomWithGeolocation)
                .doOnSuccess(room -> 
                    log.info("✅ Successfully transformed room: {}", room.getRoomId()));
    }

    /**
     * Transform room và lấy geolocation nếu có
     */
    private Mono<OOAPIRoom> transformRoomWithGeolocation(LiferayRoom lf) {
        // Ưu tiên dùng ERC, nếu không có thì dùng ID
        final String geoId;
        if (lf.getGeolocationERC() != null && !lf.getGeolocationERC().trim().isEmpty()) {
            geoId = lf.getGeolocationERC();
            log.debug("📍 Room {} has geolocationERC: {}", lf.getName(), geoId);
        } else if (lf.getGeolocationId() != null) {
            geoId = String.valueOf(lf.getGeolocationId());
            log.debug("📍 Room {} has geolocationId: {}", lf.getName(), geoId);
        } else {
            geoId = null;
        }
        
        // Nếu có geolocation ID/ERC, lấy thông tin geolocation từ API
        if (geoId != null) {
            log.info("🌍 Fetching geolocation {} for room {}", geoId, lf.getName());
            return liferayService.getGeolocationById(geoId)
                    .flatMap(geo -> {
                        log.info("✅ Geolocation found: lat={}, lng={}", geo.getLatitude(), geo.getLongitude());
                        return Mono.fromSupplier(() -> transformRoom(lf, geo));
                    })
                    .switchIfEmpty(Mono.fromSupplier(() -> {
                        log.warn("⚠️ Geolocation {} not found for room {}, returning without coordinates", geoId, lf.getName());
                        return transformRoom(lf, null);
                    }))
                    .onErrorResume(e -> {
                        log.error("❌ Error fetching geolocation {}: {}", geoId, e.getMessage());
                        return Mono.fromSupplier(() -> transformRoom(lf, null));
                    });
        }

        log.debug("⚠️ Room {} does not have geolocation", lf.getName());
        return Mono.fromSupplier(() -> transformRoom(lf, null));
    }

    /**
     * Transform room với geolocation data
     */
    private OOAPIRoom transformRoom(LiferayRoom lf, LiferayGeolocation geo) {
        // Lấy roomType từ Map, xử lý trường hợp null
        String roomType = "general";
        if (lf.getRoomType() != null && lf.getRoomType().containsKey("name")) {
            roomType = lf.getRoomType().get("name");
        }

        // Transform geolocation nếu có
        Geolocation geolocation = null;
        if (geo != null && geo.getLatitude() != null && geo.getLongitude() != null) {
            geolocation = Geolocation.builder()
                    .latitude(geo.getLatitude())
                    .longitude(geo.getLongitude())
                    .build();
            log.debug("📍 Geolocation added for room {}: lat={}, lng={}", 
                     lf.getName(), geo.getLatitude(), geo.getLongitude());
        }

        return OOAPIRoom.builder()
                .roomId(lf.getExternalReferenceCode())
                .primaryCode(PrimaryCode.builder()
                        .codeType("identifier")
                        .code(lf.getRoomID())
                        .build())
                .roomType(roomType)
                .abbreviation(lf.getAbbreviation())
                .name(Collections.singletonList(
                        LocalizedString.builder().language("vi-VN").value(lf.getName()).build()
                ))
                .description(Collections.singletonList(
                        LocalizedString.builder().language("vi-VN").value("Phòng " + lf.getName()).build()
                ))
                .totalSeats(lf.getTotalSeats())
                .availableSeats(lf.getAvailableSeats())
                .floor(lf.getFloor())
                .wing(lf.getWing())
                .geolocation(geolocation) // Thêm geolocation
                .building(lf.getBuildingERC())
                .otherCodes(Collections.singletonList(
                        Code.builder().codeType("liferayId").code(String.valueOf(lf.getId())).build()
                ))
                .consumers(Collections.emptyList())
                .ext(new HashMap<>())
                .build();
    }

    private OOAPIRoomResponse buildResponse(LiferayRoomResponse lf, List<OOAPIRoom> items) {
        return OOAPIRoomResponse.builder()
                .pageSize(lf.getPageSize())
                .pageNumber(lf.getPage())
                .totalPages(lf.getLastPage())
                .hasNextPage(lf.getPage() < lf.getLastPage())
                .hasPreviousPage(lf.getPage() > 1)
                .items(items)
                .ext(new HashMap<>())
                .build();
    }
}
