package vn.edu.ctu.unified_ooapi_gateway.service.association;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.association.liferay.*;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Service for communicating with Liferay Headless API
 */
@Slf4j
@Service("associationLiferayService")
public class LiferayService {

    private final WebClient webClient;
    
    @Value("${liferay.base-url}")
    private String liferayBaseUrl;
    
    @Value("${liferay.auth.username}")
    private String username;
    
    @Value("${liferay.auth.password}")
    private String password;

    public LiferayService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    /**
     * Get Association from Liferay by ID
     */
    public Mono<LiferayAssociationDTO> getAssociation(Long associationId) {
        String url = liferayBaseUrl + "/o/c/associations/" + associationId;
        
        log.debug("Fetching association from Liferay: {}", url);
        
        return webClient.get()
                .uri(url)
                .header("Authorization", getBasicAuthHeader())
                .retrieve()
                .bodyToMono(LiferayAssociationDTO.class)
                .doOnSuccess(result -> log.debug("Successfully fetched association: {}", associationId))
                .doOnError(error -> log.error("Error fetching association {}: {}", associationId, error.getMessage()));
    }

    /**
     * Get Association from Liferay by External Reference Code (ERC/UUID)
     */
    public Mono<LiferayAssociationDTO> getAssociationByERC(String erc) {
        String url = liferayBaseUrl + "/o/c/associations/by-external-reference-code/" + erc;
        
        log.debug("Fetching association by ERC from Liferay: {}", url);
        
        return webClient.get()
                .uri(url)
                .header("Authorization", getBasicAuthHeader())
                .retrieve()
                .bodyToMono(LiferayAssociationDTO.class)
                .doOnSuccess(result -> log.debug("Successfully fetched association by ERC: {}", erc))
                .doOnError(error -> log.error("Error fetching association by ERC {}: {}", erc, error.getMessage()));
    }

