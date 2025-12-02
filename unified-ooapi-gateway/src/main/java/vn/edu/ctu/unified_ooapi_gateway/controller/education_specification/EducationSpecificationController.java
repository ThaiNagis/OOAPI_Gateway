package vn.edu.ctu.unified_ooapi_gateway.controller.education_specification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.ooapi.OOAPIEducationSpecificationResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.ooapi.OOAPIEducationSpecification;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.ooapi.OOAPICourseResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.ooapi.OOAPIProgramResponse;
import vn.edu.ctu.unified_ooapi_gateway.service.education_specification.TransformService;
import vn.edu.ctu.unified_ooapi_gateway.service.education_specification.CourseTransformService;
import vn.edu.ctu.unified_ooapi_gateway.service.education_specification.ProgramTransformService;

@Slf4j
@RestController
@RequestMapping("/api/ooapi")
@RequiredArgsConstructor
public class EducationSpecificationController {

    private final TransformService transformService;
    private final CourseTransformService courseTransformService;
    private final ProgramTransformService programTransformService;

    /**
     * GET http://localhost:9092/api/ooapi/educationspecifications
     * Supports query parameters: pageSize, pageNumber, consumer, q, educationSpecificationType, primaryCode, sort
     */
    @GetMapping("/educationspecifications")
    public Mono<OOAPIEducationSpecificationResponse> getEducationSpecifications(
            @org.springframework.web.bind.annotation.RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @org.springframework.web.bind.annotation.RequestParam(required = false, defaultValue = "1") Integer pageNumber,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String consumer,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String q,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String educationSpecificationType,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String primaryCode,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String[] sort) {
        log.info("=== Received GET request for /api/ooapi/educationspecifications ===");
        log.info("Parameters - pageSize: {}, pageNumber: {}, consumer: {}, q: {}, educationSpecificationType: {}, primaryCode: {}, sort: {}",
                pageSize, pageNumber, consumer, q, educationSpecificationType, primaryCode, sort != null ? String.join(",", sort) : null);
        return transformService.transformToOOAPI(pageSize, pageNumber, consumer, q, educationSpecificationType, primaryCode, sort)
                .doOnSuccess(response -> log.info("✅ Successfully transformed and returned {} items.", response.getItems().size()));
    }

    @GetMapping("/educationspecifications/{id}")
    public Mono<OOAPIEducationSpecification> getEducationSpecificationById(@org.springframework.web.bind.annotation.PathVariable("id") String id) {
        log.info("=== Received GET request for /api/ooapi/educationspecifications/{} ===", id);
        
        // Try to parse as numeric ID first
        try {
            Long numericId = Long.parseLong(id);
            log.info("Detected numeric ID: {}, fetching by ID", numericId);
            return transformService.transformEducationSpecificationByIdWithTimeline(numericId)
                    .switchIfEmpty(Mono.defer(() -> {
                        log.warn("Education specification {} not found", numericId);
                        return Mono.error(new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
                    }));
        } catch (NumberFormatException e) {
            // Not a number, treat as educationSpecificationId (ERC)
            log.info("Detected educationSpecificationId (ERC): {}, fetching by ERC", id);
            return transformService.transformEducationSpecificationByERC(id)
                    .switchIfEmpty(Mono.defer(() -> {
                        log.warn("Education specification with ERC {} not found", id);
                        return Mono.error(new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
                    }));
        }
    }

    /**
     * GET http://localhost:9092/api/ooapi/education-specifications/{educationSpecificationId}
     * Returns a single education specification by externalReferenceCode with timelineOverrides
     */
    @GetMapping("/education-specifications/{educationSpecificationId}")
    public Mono<OOAPIEducationSpecification> getEducationSpecificationByERC(
            @org.springframework.web.bind.annotation.PathVariable("educationSpecificationId") String educationSpecificationId) {
        log.info("=== Received GET request for /api/ooapi/education-specifications/{} ===", educationSpecificationId);
        return transformService.transformEducationSpecificationByERC(educationSpecificationId)
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("Education specification with ERC {} not found", educationSpecificationId);
                    return Mono.error(new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
                }));
    }

