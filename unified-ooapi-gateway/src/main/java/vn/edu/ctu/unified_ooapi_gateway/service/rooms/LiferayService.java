package vn.edu.ctu.unified_ooapi_gateway.service.rooms;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriUtils;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.rooms.liferay.LiferayGeolocation;
import vn.edu.ctu.unified_ooapi_gateway.dto.rooms.liferay.LiferayRoomResponse;

import java.nio.charset.StandardCharsets;

@Slf4j
@Service("roomsLiferayService")
@RequiredArgsConstructor
public class LiferayService {

    private final WebClient webClient;

    @Value("${liferay.base-url}")
    private String liferayBaseUrl;

    /**
     * GÃƒÂ¡Ã‚Â»Ã‚Âi Liferay Headless API Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã†â€™ lÃƒÂ¡Ã‚ÂºÃ‚Â¥y danh sÃƒÆ’Ã‚Â¡ch rooms
     * GET http://localhost:8080/o/c/rooms/
     * 
     * @param primaryCode Filter by primaryCode (roomID)
     * @param pageSize Number of items per page
     * @param pageNumber Page number to retrieve
     * @param q Search term for filtering
     * @param sort Sort order
     */
    public Mono<LiferayRoomResponse> getRooms(String primaryCode, Integer pageSize, Integer pageNumber, 
                                               String q, String sort) {
        
        log.info("ÃƒÂ°Ã…Â¸Ã¢â‚¬Å“Ã‚Â¡ Calling Liferay API with params: primaryCode={}, pageSize={}, pageNumber={}, q={}, sort={}",
                primaryCode, pageSize, pageNumber, q, sort);
        
        // Build URL vÃƒÂ¡Ã‚Â»Ã¢â‚¬Âºi query parameters
        StringBuilder urlBuilder = new StringBuilder(liferayBaseUrl + "/o/c/rooms/");
        boolean hasParams = false;
        
        StringBuilder filterBuilder = new StringBuilder();
        
        // ThÃƒÆ’Ã‚Âªm filter cho primaryCode
        if (StringUtils.hasText(primaryCode)) {
            filterBuilder.append("roomID eq '").append(primaryCode).append("'");
        }
        
        // ThÃƒÆ’Ã‚Âªm filter cho search
        if (StringUtils.hasText(q)) {
            if (filterBuilder.length() > 0) {
                filterBuilder.append(" and ");
            }
            filterBuilder.append("(contains(name,'").append(q)
                        .append("') or contains(abbreviation,'").append(q).append("'))");
        }
        
        // Apply filter nÃƒÂ¡Ã‚ÂºÃ‚Â¿u cÃƒÆ’Ã‚Â³
        if (filterBuilder.length() > 0) {
            urlBuilder.append("?filter=").append(UriUtils.encodeQueryParam(filterBuilder.toString(), StandardCharsets.UTF_8));
            hasParams = true;
        }
        
        // ThÃƒÆ’Ã‚Âªm cÃƒÆ’Ã‚Â¡c query parameters khÃƒÆ’Ã‚Â¡c
        if (pageSize != null && pageSize > 0) {
            urlBuilder.append(hasParams ? "&" : "?").append("pageSize=").append(pageSize);
            hasParams = true;
        }
        if (pageNumber != null && pageNumber > 0) {
            urlBuilder.append(hasParams ? "&" : "?").append("page=").append(pageNumber);
            hasParams = true;
        }
        if (StringUtils.hasText(sort)) {
            urlBuilder.append(hasParams ? "&" : "?").append("sort=").append(UriUtils.encodeQueryParam(sort, StandardCharsets.UTF_8));
        }
        
        String finalUrl = urlBuilder.toString();
        log.info("ÃƒÂ°Ã…Â¸Ã¢â‚¬Å“Ã‚Â¡ Final URL: {}", finalUrl);
        
        return webClient.get()
                .uri(finalUrl)
                .retrieve()
                .bodyToMono(LiferayRoomResponse.class)
                .doOnSuccess(response -> 
                    log.info("ÃƒÂ¢Ã…â€œÃ¢â‚¬Â¦ Successfully fetched {} rooms from Liferay", 
                             response != null && response.getItems() != null ? response.getItems().size() : 0))
                .doOnError(error -> 
                    log.error("ÃƒÂ¢Ã‚ÂÃ…â€™ Error calling Liferay API: {}", error.getMessage()));
    }

