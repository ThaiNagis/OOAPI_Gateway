package vn.edu.ctu.unified_ooapi_gateway.service.organizations;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayAddressResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayGeolocationResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayOrganizationResponse;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Slf4j
@Service("organizationsLiferayService")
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
        log.info("LiferayService initialized for Organizations with base URL: {}", baseUrl);
    }

    /**
     * Láº¥y danh sÃ¡ch Organizations tá»« Liferay vá»›i query parameters
     */
    public Mono<LiferayOrganizationResponse> getOrganizations(String primaryCode,
                                                              Integer pageSize,
                                                              Integer pageNumber,
                                                              String consumer,
                                                              String q,
                                                              String organizationType,
                                                              java.util.List<String> sort) {
        log.debug("Fetching organizations from Liferay with params...");
        
        return webClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/o/c/organizations");
                    
                    // Add query parameters if provided
                    if (primaryCode != null && !primaryCode.isEmpty()) {
                        uriBuilder.queryParam("filter", "primaryCode eq '" + primaryCode + "'");
                    }
                    if (pageSize != null) {
                        uriBuilder.queryParam("pageSize", pageSize);
                    } else {
                        uriBuilder.queryParam("pageSize", 200); // Default
                    }
                    if (pageNumber != null) {
                        uriBuilder.queryParam("page", pageNumber);
                    }
                    if (consumer != null && !consumer.isEmpty()) {
                        uriBuilder.queryParam("consumerx-consumer", consumer);
                    }
                    if (q != null && !q.isEmpty()) {
                        uriBuilder.queryParam("search", q);
                    }
                    if (organizationType != null && !organizationType.isEmpty()) {
                        uriBuilder.queryParam("filter", "organizationType eq '" + organizationType + "'");
                    }
                    if (sort != null && !sort.isEmpty()) {
                        uriBuilder.queryParam("sort", String.join(",", sort));
                    }
                    
                    return uriBuilder.build();
                })
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Organizations Response ===\n{}", json))
                .flatMap(json -> parseResponse(json, LiferayOrganizationResponse.class))
                .doOnError(e -> log.error("âŒ Error fetching organizations from Liferay", e))
                .onErrorResume(e -> Mono.just(new LiferayOrganizationResponse())); // Tráº£ vá» rá»—ng náº¿u lá»—i
    }
    
    /**
     * Láº¥y danh sÃ¡ch Organizations tá»« Liferay (backward compatibility)
     */
    public Mono<LiferayOrganizationResponse> getOrganizations() {
        return getOrganizations(null, null, null, null, null, null, null);
    }

    /**
     * Láº¥y má»™t Organization theo ID hoáº·c ERC (há»— trá»£ cáº£ hai)
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayOrganization> getOrganizationById(String organizationId) {
        log.debug("Fetching organization by ID/ERC: {}", organizationId);
        
        // Thá»­ xem cÃ³ pháº£i ID sá»‘ khÃ´ng
        try {
            Long id = Long.parseLong(organizationId);
            // Náº¿u lÃ  sá»‘, dÃ¹ng endpoint vá»›i ID
            return webClient.get()
                    .uri("/o/c/organizations/{id}", id)
                    .header("Authorization", authHeader)
                    .retrieve()
                    .bodyToMono(String.class)
                    .doOnNext(json -> log.debug("=== RAW Liferay Organization Response for ID {} ===\n{}", id, json))
                    .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayOrganization.class))
                    .doOnError(e -> log.error("âŒ Error fetching organization by ID {}", id, e))
                    .onErrorResume(e -> Mono.empty());
        } catch (NumberFormatException e) {
            // Náº¿u khÃ´ng pháº£i sá»‘, coi nhÆ° ERC/UUID
            return webClient.get()
                    .uri("/o/c/organizations/by-external-reference-code/{erc}", organizationId)
                    .header("Authorization", authHeader)
                    .retrieve()
                    .bodyToMono(String.class)
                    .doOnNext(json -> log.debug("=== RAW Liferay Organization Response for ERC {} ===\n{}", organizationId, json))
                    .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayOrganization.class))
                    .doOnError(err -> log.error("âŒ Error fetching organization by ERC {}", organizationId, err))
                    .onErrorResume(err -> Mono.empty());
        }
    }

    /**
     * Láº¥y danh sÃ¡ch Programs cho má»™t Organization theo ID hoáº·c ERC (há»— trá»£ cáº£ hai) vá»›i query parameters
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayProgramResponse> getProgramsForOrganization(
            String organizationId,
            Integer pageSize,
            Integer pageNumber,
            String consumer,
            String q,
            String teachingLanguage,
            String programType,
            String qualificationAwarded,
            String levelOfQualification,
            String sector,
            String fieldsOfStudy,
            String sort) {
        log.debug("Fetching programs for organization ID/ERC: {} with filters", organizationId);
        
        // Thá»­ xem cÃ³ pháº£i ID sá»‘ khÃ´ng
        try {
            Long id = Long.parseLong(organizationId);
            // Náº¿u lÃ  sá»‘, dÃ¹ng trá»±c tiáº¿p endpoint vá»›i ID
            return getProgramsByOrgId(id, pageSize, pageNumber, consumer, q, 
                    teachingLanguage, programType, qualificationAwarded, 
                    levelOfQualification, sector, fieldsOfStudy, sort);
        } catch (NumberFormatException e) {
            // Náº¿u khÃ´ng pháº£i sá»‘, coi nhÆ° ERC/UUID
            // Pháº£i fetch organization trÆ°á»›c Ä‘á»ƒ láº¥y ID sá»‘, vÃ¬ Liferay khÃ´ng há»— trá»£ programs qua ERC
            log.debug("ERC detected, fetching organization first to get numeric ID...");
            return getOrganizationById(organizationId)
                    .flatMap(org -> {
                        if (org != null && org.getId() != null) {
                            log.debug("Found organization ID {} for ERC {}", org.getId(), organizationId);
                            return getProgramsByOrgId(org.getId(), pageSize, pageNumber, consumer, q, 
                                    teachingLanguage, programType, qualificationAwarded, 
                                    levelOfQualification, sector, fieldsOfStudy, sort);
                        } else {
                            log.warn("Organization not found for ERC: {}", organizationId);
                            return Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayProgramResponse());
                        }
                    });
        }
    }

    /**
     * Láº¥y programs theo organization ID sá»‘ vá»›i query parameters
     */
    private Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayProgramResponse> getProgramsByOrgId(
            Long orgId,
            Integer pageSize,
            Integer pageNumber,
            String consumer,
            String q,
            String teachingLanguage,
            String programType,
            String qualificationAwarded,
            String levelOfQualification,
            String sector,
            String fieldsOfStudy,
            String sort) {
        
        return webClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/o/c/organizations/{id}/organizationHasProgram");
                    
                    // ThÃªm pagination parameters
                    if (pageSize != null && pageSize > 0) {
                        uriBuilder.queryParam("pageSize", pageSize);
                    }
                    if (pageNumber != null && pageNumber >= 1) {
                        uriBuilder.queryParam("page", pageNumber);
                    }
                    
                    // ThÃªm search parameter
                    if (q != null && !q.trim().isEmpty()) {
                        uriBuilder.queryParam("search", q);
                    }
                    
                    // ThÃªm filter parameters
                    if (teachingLanguage != null && !teachingLanguage.trim().isEmpty()) {
                        uriBuilder.queryParam("filter", "teachingLanguage eq '" + teachingLanguage + "'");
                    }
                    if (programType != null && !programType.trim().isEmpty()) {
                        uriBuilder.queryParam("filter", "programType/key eq '" + programType + "'");
                    }
                    if (qualificationAwarded != null && !qualificationAwarded.trim().isEmpty()) {
                        uriBuilder.queryParam("filter", "qualificationAwarded/key eq '" + qualificationAwarded + "'");
                    }
                    if (levelOfQualification != null && !levelOfQualification.trim().isEmpty()) {
                        uriBuilder.queryParam("filter", "levelOfQualification eq '" + levelOfQualification + "'");
                    }
                    if (sector != null && !sector.trim().isEmpty()) {
                        uriBuilder.queryParam("filter", "sector eq '" + sector + "'");
                    }
                    if (fieldsOfStudy != null && !fieldsOfStudy.trim().isEmpty()) {
                        uriBuilder.queryParam("filter", "fieldsOfStudy eq '" + fieldsOfStudy + "'");
                    }
                    
                    // ThÃªm sort parameter
                    if (sort != null && !sort.trim().isEmpty()) {
                        uriBuilder.queryParam("sort", sort);
                    }
                    
                    return uriBuilder.build(orgId);
                })
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Programs Response for Org ID {} ===\n{}", orgId, json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayProgramResponse.class))
                .doOnError(e -> log.error("âŒ Error fetching programs for org ID {}", orgId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayProgramResponse()));
    }

    /**
     * Láº¥y danh sÃ¡ch Addresses cho má»™t Organization
     */
    public Mono<LiferayAddressResponse> getAddressesForOrganization(Long organizationId) {
        if (organizationId == null || organizationId <= 0) {
            return Mono.just(new LiferayAddressResponse()); // Tráº£ vá» rá»—ng náº¿u khÃ´ng cÃ³ ID
        }
        log.debug("Fetching addresses for organization ID: {}", organizationId);
        return webClient.get()
                .uri("/o/c/organizations/{id}/address", organizationId) // API láº¥y address theo organization
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Address Response for Org {} ===\n{}", organizationId, json))
                .flatMap(json -> parseResponse(json, LiferayAddressResponse.class))
                .doOnError(e -> log.error("âŒ Error fetching addresses for org ID {}", organizationId, e))
                .onErrorResume(e -> Mono.just(new LiferayAddressResponse()));
    }

    /**
     * Láº¥y danh sÃ¡ch Geolocation cho má»™t Address
     */
    public Mono<LiferayGeolocationResponse> getGeolocationsForAddress(Long addressId) {
        if (addressId == null || addressId <= 0) {
            return Mono.just(new LiferayGeolocationResponse()); // Tráº£ vá» rá»—ng náº¿u khÃ´ng cÃ³ ID
        }
        log.debug("Fetching geolocations for address ID: {}", addressId);
        // Giáº£ Ä‘á»‹nh API endpoint. Liferay cÃ³ thá»ƒ khÃ´ng há»— trá»£ /geolocations.
        // ÄÃ¢y lÃ  má»™t vÃ­ dá»¥ dá»±a trÃªn cÃ¡c dá»± Ã¡n trÆ°á»›c. 
        // Náº¿u API nÃ y khÃ´ng tá»“n táº¡i, báº¡n cáº§n Ä‘iá»u chá»‰nh logic trong TransformService.
        return webClient.get()
                .uri("/o/c/addresses/{id}/geolocations", addressId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Geolocation Response for Address {} ===\n{}", addressId, json))
                .flatMap(json -> parseResponse(json, LiferayGeolocationResponse.class))
                .doOnError(e -> log.error("âŒ Error fetching geolocations for address ID {}", addressId, e))
                .onErrorResume(e -> Mono.just(new LiferayGeolocationResponse()));
    }

    /**
     * Láº¥y danh sÃ¡ch Courses cho má»™t Organization theo ID hoáº·c ERC vá»›i query parameters
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayCourseResponse> getCoursesForOrganization(
            String organizationId,
            Integer pageSize,
            Integer pageNumber,
            String consumer,
            String q,
            String teachingLanguage,
            String modeOfDelivery,
            String level,
            String sort) {
        log.debug("Fetching courses for organization ID/ERC: {} with filters", organizationId);
        
        // Thá»­ xem cÃ³ pháº£i ID sá»‘ khÃ´ng
        try {
            Long id = Long.parseLong(organizationId);
            // Náº¿u lÃ  sá»‘, dÃ¹ng trá»±c tiáº¿p endpoint vá»›i ID
            return getCoursesByOrgId(id, pageSize, pageNumber, consumer, q, 
                    teachingLanguage, modeOfDelivery, level, sort);
        } catch (NumberFormatException e) {
            // Náº¿u khÃ´ng pháº£i sá»‘, coi nhÆ° ERC/UUID
            // Pháº£i fetch organization trÆ°á»›c Ä‘á»ƒ láº¥y ID sá»‘
            log.debug("ERC detected, fetching organization first to get numeric ID...");
            return getOrganizationById(organizationId)
                    .flatMap(org -> {
                        if (org != null && org.getId() != null) {
                            log.debug("Found organization ID {} for ERC {}", org.getId(), organizationId);
                            return getCoursesByOrgId(org.getId(), pageSize, pageNumber, consumer, q, 
                                    teachingLanguage, modeOfDelivery, level, sort);
                        } else {
                            log.warn("Organization not found for ERC: {}", organizationId);
                            return Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayCourseResponse());
                        }
                    });
        }
    }

    /**
     * Láº¥y courses theo organization ID sá»‘ vá»›i query parameters
     */
    private Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayCourseResponse> getCoursesByOrgId(
            Long orgId,
            Integer pageSize,
            Integer pageNumber,
            String consumer,
            String q,
            String teachingLanguage,
            String modeOfDelivery,
            String level,
            String sort) {
        
        return webClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/o/c/organizations/{id}/courses");
                    
                    // ThÃªm pagination parameters
                    if (pageSize != null && pageSize > 0) {
                        uriBuilder.queryParam("pageSize", pageSize);
                    }
                    if (pageNumber != null && pageNumber >= 1) {
                        uriBuilder.queryParam("page", pageNumber);
                    }
                    
                    // ThÃªm search parameter
                    if (q != null && !q.trim().isEmpty()) {
                        uriBuilder.queryParam("search", q);
                    }
                    
                    // ThÃªm filter parameters
                    if (teachingLanguage != null && !teachingLanguage.trim().isEmpty()) {
                        uriBuilder.queryParam("filter", "teachingLanguage eq '" + teachingLanguage + "'");
                    }
                    if (modeOfDelivery != null && !modeOfDelivery.trim().isEmpty()) {
                        uriBuilder.queryParam("filter", "modesOfDelivery/any(m:m/key eq '" + modeOfDelivery + "')");
                    }
                    if (level != null && !level.trim().isEmpty()) {
                        uriBuilder.queryParam("filter", "level/key eq '" + level + "'");
                    }
                    
                    // ThÃªm sort parameter
                    if (sort != null && !sort.trim().isEmpty()) {
                        uriBuilder.queryParam("sort", sort);
                    }
                    
                    return uriBuilder.build(orgId);
                })
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Courses Response for Org ID {} ===\n{}", orgId, json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayCourseResponse.class))
                .doOnError(e -> log.error("âŒ Error fetching courses for org ID {}", orgId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayCourseResponse()));
    }

    /**
     * Láº¥y danh sÃ¡ch Programs cho má»™t Course
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayProgramResponse> getProgramsForCourse(Long courseId) {
        if (courseId == null || courseId <= 0) {
            return Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayProgramResponse());
        }
        log.debug("Fetching programs for course ID: {}", courseId);
        return webClient.get()
                .uri("/o/c/courses/{id}/program", courseId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Programs Response for Course {} ===\n{}", courseId, json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayProgramResponse.class))
                .doOnError(e -> log.error("âŒ Error fetching programs for course ID {}", courseId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayProgramResponse()));
    }

    /**
     * Láº¥y danh sÃ¡ch Coordinators (Persons) cho má»™t Course
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayPersonResponse> getCoordinatorsForCourse(Long courseId) {
        if (courseId == null || courseId <= 0) {
            return Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayPersonResponse());
        }
        log.debug("Fetching coordinators for course ID: {}", courseId);
        return webClient.get()
                .uri("/o/c/courses/{id}/coordinators", courseId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Coordinators Response for Course {} ===\n{}", courseId, json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayPersonResponse.class))
                .doOnError(e -> log.error("âŒ Error fetching coordinators for course ID {}", courseId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayPersonResponse()));
    }

    /**
     * Láº¥y thÃ´ng tin EducationSpecification theo ID hoáº·c ERC
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayEducationSpecification> getEducationSpecificationById(String educationSpecificationId) {
        if (educationSpecificationId == null || educationSpecificationId.trim().isEmpty()) {
            return Mono.empty();
        }
        
        log.debug("Fetching educationSpecification ID/ERC: {}", educationSpecificationId);
        
        // Thá»­ xem cÃ³ pháº£i ID sá»‘ khÃ´ng
        try {
            Long id = Long.parseLong(educationSpecificationId);
            // Náº¿u lÃ  sá»‘, dÃ¹ng endpoint vá»›i ID
            return webClient.get()
                    .uri("/o/c/educationspecifications/{id}", id)
                    .header("Authorization", authHeader)
                    .retrieve()
                    .bodyToMono(String.class)
                    .doOnNext(json -> log.debug("=== RAW Liferay EducationSpecification Response for ID {} ===\n{}", id, json))
                    .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayEducationSpecification.class))
                    .doOnError(err -> log.error("âŒ Error fetching educationSpecification for ID {}", id, err))
                    .onErrorResume(err -> Mono.empty());
        } catch (NumberFormatException nfe) {
            // Náº¿u khÃ´ng pháº£i sá»‘, coi nhÆ° ERC
            log.debug("ERC detected, using by-external-reference-code endpoint");
            return webClient.get()
                    .uri("/o/c/educationspecifications/by-external-reference-code/{erc}", educationSpecificationId)
                    .header("Authorization", authHeader)
                    .retrieve()
                    .bodyToMono(String.class)
                    .doOnNext(json -> log.debug("=== RAW Liferay EducationSpecification Response for ERC {} ===\n{}", educationSpecificationId, json))
                    .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayEducationSpecification.class))
                    .doOnError(err -> log.error("âŒ Error fetching educationSpecification for ERC {}", educationSpecificationId, err))
                    .onErrorResume(err -> Mono.empty());
        }
    }

    /**
     * Láº¥y danh sÃ¡ch Components cho má»™t Organization theo ID hoáº·c ERC vá»›i query parameters
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayComponentResponse> getComponentsForOrganization(
            String organizationId,
            Integer pageSize,
            Integer pageNumber,
            String consumer,
            String q,
            String teachingLanguage,
            String componentType,
            String sort) {
        log.debug("Fetching components for organization ID/ERC: {} with filters", organizationId);
        
        // Thá»­ xem cÃ³ pháº£i ID sá»‘ khÃ´ng
        try {
            Long id = Long.parseLong(organizationId);
            // Náº¿u lÃ  sá»‘, dÃ¹ng trá»±c tiáº¿p endpoint vá»›i ID
            return getComponentsByOrgId(id, pageSize, pageNumber, consumer, q, 
                    teachingLanguage, componentType, sort);
        } catch (NumberFormatException e) {
            // Náº¿u khÃ´ng pháº£i sá»‘, coi nhÆ° ERC/UUID
            // Pháº£i fetch organization trÆ°á»›c Ä‘á»ƒ láº¥y ID sá»‘
            log.debug("ERC detected, fetching organization first to get numeric ID...");
            return getOrganizationById(organizationId)
                    .flatMap(org -> {
                        if (org != null && org.getId() != null) {
                            log.debug("Found organization ID {} for ERC {}", org.getId(), organizationId);
                            return getComponentsByOrgId(org.getId(), pageSize, pageNumber, consumer, q, 
                                    teachingLanguage, componentType, sort);
                        } else {
                            log.warn("Organization not found for ERC: {}", organizationId);
                            return Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayComponentResponse());
                        }
                    });
        }
    }

    /**
     * Láº¥y components theo organization ID sá»‘ vá»›i query parameters
     */
    private Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayComponentResponse> getComponentsByOrgId(
            Long orgId,
            Integer pageSize,
            Integer pageNumber,
            String consumer,
            String q,
            String teachingLanguage,
            String componentType,
            String sort) {
        
        return webClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/o/c/organizations/{id}/components");
                    
                    // ThÃªm pagination parameters
                    if (pageSize != null && pageSize > 0) {
                        uriBuilder.queryParam("pageSize", pageSize);
                    }
                    if (pageNumber != null && pageNumber >= 1) {
                        uriBuilder.queryParam("page", pageNumber);
                    }
                    
                    // ThÃªm search parameter
                    if (q != null && !q.trim().isEmpty()) {
                        uriBuilder.queryParam("search", q);
                    }
                    
                    // ThÃªm filter parameters
                    if (teachingLanguage != null && !teachingLanguage.trim().isEmpty()) {
                        uriBuilder.queryParam("filter", "teachingLanguage eq '" + teachingLanguage + "'");
                    }
                    if (componentType != null && !componentType.trim().isEmpty()) {
                        uriBuilder.queryParam("filter", "componentType/key eq '" + componentType + "'");
                    }
                    
                    // ThÃªm sort parameter
                    if (sort != null && !sort.trim().isEmpty()) {
                        uriBuilder.queryParam("sort", sort);
                    }
                    
                    return uriBuilder.build(orgId);
                })
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Components Response for Org ID {} ===\n{}", orgId, json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayComponentResponse.class))
                .doOnError(e -> log.error("âŒ Error fetching components for org ID {}", orgId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayComponentResponse()));
    }

    /**
     * Láº¥y danh sÃ¡ch Offerings cho má»™t Organization theo ID hoáº·c ERC vá»›i query parameters
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayOfferingResponse> getOfferingsForOrganization(
            String organizationId,
            Integer pageSize,
            Integer pageNumber,
            String consumer,
            String q,
            String teachingLanguage,
            String offeringType,
            Boolean resultExpected,
            String since,
            String until,
            String sort) {
        log.debug("Fetching offerings for organization ID/ERC: {} with filters", organizationId);
        
        // Thá»­ xem cÃ³ pháº£i ID sá»‘ khÃ´ng
        try {
            Long id = Long.parseLong(organizationId);
            return getOfferingsByOrgId(id, pageSize, pageNumber, consumer, q, 
                    teachingLanguage, offeringType, resultExpected, since, until, sort);
        } catch (NumberFormatException e) {
            log.debug("ERC detected, fetching organization first to get numeric ID...");
            return getOrganizationById(organizationId)
                    .flatMap(org -> {
                        if (org != null && org.getId() != null) {
                            log.debug("Found organization ID {} for ERC {}", org.getId(), organizationId);
                            return getOfferingsByOrgId(org.getId(), pageSize, pageNumber, consumer, q, 
                                    teachingLanguage, offeringType, resultExpected, since, until, sort);
                        } else {
                            log.warn("Organization not found for ERC: {}", organizationId);
                            return Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayOfferingResponse());
                        }
                    });
        }
    }

    /**
     * Láº¥y chi tiáº¿t Ä‘áº§y Ä‘á»§ cá»§a má»™t offering theo ID
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayOffering> getOfferingById(Long offeringId) {
        log.debug("Fetching offering details for ID: {}", offeringId);
        
        return webClient.get()
                .uri("/o/c/offerings/{id}", offeringId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayOffering.class)
                .doOnNext(offering -> log.debug("âœ… Retrieved offering: {}", offering.getName()))
                .doOnError(err -> log.error("âŒ Failed to fetch offering {}: {}", offeringId, err.getMessage()));
    }

    /**
     * Láº¥y offerings theo organization ID sá»‘ vá»›i query parameters
     */
    private Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayOfferingResponse> getOfferingsByOrgId(
            Long orgId,
            Integer pageSize,
            Integer pageNumber,
            String consumer,
            String q,
            String teachingLanguage,
            String offeringType,
            Boolean resultExpected,
            String since,
            String until,
            String sort) {
        
        return webClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/o/c/organizations/{id}/offerings");
                    
                    if (pageSize != null && pageSize > 0) {
                        uriBuilder.queryParam("pageSize", pageSize);
                    }
                    if (pageNumber != null && pageNumber >= 1) {
                        uriBuilder.queryParam("page", pageNumber);
                    }
                    if (q != null && !q.trim().isEmpty()) {
                        uriBuilder.queryParam("search", q);
                    }
                    
                    // Build filter expression
                    StringBuilder filterBuilder = new StringBuilder();
                    if (teachingLanguage != null && !teachingLanguage.trim().isEmpty()) {
                        filterBuilder.append("teachingLanguage eq '").append(teachingLanguage).append("'");
                    }
                    // Táº¡m thá»i comment offeringType filter Ä‘á»ƒ test
                    /*
                    if (offeringType != null && !offeringType.trim().isEmpty()) {
                        if (filterBuilder.length() > 0) filterBuilder.append(" and ");
                        filterBuilder.append("offeringType/key eq '").append(offeringType).append("'");
                    }
                    */
                    if (resultExpected != null) {
                        if (filterBuilder.length() > 0) filterBuilder.append(" and ");
                        filterBuilder.append("resultExpected eq ").append(resultExpected);
                    }
                    if (since != null && !since.trim().isEmpty()) {
                        if (filterBuilder.length() > 0) filterBuilder.append(" and ");
                        filterBuilder.append("startDate ge '").append(since).append("'");
                    }
                    if (until != null && !until.trim().isEmpty()) {
                        if (filterBuilder.length() > 0) filterBuilder.append(" and ");
                        filterBuilder.append("endDate le '").append(until).append("'");
                    }
                    
                    if (filterBuilder.length() > 0) {
                        uriBuilder.queryParam("filter", filterBuilder.toString());
                        log.debug("Applied filter: {}", filterBuilder.toString());
                    }
                    
                    if (sort != null && !sort.trim().isEmpty()) {
                        uriBuilder.queryParam("sort", sort);
                    }
                    
                    String finalUri = uriBuilder.build(orgId).toString();
                    log.debug("Final URI for offerings: {}", finalUri);
                    return uriBuilder.build(orgId);
                })
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Offerings Response for Org ID {} ===\n{}", orgId, json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayOfferingResponse.class))
                .doOnError(e -> log.error("âŒ Error fetching offerings for org ID {}", orgId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayOfferingResponse()));
    }

    /**
     * Láº¥y Price Information cho má»™t Offering
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayCostResponse> getPriceInformationForOffering(Long offeringId) {
        if (offeringId == null || offeringId <= 0) {
            return Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayCostResponse());
        }
        log.debug("Fetching price information for offering ID: {}", offeringId);
        return webClient.get()
                .uri("/o/c/offerings/{id}/priceInformation", offeringId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Price Information Response for Offering {} ===\n{}", offeringId, json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayCostResponse.class))
                .doOnError(e -> log.error("âŒ Error fetching price information for offering ID {}", offeringId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayCostResponse()));
    }

    /**
     * Láº¥y Program Offering theo ID
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayProgramOffering> getProgramOfferingById(Long programOfferingId) {
        if (programOfferingId == null || programOfferingId <= 0) {
            return Mono.empty();
        }
        log.debug("Fetching program offering ID: {}", programOfferingId);
        return webClient.get()
                .uri("/o/c/programofferings/{id}", programOfferingId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Program Offering Response for ID {} ===\n{}", programOfferingId, json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayProgramOffering.class))
                .doOnError(e -> log.error("âŒ Error fetching program offering for ID {}", programOfferingId, e))
                .onErrorResume(e -> Mono.empty());
    }

    /**
     * Láº¥y danh sÃ¡ch Groups cho má»™t Organization theo ID hoáº·c ERC vá»›i query parameters
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayGroupResponse> getGroupsForOrganization(
            String organizationId,
            Integer pageSize,
            Integer pageNumber,
            String consumer,
            String q,
            String groupType,
            String sort) {
        log.debug("Fetching groups for organization ID/ERC: {} with filters", organizationId);
        
        // Thá»­ xem cÃ³ pháº£i ID sá»‘ khÃ´ng
        try {
            Long id = Long.parseLong(organizationId);
            return getGroupsByOrgId(id, pageSize, pageNumber, consumer, q, 
                    groupType, sort);
        } catch (NumberFormatException e) {
            log.debug("ERC detected, fetching organization first to get numeric ID...");
            return getOrganizationById(organizationId)
                    .flatMap(org -> {
                        if (org != null && org.getId() != null) {
                            log.debug("Found organization ID {} for ERC {}", org.getId(), organizationId);
                            return getGroupsByOrgId(org.getId(), pageSize, pageNumber, consumer, q, 
                                    groupType, sort);
                        } else {
                            log.warn("Organization not found for ERC: {}", organizationId);
                            return Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayGroupResponse());
                        }
                    });
        }
    }

    /**
     * Láº¥y groups theo organization ID sá»‘ vá»›i query parameters
     */
    private Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayGroupResponse> getGroupsByOrgId(
            Long orgId,
            Integer pageSize,
            Integer pageNumber,
            String consumer,
            String q,
            String groupType,
            String sort) {
        
        return webClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/o/c/organizations/{id}/7f4781cf-c8d7-23f6-ef9c-6c2f427f23c5");
                    
                    if (pageSize != null && pageSize > 0) {
                        uriBuilder.queryParam("pageSize", pageSize);
                    }
                    if (pageNumber != null && pageNumber >= 1) {
                        uriBuilder.queryParam("page", pageNumber);
                    }
                    if (q != null && !q.trim().isEmpty()) {
                        uriBuilder.queryParam("search", q);
                    }
                    if (groupType != null && !groupType.trim().isEmpty()) {
                        uriBuilder.queryParam("filter", "groupType/key eq '" + groupType + "'");
                    }
                    if (sort != null && !sort.trim().isEmpty()) {
                        uriBuilder.queryParam("sort", sort);
                    }
                    
                    return uriBuilder.build(orgId);
                })
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Groups Response for Org ID {} ===\n{}", orgId, json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayGroupResponse.class))
                .doOnError(e -> log.error("âŒ Error fetching groups for org ID {}", orgId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayGroupResponse()));
    }

    /**
     * Láº¥y danh sÃ¡ch EducationSpecifications cho má»™t Organization theo ID hoáº·c ERC vá»›i query parameters
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayEducationSpecificationResponse> getEducationSpecificationsForOrganization(
            String organizationId,
            Integer pageSize,
            Integer pageNumber,
            String consumer,
            String q,
            String educationSpecificationType,
            String sort) {
        log.debug("Fetching education specifications for organization ID/ERC: {} with filters", organizationId);
        
        // Thá»­ xem cÃ³ pháº£i ID sá»‘ khÃ´ng
        try {
            Long id = Long.parseLong(organizationId);
            return getEducationSpecificationsByOrgId(id, pageSize, pageNumber, consumer, q, 
                    educationSpecificationType, sort);
        } catch (NumberFormatException e) {
            log.debug("ERC detected, fetching organization first to get numeric ID...");
            return getOrganizationById(organizationId)
                    .flatMap(org -> {
                        if (org != null && org.getId() != null) {
                            log.debug("Found organization ID {} for ERC {}", org.getId(), organizationId);
                            return getEducationSpecificationsByOrgId(org.getId(), pageSize, pageNumber, consumer, q, 
                                    educationSpecificationType, sort);
                        } else {
                            log.warn("Organization not found for ERC: {}", organizationId);
                            return Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayEducationSpecificationResponse());
                        }
                    });
        }
    }

    /**
     * Láº¥y education specifications theo organization ID sá»‘ vá»›i query parameters
     */
    private Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayEducationSpecificationResponse> getEducationSpecificationsByOrgId(
            Long orgId,
            Integer pageSize,
            Integer pageNumber,
            String consumer,
            String q,
            String educationSpecificationType,
            String sort) {
        
        return webClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/o/c/organizations/{id}/educationSpecifications");
                    
                    if (pageSize != null && pageSize > 0) {
                        uriBuilder.queryParam("pageSize", pageSize);
                    }
                    if (pageNumber != null && pageNumber >= 1) {
                        uriBuilder.queryParam("page", pageNumber);
                    }
                    if (q != null && !q.trim().isEmpty()) {
                        uriBuilder.queryParam("search", q);
                    }
                    if (educationSpecificationType != null && !educationSpecificationType.trim().isEmpty()) {
                        uriBuilder.queryParam("filter", "educationSpecificationType/key eq '" + educationSpecificationType + "'");
                    }
                    if (sort != null && !sort.trim().isEmpty()) {
                        uriBuilder.queryParam("sort", sort);
                    }
                    
                    return uriBuilder.build(orgId);
                })
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay EducationSpecifications Response for Org ID {} ===\n{}", orgId, json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayEducationSpecificationResponse.class))
                .doOnError(e -> log.error("âŒ Error fetching education specifications for org ID {}", orgId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayEducationSpecificationResponse()));
    }

    /**
     * Láº¥y ComponentOffering theo ID
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayComponentOffering> getComponentOfferingById(Long componentOfferingId) {
        if (componentOfferingId == null || componentOfferingId <= 0) {
            return Mono.empty();
        }
        log.debug("Fetching component offering ID: {}", componentOfferingId);
        return webClient.get()
                .uri("/o/c/componentofferings/{id}", componentOfferingId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay ComponentOffering Response for ID {} ===\n{}", componentOfferingId, json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayComponentOffering.class))
                .doOnError(e -> log.error("âŒ Error fetching component offering for ID {}", componentOfferingId, e))
                .onErrorResume(e -> Mono.empty());
    }

    /**
     * Láº¥y danh sÃ¡ch Rooms cho má»™t ComponentOffering
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayRoomResponse> getRoomsForComponentOffering(Long componentOfferingId) {
        if (componentOfferingId == null || componentOfferingId <= 0) {
            return Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayRoomResponse());
        }
        log.debug("Fetching rooms for component offering ID: {}", componentOfferingId);
        return webClient.get()
                .uri("/o/c/componentofferings/{id}/room", componentOfferingId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Rooms Response for ComponentOffering {} ===\n{}", componentOfferingId, json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayRoomResponse.class))
                .doOnError(e -> log.error("âŒ Error fetching rooms for component offering ID {}", componentOfferingId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayRoomResponse()));
    }

    /**
     * Láº¥y Geolocation theo ID
     */
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayGeolocation> getGeolocationById(Long geolocationId) {
        if (geolocationId == null || geolocationId <= 0) {
            return Mono.empty();
        }
        log.debug("Fetching geolocation ID: {}", geolocationId);
        return webClient.get()
                .uri("/o/c/geolocations/{id}", geolocationId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Geolocation Response for ID {} ===\n{}", geolocationId, json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayGeolocation.class))
                .doOnError(e -> log.error("âŒ Error fetching geolocation for ID {}", geolocationId, e))
                .onErrorResume(e -> Mono.empty());
    }

    /**
     * HÃ m tiá»‡n Ã­ch Ä‘á»ƒ parse JSON vÃ  xá»­ lÃ½ lá»—i
     */
    private <T> Mono<T> parseResponse(String json, Class<T> clazz) {
        try {
            return Mono.just(objectMapper.readValue(json, clazz));
        } catch (Exception e) {
            log.error("âŒ Error parsing Liferay JSON for {}", clazz.getSimpleName(), e);
            return Mono.error(new RuntimeException("Failed to parse Liferay response for " + clazz.getSimpleName(), e));
        }
    }
}