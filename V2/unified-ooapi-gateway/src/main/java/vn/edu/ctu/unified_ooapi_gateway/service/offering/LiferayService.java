package vn.edu.ctu.unified_ooapi_gateway.service.offering;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.offering.liferay.*;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Slf4j
@Service("offeringLiferayService")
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
        log.info("LiferayService initialized for Offerings with base URL: {}", baseUrl);
    }

    /**
     * LÃ¡ÂºÂ¥y mÃ¡Â»â„¢t Offering tÃ¡Â»Â« Liferay bÃ¡ÂºÂ±ng ExternalReferenceCode (ERC)
     */
    public Mono<LiferayOffering> getOfferingByErc(String erc) {
        log.debug("Fetching offering by ERC: {}", erc);
        // SÃ¡Â»Â­ dÃ¡Â»Â¥ng filter query vÃ¡Â»â€ºi externalReferenceCode
        String filterQuery = String.format("externalReferenceCode eq '%s'", erc);
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/o/c/offerings")
                        .queryParam("filter", filterQuery)
                        .queryParam("pageSize", 1)
                        .build())
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Offerings Response for ERC {} ===\n{}", erc, json))
                .flatMap(json -> {
                    try {
                        // Parse JSON Ã„â€˜Ã¡Â»Æ’ lÃ¡ÂºÂ¥y item Ã„â€˜Ã¡ÂºÂ§u tiÃƒÂªn tÃ¡Â»Â« items array
                        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                        com.fasterxml.jackson.databind.JsonNode rootNode = mapper.readTree(json);
                        com.fasterxml.jackson.databind.JsonNode itemsNode = rootNode.get("items");
                        
                        if (itemsNode != null && itemsNode.isArray() && itemsNode.size() > 0) {
                            String offeringJson = itemsNode.get(0).toString();
                            LiferayOffering offering = mapper.readValue(offeringJson, LiferayOffering.class);
                            return Mono.just(offering);
                        } else {
                            return Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Offering not found for ERC: " + erc));
                        }
                    } catch (Exception e) {
                        log.error("Error parsing offering response for ERC {}", erc, e);
                        return Mono.error(new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error parsing response", e));
                    }
                })
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error fetching offering for ERC {}", erc, e));
    }

    /**
     * LÃ¡ÂºÂ¥y mÃ¡Â»â„¢t Offering tÃ¡Â»Â« Liferay bÃ¡ÂºÂ±ng ID sÃ¡Â»â€˜
     */
    public Mono<LiferayOffering> getOfferingById(Long id) {
        log.debug("Fetching offering by ID: {}", id);
        return webClient.get()
                .uri("/o/c/offerings/{id}", id) 
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Offering Response for ID {} ===\n{}", id, json))
                .flatMap(json -> parseResponse(json, LiferayOffering.class))
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error fetching offering for ID {}", id, e))
                .onErrorResume(e -> Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Offering not found", e)));
    }

    /**
     * LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch Addresses cho mÃ¡Â»â„¢t Organization (dÃ¡Â»Â±a trÃƒÂªn ID sÃ¡Â»â€˜ cÃ¡Â»Â§a Org)
     */
    public Mono<LiferayAddressResponse> getAddressesForOrganization(Long organizationId) {
        if (organizationId == null || organizationId <= 0) {
            log.warn("Ã¢Å¡Â Ã¯Â¸Â Invalid organizationId provided: {}. Skipping address fetch.", organizationId);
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
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error fetching addresses for org ID {}", organizationId, e))
                .onErrorResume(e -> Mono.just(new LiferayAddressResponse()));
    }

    /**
     * LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch Geolocation cho mÃ¡Â»â„¢t Address (dÃ¡Â»Â±a trÃƒÂªn ID sÃ¡Â»â€˜ cÃ¡Â»Â§a Address)
     */
    public Mono<LiferayGeolocationResponse> getGeolocationsForAddress(Long addressId) {
        if (addressId == null || addressId <= 0) {
            log.warn("Ã¢Å¡Â Ã¯Â¸Â Invalid addressId provided: {}. Skipping geolocation fetch.", addressId);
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
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error fetching geolocations for address ID {}", addressId, e))
                .onErrorResume(e -> Mono.just(new LiferayGeolocationResponse()));
    }

    /**
     * LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch Price Information cho mÃ¡Â»â„¢t Offering (dÃ¡Â»Â±a trÃƒÂªn ID sÃ¡Â»â€˜ cÃ¡Â»Â§a Offering)
     */
    public Mono<LiferayCostResponse> getPriceInformationForOffering(Long offeringId) {
        if (offeringId == null || offeringId <= 0) {
            log.warn("Ã¢Å¡Â Ã¯Â¸Â Invalid offeringId provided: {}. Skipping price information fetch.", offeringId);
            return Mono.just(new LiferayCostResponse());
        }
        log.debug("Fetching price information for offering ID: {}", offeringId);
        return webClient.get()
                .uri("/o/c/offerings/{id}/priceInformation", offeringId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Price Information Response for Offering {} ===\n{}", offeringId, json))
                .flatMap(json -> parseResponse(json, LiferayCostResponse.class))
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error fetching price information for offering ID {}", offeringId, e))
                .onErrorResume(e -> Mono.just(new LiferayCostResponse()));
    }

    /**
     * LÃ¡ÂºÂ¥y thÃƒÂ´ng tin CourseOffering tÃ¡Â»Â« Liferay bÃ¡ÂºÂ±ng ID sÃ¡Â»â€˜
     */
    public Mono<LiferayCourseOffering> getCourseOfferingById(Long courseOfferingId) {
        if (courseOfferingId == null || courseOfferingId <= 0) {
            log.warn("Ã¢Å¡Â Ã¯Â¸Â Invalid courseOfferingId provided: {}. Skipping course offering fetch.", courseOfferingId);
            return Mono.empty();
        }
        log.debug("Fetching course offering for ID: {}", courseOfferingId);
        return webClient.get()
                .uri("/o/c/courseofferings/{id}", courseOfferingId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay CourseOffering Response for ID {} ===\n{}", courseOfferingId, json))
                .flatMap(json -> parseResponse(json, LiferayCourseOffering.class))
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error fetching course offering for ID {}", courseOfferingId, e))
                .onErrorResume(e -> Mono.empty());
    }

    /**
     * LÃ¡ÂºÂ¥y thÃƒÂ´ng tin ComponentOffering tÃ¡Â»Â« Liferay bÃ¡ÂºÂ±ng ID sÃ¡Â»â€˜
     */
    public Mono<LiferayComponentOffering> getComponentOfferingById(Long componentOfferingId) {
        if (componentOfferingId == null || componentOfferingId <= 0) {
            log.warn("Ã¢Å¡Â Ã¯Â¸Â Invalid componentOfferingId provided: {}. Skipping component offering fetch.", componentOfferingId);
            return Mono.empty();
        }
        log.debug("Fetching component offering for ID: {}", componentOfferingId);
        return webClient.get()
                .uri("/o/c/componentofferings/{id}", componentOfferingId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay ComponentOffering Response for ID {} ===\n{}", componentOfferingId, json))
                .flatMap(json -> parseResponse(json, LiferayComponentOffering.class))
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error fetching component offering for ID {}", componentOfferingId, e))
                .onErrorResume(e -> Mono.empty());
    }

    /**
     * LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch Rooms cho mÃ¡Â»â„¢t ComponentOffering
     */
    public Mono<LiferayRoomResponse> getRoomsForComponentOffering(Long componentOfferingId) {
        if (componentOfferingId == null || componentOfferingId <= 0) {
            log.warn("Ã¢Å¡Â Ã¯Â¸Â Invalid componentOfferingId provided: {}. Skipping rooms fetch.", componentOfferingId);
            return Mono.just(new LiferayRoomResponse());
        }
        log.debug("Fetching rooms for component offering ID: {}", componentOfferingId);
        return webClient.get()
                .uri("/o/c/componentofferings/{id}/room", componentOfferingId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Rooms Response for ComponentOffering {} ===\n{}", componentOfferingId, json))
                .flatMap(json -> parseResponse(json, LiferayRoomResponse.class))
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error fetching rooms for component offering ID {}", componentOfferingId, e))
                .onErrorResume(e -> Mono.just(new LiferayRoomResponse()));
    }

    /**
     * LÃ¡ÂºÂ¥y thÃƒÂ´ng tin Geolocation tÃ¡Â»Â« Liferay bÃ¡ÂºÂ±ng ID sÃ¡Â»â€˜
     */
    public Mono<LiferayGeolocation> getGeolocationById(Long geolocationId) {
        if (geolocationId == null || geolocationId <= 0) {
            log.warn("Ã¢Å¡Â Ã¯Â¸Â Invalid geolocationId provided: {}. Skipping geolocation fetch.", geolocationId);
            return Mono.empty();
        }
        log.debug("Fetching geolocation for ID: {}", geolocationId);
        return webClient.get()
                .uri("/o/c/geolocations/{id}", geolocationId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Geolocation Response for ID {} ===\n{}", geolocationId, json))
                .flatMap(json -> parseResponse(json, LiferayGeolocation.class))
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error fetching geolocation for ID {}", geolocationId, e))
                .onErrorResume(e -> Mono.empty());
    }

    /**
     * LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch Groups cho mÃ¡Â»â„¢t Offering (dÃ¡Â»Â±a trÃƒÂªn ID sÃ¡Â»â€˜ cÃ¡Â»Â§a Offering)
     * HÃ¡Â»â€” trÃ¡Â»Â£ query parameters: pageSize, page, q, groupType, sort
     */
    public Mono<LiferayGroupResponse> getGroupsForOffering(Long offeringId, Integer pageSize, Integer pageNumber, 
                                                            String q, String groupType, String sort) {
        if (offeringId == null || offeringId <= 0) {
            log.warn("Ã¢Å¡Â Ã¯Â¸Â Invalid offeringId provided: {}. Skipping groups fetch.", offeringId);
            return Mono.just(new LiferayGroupResponse());
        }
        log.debug("Fetching groups for offering ID: {} with params: pageSize={}, page={}, q={}, groupType={}, sort={}", 
                  offeringId, pageSize, pageNumber, q, groupType, sort);
        
        return webClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/o/c/offerings/{id}/offeringGroup");
                    if (pageSize != null && pageSize > 0) {
                        uriBuilder.queryParam("pageSize", pageSize);
                    }
                    if (pageNumber != null && pageNumber > 0) {
                        uriBuilder.queryParam("page", pageNumber);
                    }
                    if (q != null && !q.isEmpty()) {
                        uriBuilder.queryParam("search", q);
                    }
                    if (groupType != null && !groupType.isEmpty()) {
                        uriBuilder.queryParam("filter", "groupType/key eq '" + groupType + "'");
                    }
                    if (sort != null && !sort.isEmpty()) {
                        uriBuilder.queryParam("sort", sort);
                    }
                    return uriBuilder.build(offeringId);
                })
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Groups Response for Offering {} ===\n{}", offeringId, json))
                .flatMap(json -> parseResponse(json, LiferayGroupResponse.class))
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error fetching groups for offering ID {}", offeringId, e))
                .onErrorResume(e -> Mono.just(new LiferayGroupResponse()));
    }



    /**
     * LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch Associations cho mÃ¡Â»â„¢t Offering (dÃ¡Â»Â±a trÃƒÂªn ID sÃ¡Â»â€˜ cÃ¡Â»Â§a Offering)
     * Endpoint: /o/c/offerings/{offeringId}/associationes
     */
    public Mono<LiferayAssociationResponse> getAssociationsForOffering(Long offeringId, Integer pageSize, Integer pageNumber,
                                                                        String associationType, String role, String state, 
                                                                        String resultState, String q, String sort, String consumer) {
        if (offeringId == null || offeringId <= 0) {
            log.warn("Ã¢Å¡Â Ã¯Â¸Â Invalid offeringId provided: {}. Skipping associations fetch.", offeringId);
            return Mono.just(new LiferayAssociationResponse());
        }
        log.debug("Fetching associations for offering ID: {} with params: pageSize={}, pageNumber={}, associationType={}, role={}, state={}, resultState={}, q={}, sort={}, consumer={}",
                offeringId, pageSize, pageNumber, associationType, role, state, resultState, q, sort, consumer);

        return webClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/o/c/offerings/{id}/associationes");
                    if (pageSize != null && pageSize > 0) {
                        uriBuilder.queryParam("pageSize", pageSize);
                    }
                    if (pageNumber != null && pageNumber > 0) {
                        uriBuilder.queryParam("page", pageNumber);
                    }
                    if (q != null && !q.isEmpty()) {
                        uriBuilder.queryParam("search", q);
                    }
                    // Build filter string for multiple conditions
                    StringBuilder filterBuilder = new StringBuilder();
                    if (associationType != null && !associationType.isEmpty()) {
                        filterBuilder.append("associationType/key eq '").append(associationType).append("'");
                    }
                    if (role != null && !role.isEmpty()) {
                        if (filterBuilder.length() > 0) filterBuilder.append(" and ");
                        filterBuilder.append("role/key eq '").append(role).append("'");
                    }
                    if (state != null && !state.isEmpty()) {
                        if (filterBuilder.length() > 0) filterBuilder.append(" and ");
                        filterBuilder.append("state/key eq '").append(state).append("'");
                    }
                    if (resultState != null && !resultState.isEmpty()) {
                        if (filterBuilder.length() > 0) filterBuilder.append(" and ");
                        filterBuilder.append("resultState/key eq '").append(resultState).append("'");
                    }
                    if (consumer != null && !consumer.isEmpty()) {
                        if (filterBuilder.length() > 0) filterBuilder.append(" and ");
                        filterBuilder.append("consumers/consumerKey eq '").append(consumer).append("'");
                    }
                    if (filterBuilder.length() > 0) {
                        uriBuilder.queryParam("filter", filterBuilder.toString());
                    }
                    if (sort != null && !sort.isEmpty()) {
                        uriBuilder.queryParam("sort", sort);
                    }
                    return uriBuilder.build(offeringId);
                })
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Associations Response for Offering {} ===\n{}", offeringId, json))
                .flatMap(json -> parseResponse(json, LiferayAssociationResponse.class))
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error fetching associations for offering ID {}", offeringId, e))
                .onErrorResume(e -> Mono.just(new LiferayAssociationResponse()));
    }

    /**
     * LÃ¡ÂºÂ¥y thÃƒÂ´ng tin Result tÃ¡Â»Â« Liferay bÃ¡ÂºÂ±ng ID sÃ¡Â»â€˜
     * Endpoint: /o/c/results/{resultId}
     */
    public Mono<LiferayResult> getResultById(Long resultId) {
        if (resultId == null || resultId <= 0) {
            log.warn("Ã¢Å¡Â Ã¯Â¸Â Invalid resultId provided: {}. Skipping result fetch.", resultId);
            return Mono.empty();
        }
        log.debug("Fetching result for ID: {}", resultId);
        return webClient.get()
                .uri("/o/c/results/{id}", resultId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Result Response for ID {} ===\n{}", resultId, json))
                .flatMap(json -> parseResponse(json, LiferayResult.class))
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error fetching result for ID {}", resultId, e))
                .onErrorResume(e -> Mono.empty());
    }

    /**
     * HÃƒÂ m tiÃ¡Â»â€¡n ÃƒÂ­ch Ã„â€˜Ã¡Â»Æ’ parse JSON vÃƒÂ  xÃ¡Â»Â­ lÃƒÂ½ lÃ¡Â»â€”i
     */
    private <T> Mono<T> parseResponse(String json, Class<T> clazz) {
        try {
            return Mono.just(objectMapper.readValue(json, clazz));
        } catch (Exception e) {
            log.error("Ã¢ÂÅ’ Error parsing Liferay JSON for {}", clazz.getSimpleName(), e);
            return Mono.error(new RuntimeException("Failed to parse Liferay response for " + clazz.getSimpleName(), e));
        }
    }
}