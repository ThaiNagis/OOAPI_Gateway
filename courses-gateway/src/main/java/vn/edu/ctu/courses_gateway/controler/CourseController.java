package vn.edu.ctu.courses_gateway.controler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import vn.edu.ctu.courses_gateway.dto.ooapi.OOAPICourse;
import vn.edu.ctu.courses_gateway.dto.ooapi.OOAPICourseResponse;
import vn.edu.ctu.courses_gateway.dto.ooapi.OOAPIComponentResponse;
import vn.edu.ctu.courses_gateway.dto.ooapi.OOAPIOfferingResponse;
import vn.edu.ctu.courses_gateway.service.CourseTransformService;
import vn.edu.ctu.courses_gateway.service.ComponentTransformService;
import vn.edu.ctu.courses_gateway.service.OfferingTransformService;

@Slf4j
@RestController
@RequestMapping("/api/ooapi")
@RequiredArgsConstructor
public class CourseController {

    private final CourseTransformService courseTransformService;
    private final ComponentTransformService componentTransformService;
    private final OfferingTransformService offeringTransformService;

    /**
     * GET http://localhost:9096/api/ooapi/courses
     * Query parameters: primaryCode, pageSize, pageNumber, consumer, q, teachingLanguage, level, modeOfDelivery, sort
     */
    @GetMapping("/courses")
    public Mono<OOAPICourseResponse> getCourses(
            @RequestParam(name = "primaryCode", required = false) String primaryCode,
            @RequestParam(name = "pageNumber", defaultValue = "1") Integer pageNumber,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(name = "consumer", required = false) String consumer,
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "teachingLanguage", required = false) String teachingLanguage,
            @RequestParam(name = "level", required = false) String level,
            @RequestParam(name = "modeOfDelivery", required = false) String modeOfDelivery,
            @RequestParam(name = "sort", required = false) String sort) {
        
        log.info("=== Received GET request for /api/ooapi/courses - primaryCode: {}, pageNumber: {}, pageSize: {}, consumer: {}, q: {}, teachingLanguage: {}, level: {}, modeOfDelivery: {}, sort: {} ===", 
                primaryCode, pageNumber, pageSize, consumer, q, teachingLanguage, level, modeOfDelivery, sort);
        
        return courseTransformService.transformCoursesToOOAPI(pageNumber, pageSize, primaryCode, consumer, q, teachingLanguage, level, modeOfDelivery, sort)
                .doOnSuccess(response -> log.info("✅ Successfully transformed and returned {} courses.", 
                        response.getItems() != null ? response.getItems().size() : 0));
    }

    /**
     * GET http://localhost:9096/api/ooapi/courses/{courseId}
     */
    @GetMapping("/courses/{courseId}")
    public Mono<OOAPICourse> getCourseById(@PathVariable("courseId") String courseId) {
        log.info("=== Received GET request for /api/ooapi/courses/{} ===", courseId);
        
        // Try to parse as numeric ID first
        try {
            Long numericId = Long.parseLong(courseId);
            log.info("Detected numeric ID: {}, fetching by ID", numericId);
            return courseTransformService.transformCourseById(numericId)
                    .switchIfEmpty(Mono.defer(() -> {
                        log.warn("Course {} not found", numericId);
                        return Mono.error(new org.springframework.web.server.ResponseStatusException(
                                org.springframework.http.HttpStatus.NOT_FOUND));
                    }));
        } catch (NumberFormatException e) {
            // Not a number, treat as courseId (ERC)
            log.info("Detected courseId (ERC): {}, fetching by ERC", courseId);
            return courseTransformService.transformCourseByERC(courseId)
                    .switchIfEmpty(Mono.defer(() -> {
                        log.warn("Course with ERC {} not found", courseId);
                        return Mono.error(new org.springframework.web.server.ResponseStatusException(
                                org.springframework.http.HttpStatus.NOT_FOUND));
                    }));
        }
    }

    /**
     * GET http://localhost:9096/api/ooapi/courses/{courseId}/components
     * Query parameters: pageSize, pageNumber, consumer, q, teachingLanguage, componentType, sort
     */
    @GetMapping("/courses/{courseId}/components")
    public Mono<OOAPIComponentResponse> getCourseComponents(
            @PathVariable("courseId") String courseId,
            @RequestParam(name = "pageNumber", defaultValue = "1") Integer pageNumber,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(name = "consumer", required = false) String consumer,
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "teachingLanguage", required = false) String teachingLanguage,
            @RequestParam(name = "componentType", required = false) String componentType,
            @RequestParam(name = "sort", required = false) String sort) {
        
        log.info("=== Received GET request for /api/ooapi/courses/{}/components - pageNumber: {}, pageSize: {}, consumer: {}, q: {}, teachingLanguage: {}, componentType: {}, sort: {} ===", 
                courseId, pageNumber, pageSize, consumer, q, teachingLanguage, componentType, sort);
        
        // Try to parse as numeric ID first
        try {
            Long numericId = Long.parseLong(courseId);
            log.info("Detected numeric ID: {}, fetching components by course ID", numericId);
            return componentTransformService.transformComponentsResponse(
                    courseTransformService.getLiferayApiService().getCourseComponents(numericId, pageNumber, pageSize, consumer, q, teachingLanguage, componentType, sort),
                    pageNumber,
                    teachingLanguage,
                    componentType)
                    .doOnSuccess(response -> log.info("✅ Successfully transformed and returned {} components.", 
                            response.getItems() != null ? response.getItems().size() : 0));
        } catch (NumberFormatException e) {
            // Not a number, treat as courseId (ERC)
            log.info("Detected courseId (ERC): {}, fetching components by course ERC", courseId);
            return componentTransformService.transformComponentsResponse(
                    courseTransformService.getLiferayApiService().getCourseComponentsByERC(courseId, pageNumber, pageSize, consumer, q, teachingLanguage, componentType, sort),
                    pageNumber,
                    teachingLanguage,
                    componentType)
                    .doOnSuccess(response -> log.info("✅ Successfully transformed and returned {} components.", 
                            response.getItems() != null ? response.getItems().size() : 0));
        }
    }

    /**
     * GET http://localhost:9096/api/ooapi/courses/{courseId}/offerings
     * Query parameters: pageSize, pageNumber, consumer, q, teachingLanguage, modeOfDelivery, resultExpected, since, until, sort
     */
    @GetMapping("/courses/{courseId}/offerings")
    public Mono<OOAPIOfferingResponse> getCourseOfferings(
            @PathVariable("courseId") String courseId,
            @RequestParam(name = "pageNumber", defaultValue = "1") Integer pageNumber,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(name = "consumer", required = false) String consumer,
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "teachingLanguage", required = false) String teachingLanguage,
            @RequestParam(name = "modeOfDelivery", required = false) String modeOfDelivery,
            @RequestParam(name = "resultExpected", required = false) Boolean resultExpected,
            @RequestParam(name = "since", required = false) String since,
            @RequestParam(name = "until", required = false) String until,
            @RequestParam(name = "sort", required = false) String sort) {
        
        log.info("=== Received GET request for /api/ooapi/courses/{}/offerings - pageNumber: {}, pageSize: {}, consumer: {}, q: {}, teachingLanguage: {}, modeOfDelivery: {}, resultExpected: {}, since: {}, until: {}, sort: {} ===", 
                courseId, pageNumber, pageSize, consumer, q, teachingLanguage, modeOfDelivery, resultExpected, since, until, sort);
        
        // Try to parse as numeric ID first
        try {
            Long numericId = Long.parseLong(courseId);
            log.info("Detected numeric ID: {}, fetching offerings by course ID", numericId);
            return offeringTransformService.transformOfferingsResponse(
                    courseTransformService.getLiferayApiService().getCourseOfferings(numericId, pageNumber, pageSize, consumer, q, teachingLanguage, modeOfDelivery, resultExpected, since, until, sort),
                    pageNumber,
                    teachingLanguage,
                    modeOfDelivery,
                    resultExpected,
                    since,
                    until)
                    .doOnSuccess(response -> log.info("✅ Successfully transformed and returned {} offerings.", 
                            response.getItems() != null ? response.getItems().size() : 0));
        } catch (NumberFormatException e) {
            // Not a number, treat as courseId (ERC) - need to lookup course ID first
            log.info("Detected courseId (ERC): {}, fetching course first to get numeric ID", courseId);
            return courseTransformService.getLiferayApiService()
                    .getCourseByExternalReferenceCode(courseId)
                    .flatMap(course -> {
                        if (course.getId() == null) {
                            log.error("Course with ERC {} has no numeric ID", courseId);
                            return Mono.error(new org.springframework.web.server.ResponseStatusException(
                                    org.springframework.http.HttpStatus.NOT_FOUND, "Course not found"));
                        }
                        return offeringTransformService.transformOfferingsResponse(
                                courseTransformService.getLiferayApiService().getCourseOfferings(course.getId(), pageNumber, pageSize, consumer, q, teachingLanguage, modeOfDelivery, resultExpected, since, until, sort),
                                pageNumber,
                                teachingLanguage,
                                modeOfDelivery,
                                resultExpected,
                                since,
                                until);
                    })
                    .doOnSuccess(response -> log.info("✅ Successfully transformed and returned {} offerings.", 
                            response.getItems() != null ? response.getItems().size() : 0));
        }
    }
}