    /**
     * GET http://localhost:9092/api/ooapi/education-specifications/{educationSpecificationId}/education-specifications
     * Returns a list of courses (education-specifications) for a given education specification
     * Supports query parameters: pageSize, pageNumber, consumer, q, sort
     */
    @GetMapping("/education-specifications/{educationSpecificationId}/education-specifications")
    public Mono<OOAPICourseResponse> getCoursesByEducationSpecification(
            @org.springframework.web.bind.annotation.PathVariable("educationSpecificationId") String educationSpecificationId,
            @org.springframework.web.bind.annotation.RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @org.springframework.web.bind.annotation.RequestParam(required = false, defaultValue = "1") Integer pageNumber,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String consumer,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String q,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String[] sort) {
        log.info("=== Received GET request for /api/ooapi/education-specifications/{}/education-specifications ===", educationSpecificationId);
        log.info("Parameters - pageSize: {}, pageNumber: {}, consumer: {}, q: {}, sort: {}",
                pageSize, pageNumber, consumer, q, sort != null ? String.join(",", sort) : null);
        
        // Convert ERC to numeric ID by looking up the education specification
        return transformService.transformEducationSpecificationByERC(educationSpecificationId)
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("Education specification with ERC {} not found", educationSpecificationId);
                    return Mono.error(new org.springframework.web.server.ResponseStatusException(
                            org.springframework.http.HttpStatus.NOT_FOUND,
                            "Education specification not found"));
                }))
                .flatMap(spec -> {
                    // Extract the numeric ID from otherCodes
                    Long numericId = spec.getOtherCodes().stream()
                            .filter(code -> "liferayId".equals(code.getCodeType()))
                            .findFirst()
                            .map(code -> Long.parseLong(code.getCode()))
                            .orElse(null);
                    
                    if (numericId == null) {
                        log.error("Could not extract numeric ID for ERC: {}", educationSpecificationId);
                        return Mono.error(new org.springframework.web.server.ResponseStatusException(
                                org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR,
                                "Could not extract numeric ID"));
                    }
                    
                    return courseTransformService.transformCoursesToOOAPI(numericId, pageSize, pageNumber, consumer, q, sort);
                });
    }

    /**
     * GET http://localhost:9092/api/ooapi/education-specifications/{educationSpecificationId}/courses
     * Returns a list of courses for a given education specification
     * Supports query parameters: pageSize, pageNumber, consumer, q, teachingLanguage, level, modeOfDelivery, sort
     */
    @GetMapping("/education-specifications/{educationSpecificationId}/courses")
    public Mono<OOAPICourseResponse> getCourses(
            @org.springframework.web.bind.annotation.PathVariable("educationSpecificationId") String educationSpecificationId,
            @org.springframework.web.bind.annotation.RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @org.springframework.web.bind.annotation.RequestParam(required = false, defaultValue = "1") Integer pageNumber,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String consumer,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String q,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String teachingLanguage,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String level,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String[] modeOfDelivery,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String[] sort) {
        log.info("=== Received GET request for /api/ooapi/education-specifications/{}/courses ===", educationSpecificationId);
        log.info("Parameters - pageSize: {}, pageNumber: {}, consumer: {}, q: {}, teachingLanguage: {}, level: {}, modeOfDelivery: {}, sort: {}",
                pageSize, pageNumber, consumer, q, teachingLanguage, level, 
                modeOfDelivery != null ? String.join(",", modeOfDelivery) : null,
                sort != null ? String.join(",", sort) : null);
        
        // Convert ERC to numeric ID by looking up the education specification
        return transformService.transformEducationSpecificationByERC(educationSpecificationId)
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("Education specification with ERC {} not found", educationSpecificationId);
                    return Mono.error(new org.springframework.web.server.ResponseStatusException(
                            org.springframework.http.HttpStatus.NOT_FOUND,
                            "Education specification not found"));
                }))
                .flatMap(spec -> {
                    // Extract the numeric ID from otherCodes
                    Long numericId = spec.getOtherCodes().stream()
                            .filter(code -> "liferayId".equals(code.getCodeType()))
                            .findFirst()
                            .map(code -> Long.parseLong(code.getCode()))
                            .orElse(null);
                    
                    if (numericId == null) {
                        log.error("Could not extract numeric ID for ERC: {}", educationSpecificationId);
                        return Mono.error(new org.springframework.web.server.ResponseStatusException(
                                org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR,
                                "Could not extract numeric ID"));
                    }
                    
                    return courseTransformService.transformCoursesToOOAPI(numericId, pageSize, pageNumber, consumer, q, 
                            teachingLanguage, level, modeOfDelivery, sort);
                });
    }

    /**
     * GET http://localhost:9092/api/ooapi/education-specifications/{educationSpecificationId}/programs
     * Returns a list of programs for a given education specification
     * Supports query parameters: pageSize, pageNumber, consumer, q, teachingLanguage, programType, qualificationAwarded, 
     * levelOfQualification, sector, fieldsOfStudy, croho-creboCode, sort
     */
    @GetMapping("/education-specifications/{educationSpecificationId}/programs")
    public Mono<OOAPIProgramResponse> getPrograms(
            @org.springframework.web.bind.annotation.PathVariable("educationSpecificationId") String educationSpecificationId,
            @org.springframework.web.bind.annotation.RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @org.springframework.web.bind.annotation.RequestParam(required = false, defaultValue = "1") Integer pageNumber,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String consumer,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String q,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String teachingLanguage,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String programType,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String qualificationAwarded,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String levelOfQualification,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String sector,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String fieldsOfStudy,
            @org.springframework.web.bind.annotation.RequestParam(name = "croho-creboCode", required = false) String crohoCeroboCode,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String[] sort) {
        log.info("=== Received GET request for /api/ooapi/education-specifications/{}/programs ===", educationSpecificationId);
        log.info("Parameters - pageSize: {}, pageNumber: {}, consumer: {}, q: {}, teachingLanguage: {}, programType: {}, " +
                "qualificationAwarded: {}, levelOfQualification: {}, sector: {}, fieldsOfStudy: {}, croho-creboCode: {}, sort: {}",
                pageSize, pageNumber, consumer, q, teachingLanguage, programType, qualificationAwarded, 
                levelOfQualification, sector, fieldsOfStudy, crohoCeroboCode,
                sort != null ? String.join(",", sort) : null);
        
        // Convert ERC to numeric ID by looking up the education specification
        return transformService.transformEducationSpecificationByERC(educationSpecificationId)
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("Education specification with ERC {} not found", educationSpecificationId);
                    return Mono.error(new org.springframework.web.server.ResponseStatusException(
                            org.springframework.http.HttpStatus.NOT_FOUND,
                            "Education specification not found"));
                }))
                .flatMap(spec -> {
                    // Extract the numeric ID from otherCodes
                    Long numericId = spec.getOtherCodes().stream()
                            .filter(code -> "liferayId".equals(code.getCodeType()))
                            .findFirst()
                            .map(code -> Long.parseLong(code.getCode()))
                            .orElse(null);
                    
                    if (numericId == null) {
                        log.error("Could not extract numeric ID for ERC: {}", educationSpecificationId);
                        return Mono.error(new org.springframework.web.server.ResponseStatusException(
                                org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR,
                                "Could not extract numeric ID"));
                    }
                    
                    return programTransformService.transformProgramsToOOAPI(numericId, pageSize, pageNumber, consumer, q,
                            teachingLanguage, programType, qualificationAwarded, levelOfQualification, sector, 
                            fieldsOfStudy, crohoCeroboCode, sort);
                });
    }
}