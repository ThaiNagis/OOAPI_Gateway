package vn.edu.ctu.education_specification_gateway.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import vn.edu.ctu.education_specification_gateway.dto.liferay.LiferayEducationSpecificationResponse;
import vn.edu.ctu.education_specification_gateway.dto.liferay.LiferayEducationSpecification;
import vn.edu.ctu.education_specification_gateway.dto.liferay.LiferayOrganization;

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
    }

    public Mono<LiferayEducationSpecificationResponse> getEducationSpecifications() {
        return webClient.get()
                .uri("/o/c/educationspecifications?pageSize=200")
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .flatMap(json -> parseResponse(json, LiferayEducationSpecificationResponse.class));
    }
    
    public Mono<LiferayOrganization> getOrganization(Long organizationId) {
        if (organizationId == null || organizationId <= 0) {
            return Mono.just(new LiferayOrganization());
        }
        return webClient.get()
                .uri("/o/c/organizations/{id}", organizationId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(LiferayOrganization.class)
                .doOnError(e -> log.error("Failed to fetch organization {}", organizationId, e))
                .onErrorResume(e -> Mono.just(new LiferayOrganization()));
    }

    public Mono<LiferayEducationSpecification> getEducationSpecification(Long id) {
        if (id == null || id <= 0) {
            return Mono.empty();
        }
        return webClient.get()
                .uri("/o/c/educationspecifications/{id}", id)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .flatMap(json -> parseResponse(json, LiferayEducationSpecification.class))
                .doOnError(e -> log.error("Failed fetching education specification {}", id, e))
                .onErrorResume(e -> Mono.empty());
    }

    private <T> Mono<T> parseResponse(String json, Class<T> clazz) {
        try {
            return Mono.just(objectMapper.readValue(json, clazz));
        } catch (Exception e) {
            log.error("Error parsing Liferay JSON for {}", clazz.getSimpleName(), e);
            return Mono.error(e);
        }
    }
}