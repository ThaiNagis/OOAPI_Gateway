package vn.edu.ctu.unified_ooapi_gateway.service.rooms;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.rooms.liferay.LiferayGeolocation;
import vn.edu.ctu.unified_ooapi_gateway.dto.rooms.liferay.LiferayRoom;
import vn.edu.ctu.unified_ooapi_gateway.dto.rooms.liferay.LiferayRoomResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.rooms.ooapi.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;

@Slf4j
@Service("roomsTransformService")
@RequiredArgsConstructor
public class TransformService {

    private final LiferayService liferayService;

    public Mono<OOAPIRoomResponse> transformToOOAPI(String primaryCode, Integer pageSize, Integer pageNumber,
                                                     String consumer, String q, String roomType, String sort) {
        return liferayService.getRooms(primaryCode, pageSize, pageNumber, q, sort)
                .flatMap(liferayResp -> {
                    // Transform tÃ¡Â»Â«ng room vÃ¡Â»â€ºi geolocation (async)
                    Flux<OOAPIRoom> roomFlux = Flux.fromIterable(liferayResp.getItems())
                            .flatMap(this::transformRoomWithGeolocation);
                    
                    // Filter by roomType nÃ¡ÂºÂ¿u cÃƒÂ³ (xÃ¡Â»Â­ lÃƒÂ½ Ã¡Â»Å¸ tÃ¡ÂºÂ§ng Gateway)
                    if (StringUtils.hasText(roomType)) {
                        final String normalizedRoomType = roomType.toLowerCase().replace(" ", "");
                        roomFlux = roomFlux.filter(room -> {
                            if (room.getRoomType() == null) return false;
                            String roomTypeNormalized = room.getRoomType().toLowerCase().replace(" ", "");
                            return roomTypeNormalized.contains(normalizedRoomType) || 
                                   normalizedRoomType.contains(roomTypeNormalized);
                        });
                    }
                    
                    // Filter by consumer nÃ¡ÂºÂ¿u cÃƒÂ³ (xÃ¡Â»Â­ lÃƒÂ½ Ã¡Â»Å¸ tÃ¡ÂºÂ§ng OOAPI)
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
     * Transform 1 room tÃ¡Â»Â« Liferay sang OOAPI (bao gÃ¡Â»â€œm geolocation)
     */
    public Mono<OOAPIRoom> transformSingleRoom(String roomId) {
        log.info("Ã°Å¸â€â€ž Transforming single room: {}", roomId);
        return liferayService.getRoomById(roomId)
                .flatMap(this::transformRoomWithGeolocation)
                .doOnSuccess(room -> 
                    log.info("Ã¢Å“â€¦ Successfully transformed room: {}", room.getRoomId()));
    }

    /**
     * Transform room vÃƒÂ  lÃ¡ÂºÂ¥y geolocation nÃ¡ÂºÂ¿u cÃƒÂ³
     */
    private Mono<OOAPIRoom> transformRoomWithGeolocation(LiferayRoom lf) {
        // Ã†Â¯u tiÃƒÂªn dÃƒÂ¹ng ERC, nÃ¡ÂºÂ¿u khÃƒÂ´ng cÃƒÂ³ thÃƒÂ¬ dÃƒÂ¹ng ID
        final String geoId;
        if (lf.getGeolocationERC() != null && !lf.getGeolocationERC().trim().isEmpty()) {
            geoId = lf.getGeolocationERC();
            log.debug("Ã°Å¸â€œÂ Room {} has geolocationERC: {}", lf.getName(), geoId);
        } else if (lf.getGeolocationId() != null) {
            geoId = String.valueOf(lf.getGeolocationId());
            log.debug("Ã°Å¸â€œÂ Room {} has geolocationId: {}", lf.getName(), geoId);
        } else {
            geoId = null;
        }
        
        // NÃ¡ÂºÂ¿u cÃƒÂ³ geolocation ID/ERC, lÃ¡ÂºÂ¥y thÃƒÂ´ng tin geolocation tÃ¡Â»Â« API
        if (geoId != null) {
            log.info("Ã°Å¸Å’Â Fetching geolocation {} for room {}", geoId, lf.getName());
            return liferayService.getGeolocationById(geoId)
                    .flatMap(geo -> {
                        log.info("Ã¢Å“â€¦ Geolocation found: lat={}, lng={}", geo.getLatitude(), geo.getLongitude());
                        return Mono.fromSupplier(() -> transformRoom(lf, geo));
                    })
                    .switchIfEmpty(Mono.fromSupplier(() -> {
                        log.warn("Ã¢Å¡Â Ã¯Â¸Â Geolocation {} not found for room {}, returning without coordinates", geoId, lf.getName());
                        return transformRoom(lf, null);
                    }))
                    .onErrorResume(e -> {
                        log.error("Ã¢ÂÅ’ Error fetching geolocation {}: {}", geoId, e.getMessage());
                        return Mono.fromSupplier(() -> transformRoom(lf, null));
                    });
        }

        log.debug("Ã¢Å¡Â Ã¯Â¸Â Room {} does not have geolocation", lf.getName());
        return Mono.fromSupplier(() -> transformRoom(lf, null));
    }

    /**
     * Transform room vÃ¡Â»â€ºi geolocation data
     */
    private OOAPIRoom transformRoom(LiferayRoom lf, LiferayGeolocation geo) {
        // LÃ¡ÂºÂ¥y roomType tÃ¡Â»Â« Map, xÃ¡Â»Â­ lÃƒÂ½ trÃ†Â°Ã¡Â»Âng hÃ¡Â»Â£p null
        String roomType = "general";
        if (lf.getRoomType() != null && lf.getRoomType().containsKey("name")) {
            roomType = lf.getRoomType().get("name");
        }

        // Transform geolocation nÃ¡ÂºÂ¿u cÃƒÂ³
        Geolocation geolocation = null;
        if (geo != null && geo.getLatitude() != null && geo.getLongitude() != null) {
            geolocation = Geolocation.builder()
                    .latitude(geo.getLatitude())
                    .longitude(geo.getLongitude())
                    .build();
            log.debug("Ã°Å¸â€œÂ Geolocation added for room {}: lat={}, lng={}", 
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
                        LocalizedString.builder().language("vi-VN").value("PhÃƒÂ²ng " + lf.getName()).build()
                ))
                .totalSeats(lf.getTotalSeats())
                .availableSeats(lf.getAvailableSeats())
                .floor(lf.getFloor())
                .wing(lf.getWing())
                .geolocation(geolocation) // ThÃƒÂªm geolocation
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
