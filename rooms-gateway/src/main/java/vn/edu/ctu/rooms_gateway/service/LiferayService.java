package vn.edu.ctu.rooms_gateway.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriUtils;
import reactor.core.publisher.Mono;
import vn.edu.ctu.rooms_gateway.dto.liferay.LiferayGeolocation;
import vn.edu.ctu.rooms_gateway.dto.liferay.LiferayRoomResponse;

import java.nio.charset.StandardCharsets;

import java.nio.charset.StandardCharsets;

@Slf4j
@Service
@RequiredArgsConstructor
public class LiferayService {

    private final WebClient webClient;

    @Value("${liferay.base-url}")
    private String liferayBaseUrl;

    /**
     * Gọi Liferay Headless API để lấy danh sách rooms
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
        
        log.info("📡 Calling Liferay API with params: primaryCode={}, pageSize={}, pageNumber={}, q={}, sort={}",
                primaryCode, pageSize, pageNumber, q, sort);
        
        // Build URL với query parameters
        StringBuilder urlBuilder = new StringBuilder(liferayBaseUrl + "/o/c/rooms/");
        boolean hasParams = false;
        
        StringBuilder filterBuilder = new StringBuilder();
        
        // Thêm filter cho primaryCode
        if (StringUtils.hasText(primaryCode)) {
            filterBuilder.append("roomID eq '").append(primaryCode).append("'");
        }
        
        // Thêm filter cho search
        if (StringUtils.hasText(q)) {
            if (filterBuilder.length() > 0) {
                filterBuilder.append(" and ");
            }
            filterBuilder.append("(contains(name,'").append(q)
                        .append("') or contains(abbreviation,'").append(q).append("'))");
        }
        
        // Apply filter nếu có
        if (filterBuilder.length() > 0) {
            urlBuilder.append("?filter=").append(UriUtils.encodeQueryParam(filterBuilder.toString(), StandardCharsets.UTF_8));
            hasParams = true;
        }
        
        // Thêm các query parameters khác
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
        log.info("📡 Final URL: {}", finalUrl);
        
        return webClient.get()
                .uri(finalUrl)
                .retrieve()
                .bodyToMono(LiferayRoomResponse.class)
                .doOnSuccess(response -> 
                    log.info("✅ Successfully fetched {} rooms from Liferay", 
                             response != null && response.getItems() != null ? response.getItems().size() : 0))
                .doOnError(error -> 
                    log.error("❌ Error calling Liferay API: {}", error.getMessage()));
    }

    /**
     * Gọi Liferay Headless API để lấy thông tin 1 room theo ID
     * GET http://localhost:8080/o/c/rooms/{roomId}
     * 
     * @param roomId - có thể là:
     *               - externalReferenceCode (UUID) - ví dụ: "622a44a4-94b5-ab2c-32b2-a39fdc789e4d"
     *               - hoặc ID nội bộ Liferay - ví dụ: "41779"
     */
    public Mono<vn.edu.ctu.rooms_gateway.dto.liferay.LiferayRoom> getRoomById(String roomId) {
        String url = liferayBaseUrl + "/o/c/rooms/" + roomId;
        
        log.info("📡 Calling Liferay API for single room: {}", url);
        
        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(vn.edu.ctu.rooms_gateway.dto.liferay.LiferayRoom.class)
                .doOnSuccess(room -> 
                    log.info("✅ Successfully fetched room: {} ({})", 
                             room != null ? room.getName() : "null", roomId))
                .doOnError(error -> 
                    log.error("❌ Error fetching room {}: {}", roomId, error.getMessage()));
    }

    /**
     * Gọi Liferay Headless API để lấy thông tin geolocation theo ID
     * GET http://localhost:8080/o/c/geolocations/{geolocationId}
     * 
     * @param geolocationId - có thể là UUID hoặc ID nội bộ Liferay
     */
    public Mono<LiferayGeolocation> getGeolocationById(String geolocationId) {
        if (!StringUtils.hasText(geolocationId)) {
            log.debug("⚠️ Geolocation identifier is null or empty, returning empty");
            return Mono.empty();
        }

        final boolean isNumericId = geolocationId.chars().allMatch(Character::isDigit);
        final String path;
        if (isNumericId) {
            path = "/o/c/geolocations/" + geolocationId;
            log.info("📡 Fetching geolocation by numeric ID: {}", geolocationId);
        } else {
            String encoded = UriUtils.encodePathSegment(geolocationId, StandardCharsets.UTF_8);
            path = "/o/c/geolocations/by-external-reference-code/" + encoded;
            log.info("📡 Fetching geolocation by externalReferenceCode: {}", geolocationId);
        }

        String url = liferayBaseUrl + path;

        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(LiferayGeolocation.class)
                .doOnNext(geo -> log.info("✅ Geolocation loaded: lat={}, lng={}",
                        geo != null ? geo.getLatitude() : "null",
                        geo != null ? geo.getLongitude() : "null"))
                .doOnError(error ->
                        log.warn("⚠️ Error fetching geolocation {}: {}", geolocationId, error.getMessage()))
                .onErrorResume(e -> {
                    log.debug("Geolocation {} not found at URL {}, returning empty", geolocationId, url);
                    return Mono.empty();
                });
    }
}
