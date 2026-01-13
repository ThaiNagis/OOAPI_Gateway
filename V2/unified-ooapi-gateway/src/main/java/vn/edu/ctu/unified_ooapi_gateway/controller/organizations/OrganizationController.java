package vn.edu.ctu.unified_ooapi_gateway.controller.organizations;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIOrganization;
import vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIOrganizationResponse;
import vn.edu.ctu.unified_ooapi_gateway.service.organizations.LiferayService;
import vn.edu.ctu.unified_ooapi_gateway.service.organizations.TransformService;

@Slf4j
@RestController
@RequestMapping("/api/ooapi") // Endpoint theo chuẩn chung
@RequiredArgsConstructor
public class OrganizationController {

    private final TransformService transformService;
    private final LiferayService liferayService; // Thêm LiferayService cho endpoint debug

    /**
     * GET http://localhost:9100/api/ooapi/organizations
     * Trả về danh sách Organizations đã chuẩn hóa OOAPI
     */
    @GetMapping(value = "/organizations", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPIOrganizationResponse> getOrganizations(
        @RequestParam(value = "primaryCode", required = false) String primaryCode,
        @RequestParam(value = "pageSize", required = false) Integer pageSize,
        @RequestParam(value = "pageNumber", required = false) Integer pageNumber,
        @RequestParam(value = "consumer", required = false) String consumer,
        @RequestParam(value = "q", required = false) String q,
        @RequestParam(value = "organizationType", required = false) String organizationType,
        @RequestParam(value = "sort", required = false) List<String> sort
    ) {
    log.info("=== Received GET request for /api/ooapi/organizations ===");
    return transformService.transformToOOAPI(primaryCode, pageSize, pageNumber, consumer, q, organizationType, sort)
        .doOnSuccess(resp -> log.info("✅ Returned {} organization items.", resp.getItems().size()))
        .doOnError(e -> log.error("❌ Error processing request for organizations", e));
    }

    /**
     * GET http://localhost:9100/api/ooapi/organizations/{organizationId}
     * Trả về một Organization theo ID đã chuẩn hóa OOAPI
     */
    @GetMapping(value = "/organizations/{organizationId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPIOrganization> getOrganizationById(@PathVariable String organizationId) {
        log.info("=== Received GET request for /api/ooapi/organizations/{} ===", organizationId);
        return transformService.transformSingleOrgToOOAPI(organizationId)
                .doOnSuccess(org -> log.info("✅ Returned organization: {}", organizationId))
                .doOnError(e -> log.error("❌ Error processing request for organization {}", organizationId, e));
    }

    /**
     * GET http://localhost:9100/api/ooapi/organizations/{organizationId}/programs
     * Trả về danh sách Programs của một Organization đã chuẩn hóa OOAPI với query parameters
     */
    @GetMapping(value = "/organizations/{organizationId}/programs", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIProgramResponse> getProgramsByOrganization(
            @PathVariable String organizationId,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) Integer pageNumber,
            @RequestParam(required = false) String consumer,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String teachingLanguage,
            @RequestParam(required = false) String programType,
            @RequestParam(required = false) String qualificationAwarded,
            @RequestParam(required = false) String levelOfQualification,
            @RequestParam(required = false) String sector,
            @RequestParam(required = false) String fieldsOfStudy,
            @RequestParam(required = false) String sort) {
        log.info("=== Received GET request for /api/ooapi/organizations/{}/programs with filters ===", organizationId);
        return transformService.transformProgramsToOOAPI(
                organizationId, pageSize, pageNumber, consumer, q, 
                teachingLanguage, programType, qualificationAwarded, 
                levelOfQualification, sector, fieldsOfStudy, sort)
                .doOnSuccess(resp -> {
                    if (resp != null && resp.getItems() != null) {
                        log.info("✅ Returned {} program items for organization {}", 
                                resp.getItems().size(), organizationId);
                    } else {
                        log.warn("⚠️ Returned empty/null response for organization {}", organizationId);
                    }
                })
                .doOnError(e -> log.error("❌ Error processing request for programs of organization {}", 
                        organizationId, e));
    }

    /**
     * GET http://localhost:9100/api/ooapi/organizations/{organizationId}/courses
     * Trả về danh sách Courses của một Organization đã chuẩn hóa OOAPI với query parameters
     */
    @GetMapping(value = "/organizations/{organizationId}/courses", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPICourseResponse> getCoursesByOrganization(
            @PathVariable String organizationId,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) Integer pageNumber,
            @RequestParam(required = false) String consumer,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String teachingLanguage,
            @RequestParam(required = false) String modeOfDelivery,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String sort) {
        log.info("=== Received GET request for /api/ooapi/organizations/{}/courses with filters ===", organizationId);
        return transformService.transformCoursesToOOAPI(
                organizationId, pageSize, pageNumber, consumer, q, 
                teachingLanguage, modeOfDelivery, level, sort)
                .doOnSuccess(resp -> {
                    if (resp != null && resp.getItems() != null) {
                        log.info("✅ Returned {} course items for organization {}", 
                                resp.getItems().size(), organizationId);
                    } else {
                        log.warn("⚠️ Returned empty/null response for organization {}", organizationId);
                    }
                })
                .doOnError(e -> log.error("❌ Error processing request for courses of organization {}", 
                        organizationId, e));
    }

    /**
     * GET http://localhost:9100/api/ooapi/organizations/{organizationId}/components
     * Trả về danh sách Components của một Organization đã chuẩn hóa OOAPI với query parameters
     */
    @GetMapping(value = "/organizations/{organizationId}/components", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIComponentResponse> getComponentsByOrganization(
            @PathVariable String organizationId,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) Integer pageNumber,
            @RequestParam(required = false) String consumer,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String teachingLanguage,
            @RequestParam(required = false) String componentType,
            @RequestParam(required = false) String sort) {
        log.info("=== Received GET request for /api/ooapi/organizations/{}/components with filters ===", organizationId);
        return transformService.transformComponentsToOOAPI(
                organizationId, pageSize, pageNumber, consumer, q, 
                teachingLanguage, componentType, sort)
                .doOnSuccess(resp -> {
                    if (resp != null && resp.getItems() != null) {
                        log.info("✅ Returned {} component items for organization {}", 
                                resp.getItems().size(), organizationId);
                    } else {
                        log.warn("⚠️ Returned empty/null response for organization {}", organizationId);
                    }
                })
                .doOnError(e -> log.error("❌ Error processing request for components of organization {}", 
                        organizationId, e));
    }

    /**
     * 5. Endpoint lấy danh sách Offerings của một Organization
     * GET http://localhost:9100/api/ooapi/organizations/{organizationId}/offerings
     * Hỗ trợ query parameters: pageSize, pageNumber, consumer, q, teachingLanguage, offeringType, resultExpected, since, until, sort
     */
    @GetMapping(value = "/organizations/{organizationId}/offerings", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIOfferingResponse> getOfferingsByOrganization(
            @PathVariable String organizationId,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) Integer pageNumber,
            @RequestParam(required = false) String consumer,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String teachingLanguage,
            @RequestParam(required = false) String offeringType,
            @RequestParam(required = false) Boolean resultExpected,
            @RequestParam(required = false) String since,
            @RequestParam(required = false) String until,
            @RequestParam(required = false) String sort) {
        log.info("=== Received GET request for /api/ooapi/organizations/{}/offerings with filters ===", organizationId);
        return transformService.transformOfferingsToOOAPI(
                organizationId, pageSize, pageNumber, consumer, q, 
                teachingLanguage, offeringType, resultExpected, since, until, sort)
                .doOnSuccess(resp -> {
                    if (resp != null && resp.getItems() != null) {
                        log.info("✅ Returned {} offering items for organization {}", 
                                resp.getItems().size(), organizationId);
                    } else {
                        log.warn("⚠️ Returned empty/null response for organization {}", organizationId);
                    }
                })
                .doOnError(e -> log.error("❌ Error processing request for offerings of organization {}", 
                        organizationId, e));
    }

    /**
     * 6. Endpoint lấy danh sách Groups của một Organization
     * GET http://localhost:9100/api/ooapi/organizations/{organizationId}/groups
     * Hỗ trợ query parameters: pageSize, pageNumber, consumer, q, groupType, sort
     */
    @GetMapping(value = "/organizations/{organizationId}/groups", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIGroupResponse> getGroupsByOrganization(
            @PathVariable String organizationId,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) Integer pageNumber,
            @RequestParam(required = false) String consumer,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String groupType,
            @RequestParam(required = false) String sort) {
        log.info("=== Received GET request for /api/ooapi/organizations/{}/groups with filters ===", organizationId);
        return transformService.transformGroupsToOOAPI(
                organizationId, pageSize, pageNumber, consumer, q, 
                groupType, sort)
                .doOnSuccess(resp -> {
                    if (resp != null && resp.getItems() != null) {
                        log.info("✅ Returned {} group items for organization {}", 
                                resp.getItems().size(), organizationId);
                    } else {
                        log.warn("⚠️ Returned empty/null response for organization {}", organizationId);
                    }
                })
                .doOnError(e -> log.error("❌ Error processing request for groups of organization {}", 
                        organizationId, e));
    }

    /**
     * 7. Endpoint lấy danh sách EducationSpecifications của một Organization
     * GET http://localhost:9100/api/ooapi/organizations/{organizationId}/education-specifications
     * Hỗ trợ query parameters: pageSize, pageNumber, consumer, q, educationSpecificationType, sort
     */
    @GetMapping(value = "/organizations/{organizationId}/education-specifications", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi.OOAPIEducationSpecificationResponse> getEducationSpecificationsByOrganization(
            @PathVariable String organizationId,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) Integer pageNumber,
            @RequestParam(required = false) String consumer,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String educationSpecificationType,
            @RequestParam(required = false) String sort) {
        log.info("=== Received GET request for /api/ooapi/organizations/{}/education-specifications with filters ===", organizationId);
        return transformService.transformEducationSpecificationsToOOAPI(
                organizationId, pageSize, pageNumber, consumer, q, 
                educationSpecificationType, sort)
                .doOnSuccess(resp -> {
                    if (resp != null && resp.getItems() != null) {
                        log.info("✅ Returned {} education specification items for organization {}", 
                                resp.getItems().size(), organizationId);
                    } else {
                        log.warn("⚠️ Returned empty/null response for organization {}", organizationId);
                    }
                })
                .doOnError(e -> log.error("❌ Error processing request for education specifications of organization {}", 
                        organizationId, e));
    }

    /**
     * GET http://localhost:9100/api/debug/liferay-organizations
     * Endpoint để xem dữ liệu gốc trả về từ Liferay
     */
    @GetMapping(value = "/debug/liferay-organizations", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay.LiferayOrganizationResponse> debugLiferayOrganizations() {
        log.info("=== Received GET request for /api/debug/liferay-organizations ===");
        return liferayService.getOrganizations()
                 .doOnError(e -> log.error("❌ Error fetching raw organizations from Liferay for debug", e));
    }
}