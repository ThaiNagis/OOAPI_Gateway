package vn.edu.ctu.unified_ooapi_gateway.service.person;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.person.liferay.*;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

@Slf4j
@Service("personAssociationLiferayService")
public class AssociationLiferayService {

    private final WebClient webClient;
    private final String authHeader;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final LiferayService liferayService;

    public AssociationLiferayService(WebClient.Builder builder,
                                    @Value("${liferay.base-url}") String baseUrl,
                                    @Value("${liferay.auth.username}") String username,
                                    @Value("${liferay.auth.password}") String password,
                                    @Lazy @Qualifier("personLiferayService") LiferayService liferayService) {
        this.webClient = builder.baseUrl(baseUrl).build();
        String auth = username + ":" + password;
        this.authHeader = "Basic " + Base64.getEncoder()
                .encodeToString(auth.getBytes(StandardCharsets.UTF_8));
        this.liferayService = liferayService;
    }

    /**
     * Lấy associations của person
     * Endpoint: /o/c/personses/{id}/associations
     * Note: Liferay relationship endpoints chỉ hỗ trợ numeric ID, không hỗ trợ ERC
     */
    public Mono<LiferayAssociationResponse> getAssociationsForPerson(String personId) {
        // Nếu là numeric ID, fetch trực tiếp
        if (personId.matches("\\d+")) {
            return fetchAssociationsByNumericId(Long.parseLong(personId));
        }
        
        // Nếu là ERC, cần convert sang numeric ID trước
        log.debug("Person ID is ERC: {}. Fetching person to get numeric ID", personId);
        return liferayService.getPersonById(personId)
                .flatMap(person -> {
                    if (person.getId() == null) {
                        log.warn("Person {} found but has no numeric ID", personId);
                        return Mono.just(new LiferayAssociationResponse());
                    }
                    log.debug("Converted ERC {} to numeric ID: {}", personId, person.getId());
                    return fetchAssociationsByNumericId(person.getId());
                })
                .onErrorResume(e -> {
                    log.error("Error getting person {} to fetch associations: {}", personId, e.getMessage());
                    return Mono.just(new LiferayAssociationResponse());
                });
    }
    