    /**
     * Get Association from Liferay by associationID field using filter
     */
    public Mono<LiferayAssociationDTO> getAssociationByAssociationID(String associationID) {
        String url = liferayBaseUrl + "/o/c/associations?filter=associationID eq '" + associationID + "'";
        
        log.debug("Fetching association by associationID from Liferay: {}", url);
        
        return webClient.get()
                .uri(url)
                .header("Authorization", getBasicAuthHeader())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<LiferayResultResponse<LiferayAssociationDTO>>() {})
                .map(response -> {
                    if (response.getItems() != null && !response.getItems().isEmpty()) {
                        log.debug("Found association with associationID: {}", associationID);
                        return response.getItems().get(0);
                    }
                    log.debug("No association found with associationID: {}", associationID);
                    return null;
                })
                .doOnError(error -> log.error("Error fetching association by associationID {}: {}", associationID, error.getMessage()));
    }

    /**
     * Get Program Result from Liferay
     */
    public Mono<LiferayProgramResultDTO> getProgramResult(Long associationId) {
        String url = liferayBaseUrl + "/o/c/associations/" + associationId + "/programResult";
        
        log.debug("Fetching program result from Liferay: {}", url);
        
        return webClient.get()
                .uri(url)
                .header("Authorization", getBasicAuthHeader())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<LiferayResultResponse<LiferayProgramResultDTO>>() {})
                .flatMap(response -> {
                    if (response.getItems() != null && !response.getItems().isEmpty()) {
                        log.debug("Found {} program result(s)", response.getItems().size());
                        return Mono.just(response.getItems().get(0));
                    }
                    log.debug("No program result found for association {}", associationId);
                    return Mono.empty();
                })
                .doOnError(error -> log.error("Error fetching program result for {}: {}", associationId, error.getMessage()));
    }

    /**
     * Get Course Result from Liferay
     */
    public Mono<LiferayCourseResultDTO> getCourseResult(Long associationId) {
        String url = liferayBaseUrl + "/o/c/associations/" + associationId + "/courseResult";
        
        log.debug("Fetching course result from Liferay: {}", url);
        
        return webClient.get()
                .uri(url)
                .header("Authorization", getBasicAuthHeader())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<LiferayResultResponse<LiferayCourseResultDTO>>() {})
                .flatMap(response -> {
                    if (response.getItems() != null && !response.getItems().isEmpty()) {
                        log.debug("Found {} course result(s)", response.getItems().size());
                        return Mono.just(response.getItems().get(0));
                    }
                    log.debug("No course result found for association {}", associationId);
                    return Mono.empty();
                })
                .doOnError(error -> log.error("Error fetching course result for {}: {}", associationId, error.getMessage()));
    }

    /**
     * Get Component Result from Liferay
     */
    public Mono<LiferayComponentResultDTO> getComponentResult(Long associationId) {
        String url = liferayBaseUrl + "/o/c/associations/" + associationId + "/componentResult";
        
        log.debug("Fetching component result from Liferay: {}", url);
        
        return webClient.get()
                .uri(url)
                .header("Authorization", getBasicAuthHeader())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<LiferayResultResponse<LiferayComponentResultDTO>>() {})
                .flatMap(response -> {
                    if (response.getItems() != null && !response.getItems().isEmpty()) {
                        log.debug("Found {} component result(s)", response.getItems().size());
                        return Mono.just(response.getItems().get(0));
                    }
                    log.debug("No component result found for association {}", associationId);
                    return Mono.empty();
                })
                .doOnError(error -> log.error("Error fetching component result for {}: {}", associationId, error.getMessage()));
    }

    /**
     * Create Association in Liferay
     */
    public Mono<LiferayAssociationDTO> createAssociation(LiferayAssociationCreateRequest request) {
        String url = liferayBaseUrl + "/o/c/associations";
        
        log.debug("Creating association in Liferay: {}", url);
        log.debug("Association request body: {}", request);
        
        return webClient.post()
                .uri(url)
                .header("Authorization", getBasicAuthHeader())
                .bodyValue(request)
                .retrieve()
                .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                          response -> response.bodyToMono(String.class)
                                  .flatMap(body -> {
                                      log.error("Liferay API error creating association - Status: {}, Body: {}", response.statusCode(), body);
                                      return Mono.error(new RuntimeException("Liferay API error: " + body));
                                  }))
                .bodyToMono(LiferayAssociationDTO.class)
                .doOnSuccess(result -> log.debug("Successfully created association: {}", result.getId()))
                .doOnError(error -> log.error("Error creating association: {}", error.getMessage(), error));
    }

    /**
     * Create Component Result in Liferay
     */
    public Mono<LiferayComponentResultDTO> createComponentResult(LiferayComponentResultCreateRequest request) {
        String url = liferayBaseUrl + "/o/c/componentresults";
        
        log.debug("Creating component result in Liferay: {}", url);
        
        return webClient.post()
                .uri(url)
                .header("Authorization", getBasicAuthHeader())
                .bodyValue(request)
                .retrieve()
                .bodyToMono(LiferayComponentResultDTO.class)
                .doOnSuccess(result -> log.debug("Successfully created component result: {}", result.getId()))
                .doOnError(error -> log.error("Error creating component result: {}", error.getMessage()));
    }

    /**
     * Create Course Result in Liferay
     */
    public Mono<LiferayCourseResultDTO> createCourseResult(LiferayCourseResultCreateRequest request) {
        String url = liferayBaseUrl + "/o/c/courseresults";
        
        log.debug("Creating course result in Liferay: {}", url);
        
        return webClient.post()
                .uri(url)
                .header("Authorization", getBasicAuthHeader())
                .bodyValue(request)
                .retrieve()
                .bodyToMono(LiferayCourseResultDTO.class)
                .doOnSuccess(result -> log.debug("Successfully created course result: {}", result.getId()))
                .doOnError(error -> log.error("Error creating course result: {}", error.getMessage()));
    }

    /**
     * Create Program Result in Liferay
     */
    public Mono<LiferayProgramResultDTO> createProgramResult(LiferayProgramResultCreateRequest request) {
        String url = liferayBaseUrl + "/o/c/programresults";
        
        log.debug("Creating program result in Liferay: {}", url);
        log.debug("Request body: {}", request);
        
        return webClient.post()
                .uri(url)
                .header("Authorization", getBasicAuthHeader())
                .bodyValue(request)
                .retrieve()
                .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                          response -> response.bodyToMono(String.class)
                                  .flatMap(body -> {
                                      log.error("Liferay API error - Status: {}, Body: {}", response.statusCode(), body);
                                      return Mono.error(new RuntimeException("Liferay API error: " + body));
                                  }))
                .bodyToMono(LiferayProgramResultDTO.class)
                .doOnSuccess(result -> log.debug("Successfully created program result: {}", result.getId()))
                .doOnError(error -> log.error("Error creating program result: {}", error.getMessage(), error));
    }

    /**
     * Generate Basic Authentication header
     */
    private String getBasicAuthHeader() {
        String auth = username + ":" + password;
        byte[] encodedAuth = Base64.getEncoder().encode(auth.getBytes(StandardCharsets.UTF_8));
        return "Basic " + new String(encodedAuth, StandardCharsets.UTF_8);
    }
}