    /**
     * GÃƒÂ¡Ã‚Â»Ã‚Âi Liferay Headless API Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã†â€™ lÃƒÂ¡Ã‚ÂºÃ‚Â¥y thÃƒÆ’Ã‚Â´ng tin 1 room theo ID
     * GET http://localhost:8080/o/c/rooms/{roomId}
     * 
     * @param roomId - cÃƒÆ’Ã‚Â³ thÃƒÂ¡Ã‚Â»Ã†â€™ lÃƒÆ’Ã‚Â :
     *               - externalReferenceCode (UUID) - vÃƒÆ’Ã‚Â­ dÃƒÂ¡Ã‚Â»Ã‚Â¥: "622a44a4-94b5-ab2c-32b2-a39fdc789e4d"
     *               - hoÃƒÂ¡Ã‚ÂºÃ‚Â·c ID nÃƒÂ¡Ã‚Â»Ã¢â€žÂ¢i bÃƒÂ¡Ã‚Â»Ã¢â€žÂ¢ Liferay - vÃƒÆ’Ã‚Â­ dÃƒÂ¡Ã‚Â»Ã‚Â¥: "41779"
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.rooms.liferay.LiferayRoom> getRoomById(String roomId) {
        if (!StringUtils.hasText(roomId)) {
            log.debug("Room identifier is null or empty, returning empty");
            return Mono.empty();
        }

        final boolean isNumericId = roomId.chars().allMatch(Character::isDigit);
        final String path;
        if (isNumericId) {
            path = "/o/c/rooms/" + roomId;
            log.info("Fetching room by numeric ID: {}", roomId);
        } else {
            String encoded = UriUtils.encodePathSegment(roomId, StandardCharsets.UTF_8);
            path = "/o/c/rooms/by-external-reference-code/" + encoded;
            log.info("Fetching room by externalReferenceCode: {}", roomId);
        }

        String url = liferayBaseUrl + path;
        
        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(vn.edu.ctu.unified_ooapi_gateway.dto.rooms.liferay.LiferayRoom.class)
                .doOnSuccess(room -> 
                    log.info("ÃƒÂ¢Ã…â€œÃ¢â‚¬Â¦ Successfully fetched room: {} ({})", 
                             room != null ? room.getName() : "null", roomId))
                .doOnError(error -> 
                    log.error("ÃƒÂ¢Ã‚ÂÃ…â€™ Error fetching room {}: {}", roomId, error.getMessage()));
    }

    /**
     * GÃƒÂ¡Ã‚Â»Ã‚Âi Liferay Headless API Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã†â€™ lÃƒÂ¡Ã‚ÂºÃ‚Â¥y thÃƒÆ’Ã‚Â´ng tin geolocation theo ID
     * GET http://localhost:8080/o/c/geolocations/{geolocationId}
     * 
     * @param geolocationId - cÃƒÆ’Ã‚Â³ thÃƒÂ¡Ã‚Â»Ã†â€™ lÃƒÆ’Ã‚Â  UUID hoÃƒÂ¡Ã‚ÂºÃ‚Â·c ID nÃƒÂ¡Ã‚Â»Ã¢â€žÂ¢i bÃƒÂ¡Ã‚Â»Ã¢â€žÂ¢ Liferay
     */
    public Mono<LiferayGeolocation> getGeolocationById(String geolocationId) {
        if (!StringUtils.hasText(geolocationId)) {
            log.debug("ÃƒÂ¢Ã…Â¡Ã‚Â ÃƒÂ¯Ã‚Â¸Ã‚Â Geolocation identifier is null or empty, returning empty");
            return Mono.empty();
        }

        final boolean isNumericId = geolocationId.chars().allMatch(Character::isDigit);
        final String path;
        if (isNumericId) {
            path = "/o/c/geolocations/" + geolocationId;
            log.info("ÃƒÂ°Ã…Â¸Ã¢â‚¬Å“Ã‚Â¡ Fetching geolocation by numeric ID: {}", geolocationId);
        } else {
            String encoded = UriUtils.encodePathSegment(geolocationId, StandardCharsets.UTF_8);
            path = "/o/c/geolocations/by-external-reference-code/" + encoded;
            log.info("ÃƒÂ°Ã…Â¸Ã¢â‚¬Å“Ã‚Â¡ Fetching geolocation by externalReferenceCode: {}", geolocationId);
        }

        String url = liferayBaseUrl + path;

        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(LiferayGeolocation.class)
                .doOnNext(geo -> log.info("ÃƒÂ¢Ã…â€œÃ¢â‚¬Â¦ Geolocation loaded: lat={}, lng={}",
                        geo != null ? geo.getLatitude() : "null",
                        geo != null ? geo.getLongitude() : "null"))
                .doOnError(error ->
                        log.warn("ÃƒÂ¢Ã…Â¡Ã‚Â ÃƒÂ¯Ã‚Â¸Ã‚Â Error fetching geolocation {}: {}", geolocationId, error.getMessage()))
                .onErrorResume(e -> {
                    log.debug("Geolocation {} not found at URL {}, returning empty", geolocationId, url);
                    return Mono.empty();
                });
    }
}
