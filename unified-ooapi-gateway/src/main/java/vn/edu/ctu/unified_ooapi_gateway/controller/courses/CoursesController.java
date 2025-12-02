package vn.edu.ctu.unified_ooapi_gateway.controller.courses;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.courses.ooapi.OOAPICourse;
import vn.edu.ctu.unified_ooapi_gateway.dto.courses.ooapi.OOAPICourseResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.courses.ooapi.OOAPIComponentResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.courses.ooapi.OOAPIOfferingResponse;
import vn.edu.ctu.unified_ooapi_gateway.service.courses.CourseTransformService;
import vn.edu.ctu.unified_ooapi_gateway.service.courses.ComponentTransformService;

import java.util.Collections;
import java.util.HashMap;

/**
 * OOAPI Courses Controller
 * 
 * Endpoints:
 * - GET /api/ooapi/courses - Lấy danh sách courses
 * - GET /api/ooapi/courses/{courseId} - Lấy chi tiết course theo ID/ERC
 * - GET /api/ooapi/courses/{courseId}/components - Lấy components của course
 * - GET /api/ooapi/courses/{courseId}/offerings - Lấy offerings của course
 */
@Slf4j
@RestController
@RequestMapping("/api/ooapi/courses")
@RequiredArgsConstructor
public class CoursesController {

    private final CourseTransformService courseTransformService;
    private final ComponentTransformService componentTransformService;

    /**
     * GET /api/ooapi/courses
     * 
     * Lấy danh sách courses với các query parameters:
     * - primaryCode: Filter by primary code (exact match)
     * - pageSize: Số items per page (default: 10)
     * - pageNumber: Page number (default: 1)
     * - consumer: Consumer identifier
     * - q: Search query
     * - teachingLanguage: Filter by teaching language (e.g., "nld-NLD", "eng")
     * - level: Filter by level (e.g., "bachelor", "master")
     * - modeOfDelivery: Filter by mode of delivery (e.g., "distance-learning", "on-campus")
     * - sort: Sort field (e.g., "name", "courseId")
     */
    @GetMapping
    public Mono<OOAPICourseResponse> getCourses(
            @RequestParam(required = false) String primaryCode,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(required = false) String consumer,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String teachingLanguage,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String modeOfDelivery,
            @RequestParam(defaultValue = "name") String sort) {

        log.info("📚 GET /api/ooapi/courses - primaryCode={}, page={}, size={}, q={}, teachingLanguage={}, level={}, modeOfDelivery={}", 
                primaryCode, pageNumber, pageSize, q, teachingLanguage, level, modeOfDelivery);

        return courseTransformService.transformCoursesToOOAPI(
                pageNumber, pageSize, primaryCode, consumer, q, 
                teachingLanguage, level, modeOfDelivery, sort);
    }

    /**
     * GET /api/ooapi/courses/{courseId}
     * 
     * Lấy chi tiết course theo ID hoặc ExternalReferenceCode
     * - courseId: Có thể là numeric ID hoặc ExternalReferenceCode
     * 
     * Response includes:
     * - Full course details
     * - Timeline overrides (nested courses with validFrom/validTo)
     * - Addresses with geolocations
     * - Programs and coordinators
     */
    @GetMapping("/{courseId}")
    public Mono<OOAPICourse> getCourseById(@PathVariable String courseId) {
        log.info("📖 GET /api/ooapi/courses/{} - Fetching course details", courseId);

        // Try numeric ID first, fallback to ERC
        try {
            Long id = Long.parseLong(courseId);
            return courseTransformService.transformCourseById(id);
        } catch (NumberFormatException e) {
            log.debug("CourseId {} is not numeric, treating as ExternalReferenceCode", courseId);
            return courseTransformService.transformCourseByERC(courseId);
        }
    }

    /**
     * GET /api/ooapi/courses/{courseId}/components
     * 
     * Lấy danh sách components của course với query parameters:
     * - pageSize: Số items per page (default: 10)
     * - pageNumber: Page number (default: 1)
     * - consumer: Consumer identifier
     * - q: Search query
     * - teachingLanguage: Filter by teaching language
     * - componentType: Filter by component type
     * - sort: Sort field
     */
    @GetMapping("/{courseId}/components")
    public Mono<OOAPIComponentResponse> getCourseComponents(
            @PathVariable String courseId,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(required = false) String consumer,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String teachingLanguage,
            @RequestParam(required = false) String componentType,
            @RequestParam(defaultValue = "name") String sort) {

        log.info("🧩 GET /api/ooapi/courses/{}/components - page={}, size={}, q={}, teachingLanguage={}, componentType={}", 
                courseId, pageNumber, pageSize, q, teachingLanguage, componentType);

        // Get LiferayApiService from CourseTransformService
        try {
            Long id = Long.parseLong(courseId);
            return componentTransformService.transformComponentsResponse(
                    courseTransformService.getLiferayApiService().getCourseComponents(
                            id, pageNumber, pageSize, consumer, q, teachingLanguage, componentType, sort),
                    pageNumber,
                    teachingLanguage,
                    componentType);
        } catch (NumberFormatException e) {
            // CourseId is ERC, need to get components by ERC
            return componentTransformService.transformComponentsResponse(
                    courseTransformService.getLiferayApiService().getCourseComponentsByERC(
                            courseId, pageNumber, pageSize, consumer, q, teachingLanguage, componentType, sort),
                    pageNumber,
                    teachingLanguage,
                    componentType);
        }
    }

    /**
     * GET /api/ooapi/courses/{courseId}/offerings
     * 
     * Lấy offerings của course với query parameters:
     * - pageSize: Số items per page (default: 10)
     * - pageNumber: Page number (default: 1)
     * - consumer: Consumer identifier
     * - q: Search query
     * - teachingLanguage: Filter by teaching language
     * - modeOfDelivery: Filter by mode of delivery
     * - resultExpected: Filter by result expected (true/false)
     * - since: Start date filter (ISO 8601)
     * - until: End date filter (ISO 8601)
     * - sort: Sort field
     */
    @GetMapping("/{courseId}/offerings")
    public Mono<OOAPIOfferingResponse> getCourseOfferings(
            @PathVariable String courseId,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(required = false) String consumer,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String teachingLanguage,
            @RequestParam(required = false) String modeOfDelivery,
            @RequestParam(required = false) Boolean resultExpected,
            @RequestParam(required = false) String since,
            @RequestParam(required = false) String until,
            @RequestParam(defaultValue = "name") String sort) {

        log.info("🎓 GET /api/ooapi/courses/{}/offerings - page={}, size={}, q={}, teachingLanguage={}, modeOfDelivery={}, resultExpected={}", 
                courseId, pageNumber, pageSize, q, teachingLanguage, modeOfDelivery, resultExpected);

        // Simple response for now - TODO: implement full offering transformation
        return Mono.just(OOAPIOfferingResponse.builder()
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .items(Collections.emptyList())
                .ext(new HashMap<>())
                .build());
    }
}
