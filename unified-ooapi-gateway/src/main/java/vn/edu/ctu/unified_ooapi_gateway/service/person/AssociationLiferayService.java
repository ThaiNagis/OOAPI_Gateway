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
import java.util.List;

@Slf4j
@Service("personAssociationLiferayService")
public class AssociationLiferayService {

    private final WebClient webClient;
    private final String authHeader;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AssociationLiferayService(WebClient.Builder builder,
                                    @Value("${liferay.base-url}") String baseUrl,
                                    @Value("${liferay.auth.username}") String username,
                                    @Value("${liferay.auth.password}") String password) {
        this.webClient = builder.baseUrl(baseUrl).build();
        String auth = username + ":" + password;
        this.authHeader = "Basic " + Base64.getEncoder()
                .encodeToString(auth.getBytes(StandardCharsets.UTF_8));
    }

    // LÃ¡ÂºÂ¥y associations cÃ¡Â»Â§a person
    public Mono<LiferayAssociationResponse> getAssociationsForPerson(String personERC) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/o/c/associations")
                        .queryParam("filter", "r_associations_c_personsERC eq '" + personERC + "'")
                        .queryParam("pageSize", 100)
                        .build())
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("Raw Associations: {}", json))
                .flatMap(json -> parseResponse(json, LiferayAssociationResponse.class))
                .onErrorResume(e -> {
                    log.error("Error fetching associations: {}", e.getMessage());
                    return Mono.just(new LiferayAssociationResponse());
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
