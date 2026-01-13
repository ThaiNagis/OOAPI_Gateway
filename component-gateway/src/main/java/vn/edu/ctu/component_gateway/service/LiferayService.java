package vn.edu.ctu.component_gateway.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import vn.edu.ctu.component_gateway.dto.liferay.LiferayAddressResponse;
import vn.edu.ctu.component_gateway.dto.liferay.LiferayComponent;
import vn.edu.ctu.component_gateway.dto.liferay.LiferayGeolocation;
import vn.edu.ctu.component_gateway.dto.liferay.LiferayGeolocationResponse;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Slf4j
@Service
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
        log.info("LiferayService initialized for Components with base URL: {}", baseUrl);
    }

    /**
     * Lấy một Component từ Liferay bằng ExternalReferenceCode (ERC)
     */
    public Mono<LiferayComponent> getComponentByErc(String erc) {
        log.debug("Fetching component by ERC: {}", erc);
        return webClient.get()
                // API endpoint này là giả định, Liferay thường có /by-external-reference-code/{erc}
                // Nếu không, bạn cần gọi /o/c/components?filter=externalReferenceCode eq '{erc}'
                .uri("/o/c/components/by-external-reference-code/{erc}", erc) 
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Component Response for ERC {} ===\n{}", erc, json))
                .flatMap(json -> parseResponse(json, LiferayComponent.class))
                .doOnError(e -> log.error("❌ Error fetching component for ERC {}", erc, e))
                // Nếu không tìm thấy (404) hoặc lỗi, ném ra lỗi để báo cho client
                .onErrorResume(e -> Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Component not found", e)));
    }

    /**
     * Lấy một Component từ Liferay bằng ID
     */
    public Mono<LiferayComponent> getComponentById(String componentId) {
        log.debug("Fetching component by ID: {}", componentId);
        return webClient.get()
                .uri("/o/c/components/{id}", componentId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Component Response for ID {} ===\n{}", componentId, json))
                .flatMap(json -> parseResponse(json, LiferayComponent.class))
                .doOnError(e -> log.error("❌ Error fetching component for ID {}", componentId, e))
                .onErrorResume(e -> Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Component not found with ID: " + componentId, e)));
    }

    /**
     * Lấy danh sách Addresses cho một Organization (dựa trên ID số của Org)
     */
    public Mono<LiferayAddressResponse> getAddressesForOrganization(Long organizationId) {
        if (organizationId == null || organizationId <= 0) {
            log.warn("⚠️ Invalid organizationId provided: {}. Skipping address fetch.", organizationId);
            return Mono.just(new LiferayAddressResponse());
        }
        log.debug("Fetching addresses for organization ID: {}", organizationId);
        return webClient.get()
                .uri("/o/c/organizations/{id}/address", organizationId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Address Response for Org {} ===\n{}", organizationId, json))
                .flatMap(json -> parseResponse(json, LiferayAddressResponse.class))
                .doOnError(e -> log.error("❌ Error fetching addresses for org ID {}", organizationId, e))
                .onErrorResume(e -> Mono.just(new LiferayAddressResponse()));
    }

    /**
     * Lấy danh sách Geolocation cho một Address (dựa trên ID số của Address)
     */
    public Mono<LiferayGeolocationResponse> getGeolocationsForAddress(Long addressId) {
        if (addressId == null || addressId <= 0) {
            log.warn("⚠️ Invalid addressId provided: {}. Skipping geolocation fetch.", addressId);
            return Mono.just(new LiferayGeolocationResponse());
        }
        log.debug("Fetching geolocations for address ID: {}", addressId);
        return webClient.get()
                .uri("/o/c/addresses/{id}/geolocations", addressId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Geolocation Response for Address {} ===\n{}", addressId, json))
                .flatMap(json -> parseResponse(json, LiferayGeolocationResponse.class))
                .doOnError(e -> log.error("❌ Error fetching geolocations for address ID {}", addressId, e))
                .onErrorResume(e -> Mono.just(new LiferayGeolocationResponse()));
    }

    /**
     * Lấy Geolocation theo ID
     */
    public Mono<LiferayGeolocation> getGeolocationById(Long geolocationId) {
        if (geolocationId == null || geolocationId <= 0) {
            log.warn("⚠️ Invalid geolocationId provided: {}. Skipping geolocation fetch.", geolocationId);
            return Mono.empty();
        }
        log.debug("Fetching geolocation by ID: {}", geolocationId);
        return webClient.get()
                .uri("/o/c/geolocations/{id}", geolocationId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Geolocation Response for ID {} ===\n{}", geolocationId, json))
                .flatMap(json -> parseResponse(json, LiferayGeolocation.class))
                .doOnError(e -> log.error("❌ Error fetching geolocation for ID {}", geolocationId, e))
                .onErrorResume(e -> Mono.empty());
    }

    /**
     * Lấy danh sách ComponentOfferings cho một Component (dựa trên ID của Component)
     * với các query parameters để filter và sort
     */
    public Mono<vn.edu.ctu.component_gateway.dto.liferay.LiferayComponentOfferingResponse> getComponentOfferings(
            String componentId, 
            Integer pageSize, 
            Integer pageNumber, 
            String consumer, 
            String q, 
            String teachingLanguage, 
            Boolean resultExpected, 
            String since, 
            String until, 
            String sort) {
        log.debug("Fetching component offerings for component ID: {} with filters", componentId);
        
        return webClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/o/c/components/{id}/offerings")
                            .queryParam("page", pageNumber != null ? pageNumber : 1)
                            .queryParam("pageSize", pageSize != null ? pageSize : 10);
                    
                    if (consumer != null && !consumer.isEmpty()) {
                        uriBuilder.queryParam("filter", "consumer eq '" + consumer + "'");
                    }
                    if (q != null && !q.isEmpty()) {
                        uriBuilder.queryParam("search", q);
                    }
                    if (teachingLanguage != null && !teachingLanguage.isEmpty()) {
                        uriBuilder.queryParam("filter", "teachingLanguage eq '" + teachingLanguage + "'");
                    }
                    if (resultExpected != null) {
                        uriBuilder.queryParam("filter", "resultExpected eq " + resultExpected);
                    }
                    if (since != null && !since.isEmpty()) {
                        uriBuilder.queryParam("filter", "startDate ge '" + since + "'");
                    }
                    if (until != null && !until.isEmpty()) {
                        uriBuilder.queryParam("filter", "endDate le '" + until + "'");
                    }
                    if (sort != null && !sort.isEmpty()) {
                        uriBuilder.queryParam("sort", sort);
                    }
                    
                    return uriBuilder.build(componentId);
                })
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay ComponentOffering Response ===\n{}", json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.component_gateway.dto.liferay.LiferayComponentOfferingResponse.class))
                .doOnError(e -> log.error("❌ Error fetching component offerings for component ID {}", componentId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.component_gateway.dto.liferay.LiferayComponentOfferingResponse()));
    }

    /**
     * Lấy danh sách Offerings liên kết với ComponentOffering
     */
    public Mono<vn.edu.ctu.component_gateway.dto.liferay.LiferayOfferingResponse> getOfferingsForComponentOffering(Long componentOfferingId) {
        if (componentOfferingId == null || componentOfferingId <= 0) {
            log.warn("⚠️ Invalid componentOfferingId: {}. Skipping offering fetch.", componentOfferingId);
            return Mono.just(new vn.edu.ctu.component_gateway.dto.liferay.LiferayOfferingResponse());
        }
        log.debug("Fetching offerings for component offering ID: {}", componentOfferingId);
        return webClient.get()
                .uri("/o/c/componentofferings/{id}/0bd4eaed-0f1a-8fcc-c1ae-2544f818416c", componentOfferingId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Offering Response ===\n{}", json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.component_gateway.dto.liferay.LiferayOfferingResponse.class))
                .doOnError(e -> log.error("❌ Error fetching offerings for component offering ID {}", componentOfferingId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.component_gateway.dto.liferay.LiferayOfferingResponse()));
    }

    /**
     * Lấy danh sách PriceInformation cho một Offering
     */
    public Mono<vn.edu.ctu.component_gateway.dto.liferay.LiferayCostResponse> getPriceInformationForOffering(Long offeringId) {
        if (offeringId == null || offeringId <= 0) {
            log.warn("⚠️ Invalid offeringId: {}. Skipping price info fetch.", offeringId);
            return Mono.just(new vn.edu.ctu.component_gateway.dto.liferay.LiferayCostResponse());
        }
        log.debug("Fetching price information for offering ID: {}", offeringId);
        return webClient.get()
                .uri("/o/c/offerings/{id}/priceInformation", offeringId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Cost Response ===\n{}", json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.component_gateway.dto.liferay.LiferayCostResponse.class))
                .doOnError(e -> log.error("❌ Error fetching price info for offering ID {}", offeringId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.component_gateway.dto.liferay.LiferayCostResponse()));
    }

    /**
     * Lấy danh sách Rooms cho một ComponentOffering
     */
    public Mono<vn.edu.ctu.component_gateway.dto.liferay.LiferayRoomResponse> getRoomsForComponentOffering(Long componentOfferingId) {
        if (componentOfferingId == null || componentOfferingId <= 0) {
            log.warn("⚠️ Invalid componentOfferingId: {}. Skipping room fetch.", componentOfferingId);
            return Mono.just(new vn.edu.ctu.component_gateway.dto.liferay.LiferayRoomResponse());
        }
        log.debug("Fetching rooms for component offering ID: {}", componentOfferingId);
        return webClient.get()
                .uri("/o/c/componentofferings/{id}/room", componentOfferingId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Room Response ===\n{}", json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.component_gateway.dto.liferay.LiferayRoomResponse.class))
                .doOnError(e -> log.error("❌ Error fetching rooms for component offering ID {}", componentOfferingId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.component_gateway.dto.liferay.LiferayRoomResponse()));
    }

    /**
     * Hàm tiện ích để parse JSON và xử lý lỗi
     */
    private <T> Mono<T> parseResponse(String json, Class<T> clazz) {
        try {
            return Mono.just(objectMapper.readValue(json, clazz));
        } catch (Exception e) {
            log.error("❌ Error parsing Liferay JSON for {}", clazz.getSimpleName(), e);
            return Mono.error(new RuntimeException("Failed to parse Liferay response for " + clazz.getSimpleName(), e));
        }
    }
}