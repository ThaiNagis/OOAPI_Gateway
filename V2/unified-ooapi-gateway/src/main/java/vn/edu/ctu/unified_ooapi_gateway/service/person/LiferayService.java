package vn.edu.ctu.unified_ooapi_gateway.service.person;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.person.liferay.*;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service("personLiferayService")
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
    }

    // LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch Persons tÃ¡Â»Â« /o/c/personses
    public Mono<LiferayPersonResponse> getPersons() {
        return webClient.get()
                .uri("/o/c/personses?pageSize=200")
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("Raw Persons: {}", json))
                .flatMap(json -> parseResponse(json, LiferayPersonResponse.class))
                .onErrorResume(e -> Mono.just(new LiferayPersonResponse()));
    }

    // LÃ¡ÂºÂ¥y Person theo ID (numeric ID, personId, hoÃ¡ÂºÂ·c externalReferenceCode)
    public Mono<LiferayPerson> getPersonById(String personId) {
        // 1. KiÃ¡Â»Æ’m tra xem personId cÃƒÂ³ phÃ¡ÂºÂ£i lÃƒÂ  sÃ¡Â»â€˜ khÃƒÂ´ng
        try {
            Long numericId = Long.parseLong(personId);
            // NÃ¡ÂºÂ¿u lÃƒÂ  sÃ¡Â»â€˜ -> gÃ¡Â»Âi endpoint /o/c/personses/{id}
            return webClient.get()
                    .uri("/o/c/personses/{id}", numericId)
                    .header("Authorization", authHeader)
                    .retrieve()
                    .bodyToMono(String.class)
                    .doOnNext(json -> log.debug("Raw Person by numeric ID: {}", json))
                    .flatMap(json -> parseResponse(json, LiferayPerson.class))
                    .onErrorResume(e -> {
                        log.error("Person not found with numeric ID: {}", numericId);
                        return Mono.error(new RuntimeException("Person not found"));
                    });
        } catch (NumberFormatException e) {
            // 2. KhÃƒÂ´ng phÃ¡ÂºÂ£i sÃ¡Â»â€˜ -> KiÃ¡Â»Æ’m tra xem cÃƒÂ³ phÃ¡ÂºÂ£i UUID (externalReferenceCode) khÃƒÂ´ng
            if (personId.contains("-") && personId.length() > 30) {
                // CÃƒÂ³ dÃ¡ÂºÂ¥u gÃ¡ÂºÂ¡ch ngang vÃƒÂ  dÃƒÂ i -> CÃƒÂ³ thÃ¡Â»Æ’ lÃƒÂ  UUID/externalReferenceCode
                log.debug("Attempting to find by externalReferenceCode: {}", personId);
                return findByExternalReferenceCode(personId)
                    .switchIfEmpty(findByPersonIdField(personId)); // Fallback to personId field
            } else {
                // 3. KhÃƒÂ´ng phÃ¡ÂºÂ£i sÃ¡Â»â€˜, khÃƒÂ´ng phÃ¡ÂºÂ£i UUID -> filter theo personId field
                return findByPersonIdField(personId);
            }
        }
    }
    
    // TÃƒÂ¬m theo externalReferenceCode (UUID)
    private Mono<LiferayPerson> findByExternalReferenceCode(String erc) {
        return webClient.get()
                .uri("/o/c/personses/by-external-reference-code/{erc}", erc)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("Raw Person by externalReferenceCode: {}", json))
                .flatMap(json -> parseResponse(json, LiferayPerson.class))
                .onErrorResume(e -> {
                    log.warn("Person not found with externalReferenceCode: {}", erc);
                    return Mono.empty(); // Return empty Ã„â€˜Ã¡Â»Æ’ cÃƒÂ³ thÃ¡Â»Æ’ fallback
                });
    }
    
    // TÃƒÂ¬m theo personId field
    private Mono<LiferayPerson> findByPersonIdField(String personId) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/o/c/personses")
                        .queryParam("filter", "personId eq '" + personId + "'")
                        .queryParam("pageSize", 1)
                        .build())
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("Raw Person by personId filter: {}", json))
                .flatMap(json -> parseResponse(json, LiferayPersonResponse.class))
                .flatMap(response -> {
                    if (response.getItems() != null && !response.getItems().isEmpty()) {
                        return Mono.just(response.getItems().get(0));
                    }
                    return Mono.error(new RuntimeException("Person not found"));
                })
                .onErrorResume(err -> {
                    log.error("Person not found with personId: {}", personId);
                    return Mono.error(new RuntimeException("Person not found"));
                });
    }
    
    // LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch Persons vÃ¡Â»â€ºi query parameters
    public Mono<LiferayPersonResponse> getPersons(String primaryCode, Integer pageSize, 
                                                   Integer pageNumber, String consumer, 
                                                   String q, String affiliations, String sort) {
        return webClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/o/c/personses");
                    
                    // primaryCode -> filter theo personId
                    if (primaryCode != null && !primaryCode.isEmpty()) {
                        uriBuilder.queryParam("filter", "personId eq '" + primaryCode + "'");
                    }
                    
                    // pageSize (default 10 theo OOAPI spec)
                    uriBuilder.queryParam("pageSize", pageSize != null ? pageSize : 10);
                    
                    // pageNumber -> Liferay sÃ¡Â»Â­ dÃ¡Â»Â¥ng 'page'
                    if (pageNumber != null && pageNumber > 0) {
                        uriBuilder.queryParam("page", pageNumber);
                    }
                    
                    // q -> search query
                    if (q != null && !q.isEmpty()) {
                        uriBuilder.queryParam("search", q);
                    }
                    
                    // affiliations -> filter theo affiliations/key
                    if (affiliations != null && !affiliations.isEmpty()) {
                        String filterExpr = "affiliations/key eq '" + affiliations + "'";
                        uriBuilder.queryParam("filter", filterExpr);
                    }
                    
                    // sort -> Liferay format
                    if (sort != null && !sort.isEmpty()) {
                        uriBuilder.queryParam("sort", sort);
                    }
                    
                    return uriBuilder.build();
                })
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("Raw Persons with params: {}", json))
                .flatMap(json -> parseResponse(json, LiferayPersonResponse.class))
                .onErrorResume(e -> {
                    log.error("Error fetching persons: {}", e.getMessage());
                    return Mono.just(new LiferayPersonResponse());
                });
    }

    // LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch Addresses cÃ¡Â»Â§a mÃ¡Â»â„¢t Person
    public Mono<LiferayAddressResponse> getAddressesForPerson(Long personId) {
        return webClient.get()
                .uri("/o/c/personses/{id}/addresses", personId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .flatMap(json -> parseResponse(json, LiferayAddressResponse.class))
                .onErrorResume(e -> Mono.just(new LiferayAddressResponse()));
    }

    // LÃ¡ÂºÂ¥y Geolocation cho mÃ¡Â»â„¢t Address
    public Mono<LiferayGeolocationResponse> getGeolocationsForAddress(Long addressId) {
        return webClient.get()
                .uri("/o/c/addresses/{id}/geolocations", addressId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .flatMap(json -> parseResponse(json, LiferayGeolocationResponse.class))
                .onErrorResume(e -> Mono.just(new LiferayGeolocationResponse()));
    }

    private <T> Mono<T> parseResponse(String json, Class<T> clazz) {
        try {
            return Mono.just(objectMapper.readValue(json, clazz));
        } catch (Exception e) {
            log.error("Parse error for {}: {}", clazz.getSimpleName(), e.getMessage());
            return Mono.error(e);
        }
    }

    // ========== POST METHODS ==========

    /**
     * TÃ¡ÂºÂ¡o mÃ¡Â»â€ºi Person trong Liferay
     * POST /o/c/personses
     */
    public Mono<LiferayPerson> createPerson(LiferayPerson personData) {
        try {
            String jsonBody = objectMapper.writeValueAsString(personData);
            log.debug("Creating person with body: {}", jsonBody);
            
            return webClient.post()
                    .uri("/o/c/personses")
                    .header("Authorization", authHeader)
                    .header("Content-Type", "application/json")
                    .bodyValue(jsonBody)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                            response -> response.bodyToMono(String.class)
                                    .doOnNext(errorBody -> log.error("Ã¢ÂÅ’ Liferay error response: {}", errorBody))
                                    .then(Mono.error(new RuntimeException("Liferay returned error"))))
                    .bodyToMono(String.class)
                    .doOnNext(json -> log.debug("Created person response: {}", json))
                    .flatMap(json -> parseResponse(json, LiferayPerson.class))
                    .doOnError(e -> log.error("Error creating person: {}", e.getMessage()));
        } catch (Exception e) {
            log.error("Error serializing person data: {}", e.getMessage());
            return Mono.error(e);
        }
    }

    /**
     * TÃ¡ÂºÂ¡o Address riÃƒÂªng biÃ¡Â»â€¡t
     * POST /o/c/addresses/
     */
    public Mono<LiferayAddress> createAddress(LiferayAddress addressData) {
        try {
            String jsonBody = objectMapper.writeValueAsString(addressData);
            log.debug("Creating address with body: {}", jsonBody);
            
            return webClient.post()
                    .uri("/o/c/addresses/")
                    .header("Authorization", authHeader)
                    .header("Content-Type", "application/json")
                    .bodyValue(jsonBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .doOnNext(json -> log.debug("Created address response: {}", json))
                    .flatMap(json -> parseResponse(json, LiferayAddress.class))
                    .doOnError(e -> log.error("Error creating address: {}", e.getMessage()));
        } catch (Exception e) {
            log.error("Error serializing address data: {}", e.getMessage());
            return Mono.error(e);
        }
    }

    /**
     * TÃ¡ÂºÂ¡o Geolocation riÃƒÂªng biÃ¡Â»â€¡t
     * POST /o/c/geolocations/
     */
    public Mono<LiferayGeolocation> createGeolocation(LiferayGeolocation geoData) {
        try {
            String jsonBody = objectMapper.writeValueAsString(geoData);
            log.debug("Creating geolocation with body: {}", jsonBody);
            
            return webClient.post()
                    .uri("/o/c/geolocations/")
                    .header("Authorization", authHeader)
                    .header("Content-Type", "application/json")
                    .bodyValue(jsonBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .doOnNext(json -> log.debug("Created geolocation response: {}", json))
                    .flatMap(json -> parseResponse(json, LiferayGeolocation.class))
                    .doOnError(e -> log.error("Error creating geolocation: {}", e.getMessage()));
        } catch (Exception e) {
            log.error("Error serializing geolocation data: {}", e.getMessage());
            return Mono.error(e);
        }
    }
    
    /**
     * Link Address vÃ¡Â»â€ºi Person thÃƒÂ´ng qua relationship
     * PATCH /o/c/personses/{personId}
     */
    public Mono<Void> linkAddressToPerson(Long personId, Long addressId) {
        try {
            // TÃ¡ÂºÂ¡o body Ã„â€˜Ã¡Â»Æ’ update relationship
            Map<String, Object> updateBody = new HashMap<>();
            // Schema cho thÃ¡ÂºÂ¥y addresses lÃƒÂ  nested array
            // CÃ¡ÂºÂ§n thÃƒÂªm addressId vÃƒÂ o array
            
            String jsonBody = objectMapper.writeValueAsString(updateBody);
            log.debug("Linking address {} to person {}", addressId, personId);
            
            return webClient.patch()
                    .uri("/o/c/personses/{id}", personId)
                    .header("Authorization", authHeader)
                    .header("Content-Type", "application/json")
                    .bodyValue(jsonBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .then()
                    .doOnError(e -> log.error("Error linking address: {}", e.getMessage()));
        } catch (Exception e) {
            log.error("Error creating link body: {}", e.getMessage());
            return Mono.error(e);
        }
    }
    
    /**
     * LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch groups cÃ¡Â»Â§a mÃ¡Â»â„¢t person
     * GET /o/c/personses/{personId}/groups
     */
    public Mono<LiferayGroupResponse> getGroupsForPerson(Long personId) {
        log.debug("Fetching groups for person ID: {}", personId);
        
        return webClient.get()
                .uri("/o/c/personses/{personId}/groups", personId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("Raw Groups Response: {}", json))
                .flatMap(json -> parseResponse(json, LiferayGroupResponse.class))
                .doOnSuccess(resp -> log.debug("Found {} groups for person {}", 
                    resp.getItems() != null ? resp.getItems().size() : 0, personId))
                .onErrorResume(e -> {
                    log.error("Error fetching groups for person {}: {}", personId, e.getMessage());
                    return Mono.just(new LiferayGroupResponse());
                });
    }
}