package vn.edu.ctu.organizations_gateway.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import vn.edu.ctu.organizations_gateway.dto.liferay.LiferayAddressResponse;
import vn.edu.ctu.organizations_gateway.dto.liferay.LiferayGeolocationResponse;
import vn.edu.ctu.organizations_gateway.dto.liferay.LiferayOrganizationResponse;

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
        log.info("LiferayService initialized for Organizations with base URL: {}", baseUrl);
    }

    /**
     * Lấy danh sách Organizations từ Liferay với query parameters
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
                .doOnError(e -> log.error("❌ Error fetching organizations from Liferay", e))
                .onErrorResume(e -> Mono.just(new LiferayOrganizationResponse())); // Trả về rỗng nếu lỗi
    }
    
    /**
     * Lấy danh sách Organizations từ Liferay (backward compatibility)
     */
    public Mono<LiferayOrganizationResponse> getOrganizations() {
        return getOrganizations(null, null, null, null, null, null, null);
    }

    /**
     * Lấy một Organization theo ID hoặc ERC (hỗ trợ cả hai)
     */
    public Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayOrganization> getOrganizationById(String organizationId) {
        log.debug("Fetching organization by ID/ERC: {}", organizationId);
        
        // Thử xem có phải ID số không
        try {
            Long id = Long.parseLong(organizationId);
            // Nếu là số, dùng endpoint với ID
            return webClient.get()
                    .uri("/o/c/organizations/{id}", id)
                    .header("Authorization", authHeader)
                    .retrieve()
                    .bodyToMono(String.class)
                    .doOnNext(json -> log.debug("=== RAW Liferay Organization Response for ID {} ===\n{}", id, json))
                    .flatMap(json -> parseResponse(json, vn.edu.ctu.organizations_gateway.dto.liferay.LiferayOrganization.class))
                    .doOnError(e -> log.error("❌ Error fetching organization by ID {}", id, e))
                    .onErrorResume(e -> Mono.empty());
        } catch (NumberFormatException e) {
            // Nếu không phải số, coi như ERC/UUID
            return webClient.get()
                    .uri("/o/c/organizations/by-external-reference-code/{erc}", organizationId)
                    .header("Authorization", authHeader)
                    .retrieve()
                    .bodyToMono(String.class)
                    .doOnNext(json -> log.debug("=== RAW Liferay Organization Response for ERC {} ===\n{}", organizationId, json))
                    .flatMap(json -> parseResponse(json, vn.edu.ctu.organizations_gateway.dto.liferay.LiferayOrganization.class))
                    .doOnError(err -> log.error("❌ Error fetching organization by ERC {}", organizationId, err))
                    .onErrorResume(err -> Mono.empty());
        }
    }

    /**
     * Lấy danh sách Programs cho một Organization theo ID hoặc ERC (hỗ trợ cả hai) với query parameters
     */
    public Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayProgramResponse> getProgramsForOrganization(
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
        
        // Thử xem có phải ID số không
        try {
            Long id = Long.parseLong(organizationId);
            // Nếu là số, dùng trực tiếp endpoint với ID
            return getProgramsByOrgId(id, pageSize, pageNumber, consumer, q, 
                    teachingLanguage, programType, qualificationAwarded, 
                    levelOfQualification, sector, fieldsOfStudy, sort);
        } catch (NumberFormatException e) {
            // Nếu không phải số, coi như ERC/UUID
            // Phải fetch organization trước để lấy ID số, vì Liferay không hỗ trợ programs qua ERC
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
                            return Mono.just(new vn.edu.ctu.organizations_gateway.dto.liferay.LiferayProgramResponse());
                        }
                    });
        }
    }

    /**
     * Lấy programs theo organization ID số với query parameters
     */
    private Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayProgramResponse> getProgramsByOrgId(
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
                    
                    // Thêm pagination parameters
                    if (pageSize != null && pageSize > 0) {
                        uriBuilder.queryParam("pageSize", pageSize);
                    }
                    if (pageNumber != null && pageNumber >= 1) {
                        uriBuilder.queryParam("page", pageNumber);
                    }
                    
                    // Thêm search parameter
                    if (q != null && !q.trim().isEmpty()) {
                        uriBuilder.queryParam("search", q);
                    }
                    
                    // Thêm filter parameters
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
                    
                    // Thêm sort parameter
                    if (sort != null && !sort.trim().isEmpty()) {
                        uriBuilder.queryParam("sort", sort);
                    }
                    
                    return uriBuilder.build(orgId);
                })
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Programs Response for Org ID {} ===\n{}", orgId, json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.organizations_gateway.dto.liferay.LiferayProgramResponse.class))
                .doOnError(e -> log.error("❌ Error fetching programs for org ID {}", orgId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.organizations_gateway.dto.liferay.LiferayProgramResponse()));
    }

    /**
     * Lấy danh sách Addresses cho một Organization
     */
    public Mono<LiferayAddressResponse> getAddressesForOrganization(Long organizationId) {
        if (organizationId == null || organizationId <= 0) {
            return Mono.just(new LiferayAddressResponse()); // Trả về rỗng nếu không có ID
        }
        log.debug("Fetching addresses for organization ID: {}", organizationId);
        return webClient.get()
                .uri("/o/c/organizations/{id}/address", organizationId) // API lấy address theo organization
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Address Response for Org {} ===\n{}", organizationId, json))
                .flatMap(json -> parseResponse(json, LiferayAddressResponse.class))
                .doOnError(e -> log.error("❌ Error fetching addresses for org ID {}", organizationId, e))
                .onErrorResume(e -> Mono.just(new LiferayAddressResponse()));
    }

    /**
     * Lấy danh sách Geolocation cho một Address
     */
    public Mono<LiferayGeolocationResponse> getGeolocationsForAddress(Long addressId) {
        if (addressId == null || addressId <= 0) {
            return Mono.just(new LiferayGeolocationResponse()); // Trả về rỗng nếu không có ID
        }
        log.debug("Fetching geolocations for address ID: {}", addressId);
        // Giả định API endpoint. Liferay có thể không hỗ trợ /geolocations.
        // Đây là một ví dụ dựa trên các dự án trước. 
        // Nếu API này không tồn tại, bạn cần điều chỉnh logic trong TransformService.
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
     * Lấy danh sách Courses cho một Organization theo ID hoặc ERC với query parameters
     */
    public Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayCourseResponse> getCoursesForOrganization(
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
        
        // Thử xem có phải ID số không
        try {
            Long id = Long.parseLong(organizationId);
            // Nếu là số, dùng trực tiếp endpoint với ID
            return getCoursesByOrgId(id, pageSize, pageNumber, consumer, q, 
                    teachingLanguage, modeOfDelivery, level, sort);
        } catch (NumberFormatException e) {
            // Nếu không phải số, coi như ERC/UUID
            // Phải fetch organization trước để lấy ID số
            log.debug("ERC detected, fetching organization first to get numeric ID...");
            return getOrganizationById(organizationId)
                    .flatMap(org -> {
                        if (org != null && org.getId() != null) {
                            log.debug("Found organization ID {} for ERC {}", org.getId(), organizationId);
                            return getCoursesByOrgId(org.getId(), pageSize, pageNumber, consumer, q, 
                                    teachingLanguage, modeOfDelivery, level, sort);
                        } else {
                            log.warn("Organization not found for ERC: {}", organizationId);
                            return Mono.just(new vn.edu.ctu.organizations_gateway.dto.liferay.LiferayCourseResponse());
                        }
                    });
        }
    }

    /**
     * Lấy courses theo organization ID số với query parameters
     */
    private Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayCourseResponse> getCoursesByOrgId(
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
                    
                    // Thêm pagination parameters
                    if (pageSize != null && pageSize > 0) {
                        uriBuilder.queryParam("pageSize", pageSize);
                    }
                    if (pageNumber != null && pageNumber >= 1) {
                        uriBuilder.queryParam("page", pageNumber);
                    }
                    
                    // Thêm search parameter
                    if (q != null && !q.trim().isEmpty()) {
                        uriBuilder.queryParam("search", q);
                    }
                    
                    // Thêm filter parameters
                    if (teachingLanguage != null && !teachingLanguage.trim().isEmpty()) {
                        uriBuilder.queryParam("filter", "teachingLanguage eq '" + teachingLanguage + "'");
                    }
                    if (modeOfDelivery != null && !modeOfDelivery.trim().isEmpty()) {
                        uriBuilder.queryParam("filter", "modesOfDelivery/any(m:m/key eq '" + modeOfDelivery + "')");
                    }
                    if (level != null && !level.trim().isEmpty()) {
                        uriBuilder.queryParam("filter", "level/key eq '" + level + "'");
                    }
                    
                    // Thêm sort parameter
                    if (sort != null && !sort.trim().isEmpty()) {
                        uriBuilder.queryParam("sort", sort);
                    }
                    
                    return uriBuilder.build(orgId);
                })
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Courses Response for Org ID {} ===\n{}", orgId, json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.organizations_gateway.dto.liferay.LiferayCourseResponse.class))
                .doOnError(e -> log.error("❌ Error fetching courses for org ID {}", orgId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.organizations_gateway.dto.liferay.LiferayCourseResponse()));
    }

    /**
     * Lấy danh sách Programs cho một Course
     */
    public Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayProgramResponse> getProgramsForCourse(Long courseId) {
        if (courseId == null || courseId <= 0) {
            return Mono.just(new vn.edu.ctu.organizations_gateway.dto.liferay.LiferayProgramResponse());
        }
        log.debug("Fetching programs for course ID: {}", courseId);
        return webClient.get()
                .uri("/o/c/courses/{id}/program", courseId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Programs Response for Course {} ===\n{}", courseId, json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.organizations_gateway.dto.liferay.LiferayProgramResponse.class))
                .doOnError(e -> log.error("❌ Error fetching programs for course ID {}", courseId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.organizations_gateway.dto.liferay.LiferayProgramResponse()));
    }

    /**
     * Lấy danh sách Coordinators (Persons) cho một Course
     */
    public Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayPersonResponse> getCoordinatorsForCourse(Long courseId) {
        if (courseId == null || courseId <= 0) {
            return Mono.just(new vn.edu.ctu.organizations_gateway.dto.liferay.LiferayPersonResponse());
        }
        log.debug("Fetching coordinators for course ID: {}", courseId);
        return webClient.get()
                .uri("/o/c/courses/{id}/coordinators", courseId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Coordinators Response for Course {} ===\n{}", courseId, json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.organizations_gateway.dto.liferay.LiferayPersonResponse.class))
                .doOnError(e -> log.error("❌ Error fetching coordinators for course ID {}", courseId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.organizations_gateway.dto.liferay.LiferayPersonResponse()));
    }

    /**
     * Lấy thông tin EducationSpecification theo ID (Long)
     */
    public Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayEducationSpecification> getEducationSpecificationById(Long educationSpecificationId) {
        if (educationSpecificationId == null || educationSpecificationId <= 0) {
            return Mono.empty();
        }
        
        return getEducationSpecificationById(String.valueOf(educationSpecificationId));
    }
    
    /**
     * Lấy thông tin EducationSpecification theo ID hoặc ERC
     */
    public Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayEducationSpecification> getEducationSpecificationById(String educationSpecificationId) {
        if (educationSpecificationId == null || educationSpecificationId.trim().isEmpty()) {
            return Mono.empty();
        }
        
        log.debug("Fetching educationSpecification ID/ERC: {}", educationSpecificationId);
        
        // Thử xem có phải ID số không
        try {
            Long id = Long.parseLong(educationSpecificationId);
            // Nếu là số, dùng endpoint với ID
            return webClient.get()
                    .uri("/o/c/educationspecifications/{id}", id)
                    .header("Authorization", authHeader)
                    .retrieve()
                    .bodyToMono(String.class)
                    .doOnNext(json -> log.debug("=== RAW Liferay EducationSpecification Response for ID {} ===\n{}", id, json))
                    .flatMap(json -> parseResponse(json, vn.edu.ctu.organizations_gateway.dto.liferay.LiferayEducationSpecification.class))
                    .doOnError(err -> log.error("❌ Error fetching educationSpecification for ID {}", id, err))
                    .onErrorResume(err -> Mono.empty());
        } catch (NumberFormatException nfe) {
            // Nếu không phải số, coi như ERC
            log.debug("ERC detected, using by-external-reference-code endpoint");
            return webClient.get()
                    .uri("/o/c/educationspecifications/by-external-reference-code/{erc}", educationSpecificationId)
                    .header("Authorization", authHeader)
                    .retrieve()
                    .bodyToMono(String.class)
                    .doOnNext(json -> log.debug("=== RAW Liferay EducationSpecification Response for ERC {} ===\n{}", educationSpecificationId, json))
                    .flatMap(json -> parseResponse(json, vn.edu.ctu.organizations_gateway.dto.liferay.LiferayEducationSpecification.class))
                    .doOnError(err -> log.error("❌ Error fetching educationSpecification for ERC {}", educationSpecificationId, err))
                    .onErrorResume(err -> Mono.empty());
        }
    }

    /**
     * Lấy danh sách Components cho một Organization theo ID hoặc ERC với query parameters
     */
    public Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayComponentResponse> getComponentsForOrganization(
            String organizationId,
            Integer pageSize,
            Integer pageNumber,
            String consumer,
            String q,
            String teachingLanguage,
            String componentType,
            String sort) {
        log.debug("Fetching components for organization ID/ERC: {} with filters", organizationId);
        
        // Thử xem có phải ID số không
        try {
            Long id = Long.parseLong(organizationId);
            // Nếu là số, dùng trực tiếp endpoint với ID
            return getComponentsByOrgId(id, pageSize, pageNumber, consumer, q, 
                    teachingLanguage, componentType, sort);
        } catch (NumberFormatException e) {
            // Nếu không phải số, coi như ERC/UUID
            // Phải fetch organization trước để lấy ID số
            log.debug("ERC detected, fetching organization first to get numeric ID...");
            return getOrganizationById(organizationId)
                    .flatMap(org -> {
                        if (org != null && org.getId() != null) {
                            log.debug("Found organization ID {} for ERC {}", org.getId(), organizationId);
                            return getComponentsByOrgId(org.getId(), pageSize, pageNumber, consumer, q, 
                                    teachingLanguage, componentType, sort);
                        } else {
                            log.warn("Organization not found for ERC: {}", organizationId);
                            return Mono.just(new vn.edu.ctu.organizations_gateway.dto.liferay.LiferayComponentResponse());
                        }
                    });
        }
    }

    /**
     * Lấy components theo organization ID số với query parameters
     */
    private Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayComponentResponse> getComponentsByOrgId(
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
                    
                    // Thêm pagination parameters
                    if (pageSize != null && pageSize > 0) {
                        uriBuilder.queryParam("pageSize", pageSize);
                    }
                    if (pageNumber != null && pageNumber >= 1) {
                        uriBuilder.queryParam("page", pageNumber);
                    }
                    
                    // Thêm search parameter
                    if (q != null && !q.trim().isEmpty()) {
                        uriBuilder.queryParam("search", q);
                    }
                    
                    // Thêm filter parameters
                    if (teachingLanguage != null && !teachingLanguage.trim().isEmpty()) {
                        uriBuilder.queryParam("filter", "teachingLanguage eq '" + teachingLanguage + "'");
                    }
                    if (componentType != null && !componentType.trim().isEmpty()) {
                        uriBuilder.queryParam("filter", "componentType/key eq '" + componentType + "'");
                    }
                    
                    // Thêm sort parameter
                    if (sort != null && !sort.trim().isEmpty()) {
                        uriBuilder.queryParam("sort", sort);
                    }
                    
                    return uriBuilder.build(orgId);
                })
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Components Response for Org ID {} ===\n{}", orgId, json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.organizations_gateway.dto.liferay.LiferayComponentResponse.class))
                .doOnError(e -> log.error("❌ Error fetching components for org ID {}", orgId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.organizations_gateway.dto.liferay.LiferayComponentResponse()));
    }

    /**
     * Lấy danh sách Offerings cho một Organization theo ID hoặc ERC với query parameters
     */
    public Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayOfferingResponse> getOfferingsForOrganization(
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
        
        // Thử xem có phải ID số không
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
                            return Mono.just(new vn.edu.ctu.organizations_gateway.dto.liferay.LiferayOfferingResponse());
                        }
                    });
        }
    }

    /**
     * Lấy chi tiết đầy đủ của một offering theo ID
     */
    public Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayOffering> getOfferingById(Long offeringId) {
        log.debug("Fetching offering details for ID: {}", offeringId);
        
        return webClient.get()
                .uri("/o/c/offerings/{id}", offeringId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(vn.edu.ctu.organizations_gateway.dto.liferay.LiferayOffering.class)
                .doOnNext(offering -> log.debug("✅ Retrieved offering: {}", offering.getName()))
                .doOnError(err -> log.error("❌ Failed to fetch offering {}: {}", offeringId, err.getMessage()));
    }

    /**
     * Lấy offerings theo organization ID số với query parameters
     */
    private Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayOfferingResponse> getOfferingsByOrgId(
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
                    // Tạm thời comment offeringType filter để test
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
                .flatMap(json -> parseResponse(json, vn.edu.ctu.organizations_gateway.dto.liferay.LiferayOfferingResponse.class))
                .doOnError(e -> log.error("❌ Error fetching offerings for org ID {}", orgId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.organizations_gateway.dto.liferay.LiferayOfferingResponse()));
    }

    /**
     * Lấy Price Information cho một Offering
     */
    public Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayCostResponse> getPriceInformationForOffering(Long offeringId) {
        if (offeringId == null || offeringId <= 0) {
            return Mono.just(new vn.edu.ctu.organizations_gateway.dto.liferay.LiferayCostResponse());
        }
        log.debug("Fetching price information for offering ID: {}", offeringId);
        return webClient.get()
                .uri("/o/c/offerings/{id}/priceInformation", offeringId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Price Information Response for Offering {} ===\n{}", offeringId, json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.organizations_gateway.dto.liferay.LiferayCostResponse.class))
                .doOnError(e -> log.error("❌ Error fetching price information for offering ID {}", offeringId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.organizations_gateway.dto.liferay.LiferayCostResponse()));
    }

    /**
     * Lấy Program Offering theo ID
     */
    public Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayProgramOffering> getProgramOfferingById(Long programOfferingId) {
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
                .flatMap(json -> parseResponse(json, vn.edu.ctu.organizations_gateway.dto.liferay.LiferayProgramOffering.class))
                .doOnError(e -> log.error("❌ Error fetching program offering for ID {}", programOfferingId, e))
                .onErrorResume(e -> Mono.empty());
    }

    /**
     * Lấy danh sách Groups cho một Organization theo ID hoặc ERC với query parameters
     */
    public Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayGroupResponse> getGroupsForOrganization(
            String organizationId,
            Integer pageSize,
            Integer pageNumber,
            String consumer,
            String q,
            String groupType,
            String sort) {
        log.debug("Fetching groups for organization ID/ERC: {} with filters", organizationId);
        
        // Thử xem có phải ID số không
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
                            return Mono.just(new vn.edu.ctu.organizations_gateway.dto.liferay.LiferayGroupResponse());
                        }
                    });
        }
    }

    /**
     * Lấy groups theo organization ID số với query parameters
     */
    private Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayGroupResponse> getGroupsByOrgId(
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
                .flatMap(json -> parseResponse(json, vn.edu.ctu.organizations_gateway.dto.liferay.LiferayGroupResponse.class))
                .doOnError(e -> log.error("❌ Error fetching groups for org ID {}", orgId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.organizations_gateway.dto.liferay.LiferayGroupResponse()));
    }

    /**
     * Lấy danh sách EducationSpecifications cho một Organization theo ID hoặc ERC với query parameters
     */
    public Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayEducationSpecificationResponse> getEducationSpecificationsForOrganization(
            String organizationId,
            Integer pageSize,
            Integer pageNumber,
            String consumer,
            String q,
            String educationSpecificationType,
            String sort) {
        log.debug("Fetching education specifications for organization ID/ERC: {} with filters", organizationId);
        
        // Thử xem có phải ID số không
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
                            return Mono.just(new vn.edu.ctu.organizations_gateway.dto.liferay.LiferayEducationSpecificationResponse());
                        }
                    });
        }
    }

    /**
     * Lấy education specifications theo organization ID số với query parameters
     */
    private Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayEducationSpecificationResponse> getEducationSpecificationsByOrgId(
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
                .flatMap(json -> parseResponse(json, vn.edu.ctu.organizations_gateway.dto.liferay.LiferayEducationSpecificationResponse.class))
                .doOnError(e -> log.error("❌ Error fetching education specifications for org ID {}", orgId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.organizations_gateway.dto.liferay.LiferayEducationSpecificationResponse()));
    }

    /**
     * Lấy ComponentOffering theo ID
     */
    public Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayComponentOffering> getComponentOfferingById(Long componentOfferingId) {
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
                .flatMap(json -> parseResponse(json, vn.edu.ctu.organizations_gateway.dto.liferay.LiferayComponentOffering.class))
                .doOnError(e -> log.error("❌ Error fetching component offering for ID {}", componentOfferingId, e))
                .onErrorResume(e -> Mono.empty());
    }

    /**
     * Lấy danh sách Rooms cho một ComponentOffering
     */
    public Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayRoomResponse> getRoomsForComponentOffering(Long componentOfferingId) {
        if (componentOfferingId == null || componentOfferingId <= 0) {
            return Mono.just(new vn.edu.ctu.organizations_gateway.dto.liferay.LiferayRoomResponse());
        }
        log.debug("Fetching rooms for component offering ID: {}", componentOfferingId);
        return webClient.get()
                .uri("/o/c/componentofferings/{id}/room", componentOfferingId)
                .header("Authorization", authHeader)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(json -> log.debug("=== RAW Liferay Rooms Response for ComponentOffering {} ===\n{}", componentOfferingId, json))
                .flatMap(json -> parseResponse(json, vn.edu.ctu.organizations_gateway.dto.liferay.LiferayRoomResponse.class))
                .doOnError(e -> log.error("❌ Error fetching rooms for component offering ID {}", componentOfferingId, e))
                .onErrorResume(e -> Mono.just(new vn.edu.ctu.organizations_gateway.dto.liferay.LiferayRoomResponse()));
    }

    /**
     * Lấy Geolocation theo ID
     */
    public Mono<vn.edu.ctu.organizations_gateway.dto.liferay.LiferayGeolocation> getGeolocationById(Long geolocationId) {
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
                .flatMap(json -> parseResponse(json, vn.edu.ctu.organizations_gateway.dto.liferay.LiferayGeolocation.class))
                .doOnError(e -> log.error("❌ Error fetching geolocation for ID {}", geolocationId, e))
                .onErrorResume(e -> Mono.empty());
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