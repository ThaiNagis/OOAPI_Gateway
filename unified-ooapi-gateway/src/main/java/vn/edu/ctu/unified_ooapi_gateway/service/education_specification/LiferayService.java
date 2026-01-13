package vn.edu.ctu.unified_ooapi_gateway.service.education_specification;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay.LiferayEducationSpecificationResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay.LiferayEducationSpecification;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay.LiferayOrganization;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay.LiferayTimelineOverrideResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay.LiferayEducationCourseResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay.LiferayAddressResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay.LiferayPersonResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay.LiferayProgramResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay.LiferayGeoLocationResponse;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Slf4j
@Service("educationSpecificationLiferayService")
public class LiferayService {

    private final WebClient webClient;
    private final String authHeader;
    private final ObjectMapper objectMapper;

    public LiferayService(WebClient.Builder builder,
                          ObjectMapper objectMapper,
                          @Value("${liferay.base-url}") String baseUrl,
                          @Value("${liferay.auth.username}") String username,
                          @Value("${liferay.auth.password}") String password) {
        this.webClient = builder.baseUrl(baseUrl).build();
        this.objectMapper = objectMapper;
        String auth = username + ":" + password;
        this.authHeader = "Basic " + Base64.getEncoder()
                .encodeToString(auth.getBytes(StandardCharsets.UTF_8));
    }

    public Mono<LiferayEducationSpecificationResponse> getEducationSpecifications() {
        return getEducationSpecifications(200, 1);
    }

    public Mono<LiferayEducationSpecificationResponse> getEducationSpecifications(Integer pageSize, Integer pageNumber) {
        int size = (pageSize != null && pageSize > 0) ? pageSize : 10;
        int page = (pageNumber != null && pageNumber > 0) ? pageNumber : 1;
        
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/o/c/educationspecifications")
                        .queryParam("pageSize", size)
                        .queryParam("page", page)
                        .build())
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

    public Mono<LiferayEducationSpecification> getEducationSpecificationByExternalReferenceCode(String externalReferenceCode) {
        if (externalReferenceCode == null || externalReferenceCode.isEmpty()) {
            return Mono.empty();
        }
        return webClient.get()
                .uri("/o/c/educationspecifications/by-external-reference-code/{erc}", externalReferenceCode)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .flatMap(json -> parseResponse(json, LiferayEducationSpecification.class))
                .doOnError(e -> log.error("Failed fetching education specification by ERC {}", externalReferenceCode, e))
                .onErrorResume(e -> Mono.empty());
    }

