package vn.edu.ctu.unified_ooapi_gateway.service.courses;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.courses.liferay.*;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

@Slf4j
@Service("coursesLiferayApiService")
public class LiferayApiService {

    private final WebClient webClient;
    private final String authHeader;
    private final ObjectMapper objectMapper;

    public LiferayApiService(WebClient.Builder builder,
                             ObjectMapper objectMapper,
                             @Value("${liferay.base-url}") String baseUrl,
                             @Value("${liferay.auth.username}") String username,
                             @Value("${liferay.auth.password}") String password) {
        this.webClient = builder
                .baseUrl(baseUrl)
                .defaultHeaders(headers -> headers.setBasicAuth(username, password))
                .build();
        this.objectMapper = objectMapper;
        String auth = username + ":" + password;
        this.authHeader = "Basic " + Base64.getEncoder()
                .encodeToString(auth.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Láº¥y danh sÃ¡ch courses tá»« Liferay vá»›i query parameters
     */
    public Mono<LiferayCourseResponse> getCourses(Integer page, Integer pageSize, String primaryCode, String consumer, 
                                                   String q, String teachingLanguage, String level, 
                                                   String modeOfDelivery, String sort) {
        // Tá»‘i Æ°u: dÃ¹ng pageSize tá»« request hoáº·c default 20 Ä‘á»ƒ giáº£m data fetch
        int actualPageSize = (pageSize != null && pageSize > 0) ? pageSize : 20;
        int actualPage = (page != null && page > 0) ? page : 1;
        
        StringBuilder uriBuilder = new StringBuilder("/o/c/courses?");
        uriBuilder.append("page=").append(actualPage);
        uriBuilder.append("&pageSize=").append(actualPageSize);
        
        // CHá»ˆ gá»­i search vÃ  sort xuá»‘ng Liferay
        // Filter sáº½ thá»±c hiá»‡n client-side trong CourseTransformService
        if (q != null && !q.isEmpty()) {
            uriBuilder.append("&search=").append(q);
        }
        
        if (sort != null && !sort.isEmpty()) {
            uriBuilder.append("&sort=").append(sort);
        }
        
        String uri = uriBuilder.toString();
        log.info("Calling Liferay API: {} (filters will be applied client-side)", uri);
        
        return webClient.get()
                .uri(uri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .flatMap(json -> parseResponse(json, LiferayCourseResponse.class))
                .doOnError(e -> log.error("Failed to fetch courses", e))
                .onErrorResume(e -> Mono.just(new LiferayCourseResponse()));
    }

    /**
     * Láº¥y course theo ID
     */
    public Mono<LiferayCourse> getCourse(Long id) {
        if (id == null || id <= 0) {
            return Mono.empty();
        }
        return webClient.get()
                .uri("/o/c/courses/{id}", id)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .flatMap(json -> parseResponse(json, LiferayCourse.class))
                .doOnError(e -> log.error("Failed fetching course {}", id, e))
                .onErrorResume(e -> Mono.empty());
    }

    /**
     * Láº¥y course theo ExternalReferenceCode
     */
    public Mono<LiferayCourse> getCourseByExternalReferenceCode(String externalReferenceCode) {
        if (externalReferenceCode == null || externalReferenceCode.isEmpty()) {
            return Mono.empty();
        }
        return webClient.get()
                .uri("/o/c/courses/by-external-reference-code/{erc}", externalReferenceCode)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .flatMap(json -> parseResponse(json, LiferayCourse.class))
                .doOnError(e -> log.error("Failed fetching course by ERC {}", externalReferenceCode, e))
                .onErrorResume(e -> Mono.empty());
    }

    /**
     * Láº¥y addresses cá»§a organization theo ID
     */
    public Mono<LiferayAddressResponse> getOrganizationAddresses(Long organizationId) {
        if (organizationId == null || organizationId <= 0) {
            log.debug("OrganizationId is null or invalid: {}", organizationId);
            return Mono.just(new LiferayAddressResponse());
        }
        
        log.debug("Fetching addresses for organization ID: {}", organizationId);
        
        return webClient.get()
                .uri("/o/c/organizations/{id}/address", organizationId)
                .header("Authorization", authHeader)
                .exchangeToMono(resp -> handleResponse(resp, LiferayAddressResponse.class))
                .doOnSuccess(resp -> log.debug("Successfully fetched {} addresses for organization {}", 
                        resp.getItems() != null ? resp.getItems().size() : 0, organizationId))
                .doOnError(e -> log.error("Failed to fetch addresses for organization {}", organizationId, e))
                .onErrorResume(e -> Mono.just(new LiferayAddressResponse()));
    }

    /**
     * Láº¥y programs liÃªn quan Ä‘áº¿n course
     */
    public Mono<LiferayProgramResponse> getCourseProgramCourse(Long courseId) {
        if (courseId == null || courseId <= 0) {
            return Mono.just(new LiferayProgramResponse());
        }
        return webClient.get()
                .uri("/o/c/courses/{id}/program", courseId)
                .header("Authorization", authHeader)
                .exchangeToMono(resp -> handleResponse(resp, LiferayProgramResponse.class))
                .doOnError(e -> log.error("Failed to fetch programs for course {}", courseId, e))
                .onErrorResume(e -> Mono.just(new LiferayProgramResponse()));
    }

    /**
     * Láº¥y coordinators cá»§a course
     */
    public Mono<LiferayPersonResponse> getCourseCoordinators(Long courseId) {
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

    /**
     * Láº¥y organization theo ID
     */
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

    /**
     * Láº¥y geoLocation theo addressId
     */
    public Mono<LiferayGeoLocationResponse> getGeoLocationByAddressId(Long addressId) {
        if (addressId == null || addressId <= 0) {
            log.debug("AddressId is null or invalid: {}", addressId);
            return Mono.just(new LiferayGeoLocationResponse());
        }
        
        log.debug("Fetching geolocation for address ID: {}", addressId);
        
        return webClient.get()
                .uri("/o/c/addresses/{id}/geolocations", addressId)
                .header("Authorization", authHeader)
                .exchangeToMono(resp -> handleResponse(resp, LiferayGeoLocationResponse.class))
                .doOnSuccess(resp -> log.debug("Successfully fetched geolocation for address {}: {} items", 
                        addressId, resp.getItems() != null ? resp.getItems().size() : 0))
                .doOnError(e -> log.error("Failed to fetch geolocation for address {}", addressId, e))
                .onErrorResume(e -> Mono.just(new LiferayGeoLocationResponse()));
    }

    /**
     * Láº¥y timeline overrides cá»§a course
     */
    public Mono<LiferayCourseTimelineOverrideResponse> getCourseTimelineOverrides(Long courseId) {
        if (courseId == null || courseId <= 0) {
            log.debug("CourseId is null or invalid: {}", courseId);
            return Mono.just(new LiferayCourseTimelineOverrideResponse());
        }
        
        log.debug("Fetching timeline overrides for course ID: {}", courseId);
        
        return webClient.get()
                .uri("/o/c/courses/{id}/timelineOverride", courseId)
                .header("Authorization", authHeader)
                .exchangeToMono(resp -> handleResponse(resp, LiferayCourseTimelineOverrideResponse.class))
                .doOnSuccess(resp -> log.debug("Successfully fetched {} timeline overrides for course {}", 
                        resp.getItems() != null ? resp.getItems().size() : 0, courseId))
                .doOnError(e -> log.error("Failed to fetch timeline overrides for course {}", courseId, e))
                .onErrorResume(e -> Mono.just(new LiferayCourseTimelineOverrideResponse()));
    }

    private <T> Mono<T> handleResponse(org.springframework.web.reactive.function.client.ClientResponse resp, Class<T> clazz) {
        if (resp.statusCode().is2xxSuccessful()) {
            return resp.bodyToMono(String.class)
                    .flatMap(json -> parseResponse(json, clazz));
        }
        return resp.bodyToMono(String.class)
                .defaultIfEmpty("")
                .flatMap(body -> Mono.error(new org.springframework.web.server.ResponseStatusException(
                        resp.statusCode(), body)));
    }

    /**
     * Láº¥y components cá»§a course vá»›i query parameters
     */
    public Mono<LiferayComponentResponse> getCourseComponents(Long courseId, Integer pageNumber, Integer pageSize,
                                                               String consumer, String q, String teachingLanguage,
                                                               String componentType, String sort) {
        log.debug("Fetching components for course ID: {}, page: {}, size: {}", courseId, pageNumber, pageSize);
        
        // Tá»‘i Æ°u: dÃ¹ng pageSize tá»« request hoáº·c default 20
        int actualPageSize = (pageSize != null && pageSize > 0) ? pageSize : 20;
        int actualPage = (pageNumber != null && pageNumber > 0) ? pageNumber : 1;
        
        StringBuilder uriBuilder = new StringBuilder("/o/c/courses/");
        uriBuilder.append(courseId).append("/componentes?");
        uriBuilder.append("page=").append(actualPage);
        uriBuilder.append("&pageSize=").append(actualPageSize);
        
        // CHá»ˆ gá»­i search vÃ  sort xuá»‘ng Liferay
        // Filter teachingLanguage vÃ  componentType sáº½ xá»­ lÃ½ client-side
        if (q != null && !q.isEmpty()) {
            uriBuilder.append("&search=").append(q);
        }
        if (sort != null && !sort.isEmpty()) {
            uriBuilder.append("&sort=").append(sort);
        }
        
        String uri = uriBuilder.toString();
        log.info("Calling Liferay API: {} (filters will be applied client-side)", uri);
        
        return webClient.get()
                .uri(uri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("Components response: {}", json))
                .flatMap(json -> parseResponse(json, LiferayComponentResponse.class))
                .doOnError(error -> log.error("Error fetching components for course {}", courseId, error));
    }

    /**
     * Láº¥y components cá»§a course theo ERC vá»›i query parameters
     */
    public Mono<LiferayComponentResponse> getCourseComponentsByERC(String courseERC, Integer pageNumber, Integer pageSize,
                                                                    String consumer, String q, String teachingLanguage,
                                                                    String componentType, String sort) {
        log.debug("Fetching components for course ERC: {}, page: {}, size: {}", courseERC, pageNumber, pageSize);
        
        // BÆ°á»›c 1: TÃ¬m course theo ERC Ä‘á»ƒ láº¥y numeric ID
        return getCourseByExternalReferenceCode(courseERC)
                .flatMap(course -> {
                    if (course.getId() == null) {
                        log.error("Course with ERC {} has no ID", courseERC);
                        return Mono.error(new RuntimeException("Course ID not found for ERC: " + courseERC));
                    }
                    
                    // BÆ°á»›c 2: Gá»i components vá»›i numeric ID
                    log.debug("Found course ID {} for ERC {}, fetching components", course.getId(), courseERC);
                    return getCourseComponents(course.getId(), pageNumber, pageSize, consumer, q, teachingLanguage, componentType, sort);
                })
                .doOnError(error -> log.error("Error fetching components for course ERC {}", courseERC, error));
    }

    /**
     * Láº¥y course offerings cá»§a course vá»›i query parameters
     */
    public Mono<LiferayCourseOfferingResponse> getCourseOfferings(Long courseId, Integer pageNumber, Integer pageSize,
                                                                   String consumer, String q, String teachingLanguage,
                                                                   String modeOfDelivery, Boolean resultExpected,
                                                                   String since, String until, String sort) {
        log.debug("Fetching course offerings for course ID: {}, page: {}, size: {}", courseId, pageNumber, pageSize);
        
        // Tá»‘i Æ°u: dÃ¹ng pageSize tá»« request hoáº·c default 20
        int actualPageSize = (pageSize != null && pageSize > 0) ? pageSize : 20;
        int actualPage = (pageNumber != null && pageNumber > 0) ? pageNumber : 1;
        
        StringBuilder uriBuilder = new StringBuilder("/o/c/courses/");
        uriBuilder.append(courseId).append("/courseOfferings?");
        uriBuilder.append("page=").append(actualPage);
        uriBuilder.append("&pageSize=").append(actualPageSize);
        
        // CHá»ˆ gá»­i search vÃ  sort xuá»‘ng Liferay
        // Filter teachingLanguage, modeOfDelivery, resultExpected, since, until sáº½ xá»­ lÃ½ client-side
        if (q != null && !q.isEmpty()) {
            uriBuilder.append("&search=").append(q);
        }
        if (sort != null && !sort.isEmpty()) {
            uriBuilder.append("&sort=").append(sort);
        }
        
        String uri = uriBuilder.toString();
        log.info("Calling Liferay API: {} (filters will be applied client-side)", uri);
        
        return webClient.get()
                .uri(uri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("Course offerings response: {}", json))
                .flatMap(json -> parseResponse(json, LiferayCourseOfferingResponse.class))
                .doOnError(error -> log.error("Error fetching course offerings for course {}", courseId, error));
    }

    /**
     * Láº¥y offerings theo courseOffering ID vá»›i nested field ERC
     */
    public Mono<LiferayOfferingResponse> getOfferingsByCourseOfferingId(Long courseOfferingId) {
        log.debug("Fetching offerings for courseOffering ID: {}", courseOfferingId);
        
        // ERC cá»§a nested field offerings trong courseOffering
        String nestedFieldERC = "91c3e447-33d1-3012-67ef-9212e2923ae0";
        
        String uri = String.format("/o/c/courseofferings/%d/%s", courseOfferingId, nestedFieldERC);
        
        log.debug("Calling Liferay API: {}", uri);
        
        return webClient.get()
                .uri(uri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("Offerings response: {}", json))
                .flatMap(json -> parseResponse(json, LiferayOfferingResponse.class))
                .doOnError(error -> log.error("Error fetching offerings for courseOffering {}", courseOfferingId, error))
                .onErrorResume(e -> Mono.just(new LiferayOfferingResponse()));
    }

    /**
     * Láº¥y price information cá»§a offering
     */
    public Mono<LiferayPriceInformationResponse> getPriceInformation(Long offeringId) {
        log.debug("Fetching price information for offering ID: {}", offeringId);
        
        String uri = String.format("/o/c/offerings/%d/priceInformation", offeringId);
        
        log.debug("Calling Liferay API: {}", uri);
        
        return webClient.get()
                .uri(uri)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("Price information response: {}", json))
                .flatMap(json -> parseResponse(json, LiferayPriceInformationResponse.class))
                .doOnError(error -> log.error("Error fetching price information for offering {}", offeringId, error))
                .onErrorResume(e -> Mono.just(new LiferayPriceInformationResponse()));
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
