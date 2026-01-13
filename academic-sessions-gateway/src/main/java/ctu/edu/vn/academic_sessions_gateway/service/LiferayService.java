package ctu.edu.vn.academic_sessions_gateway.service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.ObjectMapper;

import ctu.edu.vn.academic_sessions_gateway.dto.liferay.LiferayAcademicSession;
import ctu.edu.vn.academic_sessions_gateway.dto.liferay.LiferayAcademicSessionResponse;
import ctu.edu.vn.academic_sessions_gateway.dto.liferay.LiferayOfferingResponse;
import ctu.edu.vn.academic_sessions_gateway.dto.liferay.LiferayAddressResponse;
import ctu.edu.vn.academic_sessions_gateway.dto.liferay.LiferayGeoLocationResponse;
import ctu.edu.vn.academic_sessions_gateway.dto.liferay.LiferayGeoLocation;
import ctu.edu.vn.academic_sessions_gateway.dto.liferay.LiferayPriceInformationResponse;
import ctu.edu.vn.academic_sessions_gateway.dto.liferay.LiferayComponentOffering;
import ctu.edu.vn.academic_sessions_gateway.dto.liferay.LiferayCourseOffering;
import ctu.edu.vn.academic_sessions_gateway.dto.liferay.LiferayRoomResponse;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Service
@Slf4j
public class LiferayService {
    private final WebClient webClient;
    private final String authHeader;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public LiferayService(WebClient.Builder builder,
                          @Value("${liferay.base-url}") String baseUrl,
                          @Value("${liferay.auth.username}") String username,
                          @Value("${liferay.auth.password}") String password) {
        this.webClient = builder.baseUrl(baseUrl).build();
        String auth = username + ":" + password;
        this.authHeader = "Basic " + Base64.getEncoder()
                .encodeToString(auth.getBytes(StandardCharsets.UTF_8));
        log.info("✅ LiferayService initialized with base URL: {}", baseUrl);
    }