    public Mono<LiferayTimelineOverrideResponse> getTimelineOverridesByEducationSpecificationId(Long educationSpecificationId) {
        if (educationSpecificationId == null || educationSpecificationId <= 0) {
            return Mono.just(new LiferayTimelineOverrideResponse());
        }
        // endpoint: /o/c/educationspecifications/{id}/timelineOverride
        return webClient.get()
                .uri("/o/c/educationspecifications/{id}/timelineOverride", educationSpecificationId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .flatMap(json -> parseResponse(json, LiferayTimelineOverrideResponse.class))
                .doOnError(e -> log.error("Failed to fetch timelineOverride for educationSpec {}", educationSpecificationId, e))
                .onErrorResume(e -> Mono.just(new LiferayTimelineOverrideResponse()));
    }

    public Mono<LiferayEducationCourseResponse> getEducationCoursesByEducationSpecificationId(Long educationSpecificationId) {
        if (educationSpecificationId == null || educationSpecificationId <= 0) {
            return Mono.just(new LiferayEducationCourseResponse());
        }
        // Using the relationship endpoint: /o/c/educationspecifications/{id}/e9b44345-28f0-b921-2996-4a1a4d367f05
        return webClient.get()
                .uri("/o/c/educationspecifications/{id}/e9b44345-28f0-b921-2996-4a1a4d367f05", educationSpecificationId)
                .header("Authorization", authHeader)
                .exchangeToMono(resp -> handleResponse(resp, LiferayEducationCourseResponse.class))
                .doOnError(e -> log.error("Failed to fetch courses for educationSpec {}", educationSpecificationId, e))
                .onErrorResume(e -> Mono.just(new LiferayEducationCourseResponse()));
    }

    public Mono<LiferayAddressResponse> getAddressesByOrganizationId(Long organizationId) {
        if (organizationId == null || organizationId <= 0) {
            return Mono.just(new LiferayAddressResponse());
        }
        // Using the relationship endpoint: /o/c/organizations/{id}/address
        return webClient.get()
                .uri("/o/c/organizations/{id}/address", organizationId)
                .header("Authorization", authHeader)
                .exchangeToMono(resp -> handleResponse(resp, LiferayAddressResponse.class))
                .doOnError(e -> log.error("Failed to fetch addresses for organization {}", organizationId, e))
                .onErrorResume(e -> Mono.just(new LiferayAddressResponse()));
    }

    public Mono<LiferayPersonResponse> getCoordinatorsByCourseId(Long courseId) {
        if (courseId == null || courseId <= 0) {
            return Mono.just(new LiferayPersonResponse());
        }
        return webClient.get()
                .uri("/o/c/courses/{id}/coordinators", courseId)
                .header("Authorization", authHeader)
                .exchangeToMono(resp -> handleResponse(resp, LiferayPersonResponse.class))
                .doOnError(e -> log.error("Failed to fetch coordinators for course {}", courseId, e))
                .onErrorResume(e -> Mono.just(new LiferayPersonResponse()));
    }

    public Mono<LiferayProgramResponse> getProgramsByCourseId(Long courseId) {
        if (courseId == null || courseId <= 0) {
            return Mono.just(new LiferayProgramResponse());
        }
        return webClient.get()
                .uri("/o/c/courses/{id}/programCourse", courseId)
                .header("Authorization", authHeader)
                .exchangeToMono(resp -> handleResponse(resp, LiferayProgramResponse.class))
                .doOnError(e -> log.error("Failed to fetch programs for course {}", courseId, e))
                .onErrorResume(e -> Mono.just(new LiferayProgramResponse()));
    }

    public Mono<LiferayGeoLocationResponse> getGeoLocationByAddressId(Long addressId) {
        if (addressId == null || addressId <= 0) {
            return Mono.just(new LiferayGeoLocationResponse());
        }
        // Using the relationship endpoint: /o/c/addresses/{id}/geolocations
        return webClient.get()
                .uri("/o/c/addresses/{id}/geolocations", addressId)
                .header("Authorization", authHeader)
                .exchangeToMono(resp -> handleResponse(resp, LiferayGeoLocationResponse.class))
                .doOnError(e -> log.error("Failed to fetch geolocation for address {}", addressId, e))
                .onErrorResume(e -> Mono.just(new LiferayGeoLocationResponse()));
    }

    public Mono<LiferayProgramResponse> getProgramsByEducationSpecificationId(Long educationSpecificationId) {
        if (educationSpecificationId == null || educationSpecificationId <= 0) {
            return Mono.just(new LiferayProgramResponse());
        }
        // Using the relationship endpoint: /o/c/educationspecifications/{id}/3b357945-3ec1-0e91-311b-84a6f73b3810
        return webClient.get()
                .uri("/o/c/educationspecifications/{id}/3b357945-3ec1-0e91-311b-84a6f73b3810", educationSpecificationId)
                .header("Authorization", authHeader)
                .exchangeToMono(resp -> handleResponse(resp, LiferayProgramResponse.class))
                .doOnError(e -> log.error("Failed to fetch programs for educationSpec {}", educationSpecificationId, e))
                .onErrorResume(e -> Mono.just(new LiferayProgramResponse()));
    }

    public Mono<LiferayPersonResponse> getCoordinatorsByProgramId(Long programId) {
        if (programId == null || programId <= 0) {
            return Mono.just(new LiferayPersonResponse());
        }
        // Using the relationship endpoint: /o/c/programs/{id}/coodinator
        return webClient.get()
                .uri("/o/c/programs/{id}/coodinator", programId)
                .header("Authorization", authHeader)
                .exchangeToMono(resp -> handleResponse(resp, LiferayPersonResponse.class))
                .doOnError(e -> log.error("Failed to fetch coordinators for program {}", programId, e))
                .onErrorResume(e -> Mono.just(new LiferayPersonResponse()));
    }

    private <T> Mono<T> handleResponse(org.springframework.web.reactive.function.client.ClientResponse resp, Class<T> clazz) {
        if (resp.statusCode().is2xxSuccessful()) {
            return resp.bodyToMono(String.class)
                    .flatMap(json -> parseResponse(json, clazz));
        }
        return resp.bodyToMono(String.class)
                .defaultIfEmpty("")
                .flatMap(body -> Mono.error(new org.springframework.web.server.ResponseStatusException(resp.statusCode(), body)));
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