    private Mono<LiferayAssociationResponse> fetchAssociationsByNumericId(Long personNumericId) {
        String path = "/o/c/personses/" + personNumericId + "/associations";
        log.debug("Fetching associations from: {}", path);
        
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path(path).queryParam("pageSize", 100).build())
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("Raw Associations: {}", json))
                .flatMap(json -> parseResponse(json, LiferayAssociationResponse.class))
                .onErrorResume(e -> {
                    log.error("Error fetching associations from {}: {}", path, e.getMessage());
                    return Mono.just(new LiferayAssociationResponse());
                });
    }
    
    /**
     * Lấy Program Result theo association ID
     */
    public Mono<LiferayResultResponse> getProgramResult(Long associationId) {
        String url = "/o/c/associations/" + associationId + "/programResult";
        log.debug("Fetching program result from: {}", url);
        
        return webClient.get()
                .uri(url)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("Raw Program Result: {}", json))
                .flatMap(json -> parseResponse(json, LiferayResultResponse.class))
                .onErrorResume(e -> {
                    log.warn("No program result for association {}: {}", associationId, e.getMessage());
                    return Mono.just(new LiferayResultResponse());
                });
    }
    
    /**
     * Lấy Course Result theo association ID
     */
    public Mono<LiferayResultResponse> getCourseResult(Long associationId) {
        String url = "/o/c/associations/" + associationId + "/courseResult";
        log.debug("Fetching course result from: {}", url);
        
        return webClient.get()
                .uri(url)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("Raw Course Result: {}", json))
                .flatMap(json -> parseResponse(json, LiferayResultResponse.class))
                .onErrorResume(e -> {
                    log.warn("No course result for association {}: {}", associationId, e.getMessage());
                    return Mono.just(new LiferayResultResponse());
                });
    }
    
    /**
     * Lấy Component Result theo association ID
     */
    public Mono<LiferayResultResponse> getComponentResult(Long associationId) {
        String url = "/o/c/associations/" + associationId + "/componentResult";
        log.debug("Fetching component result from: {}", url);
        
        return webClient.get()
                .uri(url)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("Raw Component Result: {}", json))
                .flatMap(json -> parseResponse(json, LiferayResultResponse.class))
                .onErrorResume(e -> {
                    log.warn("No component result for association {}: {}", associationId, e.getMessage());
                    return Mono.just(new LiferayResultResponse());
                });
    }
    
    /**
     * Lấy geolocations theo address ID
     */
    public Mono<LiferayGeolocationResponse> getGeoLocationsByAddress(Long addressId) {
        return webClient.get()
                .uri("/o/c/addresses/{id}/geolocations", addressId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("Raw GeoLocations: {}", json))
                .flatMap(json -> parseResponse(json, LiferayGeolocationResponse.class))
                .onErrorResume(e -> {
                    log.error("Error fetching geolocations: {}", e.getMessage());
                    return Mono.just(new LiferayGeolocationResponse());
                });
    }

    // LÃ¡ÂºÂ¥y offering by ID
    public Mono<LiferayOffering> getOffering(Long offeringId) {
        return webClient.get()
                .uri("/o/c/offerings/{id}", offeringId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("Raw Offering: {}", json))
                .flatMap(json -> parseResponse(json, LiferayOffering.class))
                .onErrorResume(e -> {
                    log.error("Error fetching offering {}: {}", offeringId, e.getMessage());
                    return Mono.empty();
                });
    }

    // LÃ¡ÂºÂ¥y organization by ID
    public Mono<LiferayOrganization> getOrganization(Long organizationId) {
        return webClient.get()
                .uri("/o/c/organizations/{id}", organizationId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("Raw Organization: {}", json))
                .flatMap(json -> parseResponse(json, LiferayOrganization.class))
                .onErrorResume(e -> {
                    log.error("Error fetching organization {}: {}", organizationId, e.getMessage());
                    return Mono.empty();
                });
    }

    // LÃ¡ÂºÂ¥y addresses cÃ¡Â»Â§a organization
    public Mono<LiferayAddressResponse> getOrganizationAddresses(Long organizationId) {
        return webClient.get()
                .uri("/o/c/organizations/{id}/address", organizationId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("Raw Organization Addresses: {}", json))
                .flatMap(json -> parseResponse(json, LiferayAddressResponse.class))
                .onErrorResume(e -> {
                    log.error("Error fetching organization addresses: {}", e.getMessage());
                    return Mono.just(new LiferayAddressResponse());
                });
    }

    // LÃ¡ÂºÂ¥y price information cÃ¡Â»Â§a offering
    public Mono<List<LiferayCost>> getPriceInformation(Long offeringId) {
        return webClient.get()
                .uri("/o/c/offerings/{id}/priceInformation", offeringId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("Raw Price Information: {}", json))
                .flatMap(json -> parseResponse(json, LiferayCostResponse.class))
                .map(response -> response.getItems() != null ? response.getItems() : List.<LiferayCost>of())
                .onErrorResume(e -> {
                    log.error("Error fetching price information: {}", e.getMessage());
                    return Mono.just(List.of());
                });
    }

    // LÃ¡ÂºÂ¥y academic session by ID
    public Mono<LiferayAcademicSession> getAcademicSession(Long sessionId) {
        return webClient.get()
                .uri("/o/c/academicsessions/{id}", sessionId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("Raw Academic Session: {}", json))
                .flatMap(json -> parseResponse(json, LiferayAcademicSession.class))
                .onErrorResume(e -> {
                    log.error("Error fetching academic session {}: {}", sessionId, e.getMessage());
                    return Mono.empty();
                });
    }
    
    // LÃ¡ÂºÂ¥y result by ID
    public Mono<LiferayResult> getResult(Long resultId) {
        return webClient.get()
                .uri("/o/c/results/{id}", resultId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("Raw Result: {}", json))
                .flatMap(json -> parseResponse(json, LiferayResult.class))
                .onErrorResume(e -> {
                    log.error("Error fetching result {}: {}", resultId, e.getMessage());
                    return Mono.empty();
                });
    }

    private <T> Mono<T> parseResponse(String json, Class<T> clazz) {
        try {
            return Mono.just(objectMapper.readValue(json, clazz));
        } catch (Exception e) {
            log.error("Parse error for {}: {}", clazz.getSimpleName(), e.getMessage());
            return Mono.error(e);
        }
    }
}