    /**
     * Lấy danh sách academic sessions với query parameters.
     */
    public Mono<LiferayAcademicSessionResponse> getAccademicSessions(
            String primaryCode, Integer pageSize, Integer pageNumber,
            String academicSessionType, String parent, String year, String sort) {
        
        log.debug("Fetching academic sessions from Liferay with filters...");
        
        // Xây dựng URI với query parameters
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromPath("/o/c/academicsessions");
        
        if (pageSize != null) {
            uriBuilder.queryParam("pageSize", pageSize);
        } else {
            uriBuilder.queryParam("pageSize", 200); // default
        }
        
        if (pageNumber != null) {
            uriBuilder.queryParam("page", pageNumber);
        }
        
        // Filter theo primaryCode
        if (primaryCode != null && !primaryCode.isEmpty()) {
            uriBuilder.queryParam("filter", "primaryCode eq '" + primaryCode + "'");
        }
        
        // Filter theo academicSessionType
        if (academicSessionType != null && !academicSessionType.isEmpty()) {
            String currentFilter = uriBuilder.build().getQueryParams().getFirst("filter");
            String typeFilter = "academicSessionType/key eq '" + academicSessionType + "'";
            if (currentFilter != null) {
                uriBuilder.replaceQueryParam("filter", currentFilter + " and " + typeFilter);
            } else {
                uriBuilder.queryParam("filter", typeFilter);
            }
        }
        
        // Filter theo year
        if (year != null && !year.isEmpty()) {
            String currentFilter = uriBuilder.build().getQueryParams().getFirst("filter");
            String yearFilter = "year eq '" + year + "'";
            if (currentFilter != null) {
                uriBuilder.replaceQueryParam("filter", currentFilter + " and " + yearFilter);
            } else {
                uriBuilder.queryParam("filter", yearFilter);
            }
        }
        
        // Sort
        if (sort != null && !sort.isEmpty()) {
            uriBuilder.queryParam("sort", sort);
        }
        
        String uri = uriBuilder.build().toUriString();
        log.debug("Request URI: {}", uri);
        
        return webClient.get()
                .uri(uri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW AcademicSessions Response ===\n{}", json))
                .flatMap(json -> parseResponse(json, LiferayAcademicSessionResponse.class))
                .doOnError(e -> log.error("❌ Error fetching academic sessions", e))
                .onErrorResume(e -> Mono.just(new LiferayAcademicSessionResponse()));
    }

    public Mono<LiferayAcademicSession> getAccademicSessionById(String getAccademicSessionById) {
        log.debug("Fetching academic session with ID: {}", getAccademicSessionById);
        String uri = getAccademicSessionById.matches("\\d+")
                ? "/o/c/academicsessions/" + getAccademicSessionById
                : "/o/c/academicsessions/by-external-reference-code/" + getAccademicSessionById;

        return webClient.get()
                .uri(uri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW AcademicSession Response ===\n{}", json))
                .flatMap(json -> parseResponse(json, LiferayAcademicSession.class))
                .doOnError(e -> log.error("❌ Error fetching academic session {}", getAccademicSessionById, e));
    }

    /**
     * Lấy offerings theo academic session ID hoặc ERC với relationship key.
     * Hỗ trợ query parameters: pageSize, pageNumber, sort cho phía Liferay.
     */
    public Mono<LiferayOfferingResponse> getOfferingsByAcademicSession(
            String academicSessionId, 
            String relationshipKey,
            Integer pageSize,
            Integer pageNumber,
            String sort) {
        
        log.debug("Fetching offerings for academic session: {} with pageSize={}, pageNumber={}, sort={}", 
                  academicSessionId, pageSize, pageNumber, sort);
        
        // Nếu là ID số thì dùng trực tiếp, nếu là ERC thì dùng by-external-reference-code
        String basePath = academicSessionId.matches("\\d+")
                ? "/o/c/academicsessions/" + academicSessionId + "/" + relationshipKey
                : "/o/c/academicsessions/by-external-reference-code/" + academicSessionId + "/" + relationshipKey;
        
        // Build URI với query parameters
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromPath(basePath);
        
        if (pageSize != null && pageSize > 0) {
            uriBuilder.queryParam("pageSize", pageSize);
        }
        if (pageNumber != null && pageNumber > 0) {
            uriBuilder.queryParam("page", pageNumber);
        }
        if (sort != null && !sort.isEmpty()) {
            uriBuilder.queryParam("sort", sort);
        }
        
        String uri = uriBuilder.build().toUriString();
        log.debug("Offerings URI: {}", uri);
        
        return webClient.get()
                .uri(uri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Offerings Response ==="))
                .flatMap(json -> parseResponse(json, LiferayOfferingResponse.class))
                .doOnError(e -> log.error("❌ Error fetching offerings from: {}", uri, e))
                .onErrorResume(e -> Mono.just(new LiferayOfferingResponse()));
    }

    /**
     * Lấy addresses theo organization ID.
     */
    public Mono<LiferayAddressResponse> getAddressesByOrganization(Long organizationId) {
        log.debug("Fetching addresses for organization: {}", organizationId);
        String uri = "/o/c/organizations/" + organizationId + "/address";
        
        return webClient.get()
                .uri(uri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Addresses Response ==="))
                .flatMap(json -> parseResponse(json, LiferayAddressResponse.class))
                .doOnError(e -> log.error("❌ Error fetching addresses", e))
                .onErrorResume(e -> Mono.just(new LiferayAddressResponse()));
    }

    /**
     * Lấy geolocations theo address ID.
     */
    public Mono<LiferayGeoLocationResponse> getGeoLocationsByAddress(Long addressId) {
        log.debug("Fetching geolocations for address: {}", addressId);
        String uri = "/o/c/addresses/" + addressId + "/geolocations";
        
        return webClient.get()
                .uri(uri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW GeoLocations Response ==="))
                .flatMap(json -> parseResponse(json, LiferayGeoLocationResponse.class))
                .doOnError(e -> log.error("❌ Error fetching geolocations", e))
                .onErrorResume(e -> Mono.just(new LiferayGeoLocationResponse()));
    }

    /**
     * Lấy price information theo offering ID.
     */
    public Mono<LiferayPriceInformationResponse> getPriceInformationByOffering(Long offeringId) {
        log.debug("Fetching price information for offering: {}", offeringId);
        String uri = "/o/c/offerings/" + offeringId + "/priceInformation";
        
        return webClient.get()
                .uri(uri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW PriceInformation Response ==="))
                .flatMap(json -> parseResponse(json, LiferayPriceInformationResponse.class))
                .doOnError(e -> log.error("❌ Error fetching price information", e))
                .onErrorResume(e -> Mono.just(new LiferayPriceInformationResponse()));
    }

    /**
     * Lấy ComponentOffering theo ID.
     */
    public Mono<LiferayComponentOffering> getComponentOfferingById(Long componentOfferingId) {
        if (componentOfferingId == null || componentOfferingId <= 0) {
            log.warn("⚠️ Invalid componentOfferingId: {}", componentOfferingId);
            return Mono.empty();
        }
        log.debug("Fetching component offering: {}", componentOfferingId);
        String uri = "/o/c/componentofferings/" + componentOfferingId;
        
        return webClient.get()
                .uri(uri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW ComponentOffering Response ==="))
                .flatMap(json -> parseResponse(json, LiferayComponentOffering.class))
                .doOnError(e -> log.error("❌ Error fetching component offering", e))
                .onErrorResume(e -> Mono.empty());
    }

    /**
     * Lấy CourseOffering theo ID.
     */
    public Mono<LiferayCourseOffering> getCourseOfferingById(Long courseOfferingId) {
        if (courseOfferingId == null || courseOfferingId <= 0) {
            log.warn("⚠️ Invalid courseOfferingId: {}", courseOfferingId);
            return Mono.empty();
        }
        log.debug("Fetching course offering: {}", courseOfferingId);
        String uri = "/o/c/courseofferings/" + courseOfferingId;
        
        return webClient.get()
                .uri(uri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW CourseOffering Response ==="))
                .flatMap(json -> parseResponse(json, LiferayCourseOffering.class))
                .doOnError(e -> log.error("❌ Error fetching course offering", e))
                .onErrorResume(e -> Mono.empty());
    }

    /**
     * Lấy rooms theo component offering ID.
     */
    public Mono<LiferayRoomResponse> getRoomsByComponentOffering(Long componentOfferingId) {
        if (componentOfferingId == null || componentOfferingId <= 0) {
            log.warn("⚠️ Invalid componentOfferingId: {}", componentOfferingId);
            return Mono.just(new LiferayRoomResponse());
        }
        log.debug("Fetching rooms for component offering: {}", componentOfferingId);
        String uri = "/o/c/componentofferings/" + componentOfferingId + "/room";
        
        return webClient.get()
                .uri(uri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Rooms Response ==="))
                .flatMap(json -> parseResponse(json, LiferayRoomResponse.class))
                .doOnError(e -> log.error("❌ Error fetching rooms", e))
                .onErrorResume(e -> Mono.just(new LiferayRoomResponse()));
    }

    /**
     * Lấy geolocation theo ID.
     */
    public Mono<LiferayGeoLocation> getGeoLocationById(Long geoLocationId) {
        if (geoLocationId == null || geoLocationId <= 0) {
            log.warn("⚠️ Invalid geoLocationId: {}", geoLocationId);
            return Mono.empty();
        }
        log.debug("Fetching geolocation: {}", geoLocationId);
        String uri = "/o/c/geolocations/" + geoLocationId;
        
        return webClient.get()
                .uri(uri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW GeoLocation Response ==="))
                .flatMap(json -> parseResponse(json, LiferayGeoLocation.class))
                .doOnError(e -> log.error("❌ Error fetching geolocation", e))
                .onErrorResume(e -> Mono.empty());
    }

    private <T> Mono<T> parseResponse(String json, Class<T> clazz) {
        try {
            return Mono.just(objectMapper.readValue(json, clazz));
        } catch (Exception e) {
            log.error("❌ Failed to parse JSON for {}", clazz.getSimpleName(), e);
            return Mono.error(new RuntimeException("Parse error for " + clazz.getSimpleName(), e));
        }
    }
}