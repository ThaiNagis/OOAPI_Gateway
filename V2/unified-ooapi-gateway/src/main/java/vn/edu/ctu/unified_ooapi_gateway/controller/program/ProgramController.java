package vn.edu.ctu.unified_ooapi_gateway.controller.program;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.program.ooapi.OOAPICourseResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.program.ooapi.OOAPIOfferingResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.program.ooapi.OOAPIProgramResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.program.request.ProgramQueryParams;
import vn.edu.ctu.unified_ooapi_gateway.service.program.CourseTransformService;
import vn.edu.ctu.unified_ooapi_gateway.service.program.OfferingTransformService;
import vn.edu.ctu.unified_ooapi_gateway.service.program.TransformService;

/**
 * REST Controller cho OOAPI Programs
 * Endpoint: GET /api/ooapi/programs
 */
@Slf4j
@RestController
@RequestMapping("/api/ooapi/programs")
@RequiredArgsConstructor
public class ProgramController {

    private final TransformService transformService;
    private final CourseTransformService courseTransformService;
    private final OfferingTransformService offeringTransformService;

    /**
     * LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch Programs theo chuÃ¡ÂºÂ©n OOAPI vÃ¡Â»â€ºi Ã„â€˜Ã¡ÂºÂ§y Ã„â€˜Ã¡Â»Â§ query parameters
     * 
     * @param primaryCode Filter by primaryCode (source identifier)
     * @param pageSize KÃƒÂ­ch thÃ†Â°Ã¡Â»â€ºc trang (mÃ¡ÂºÂ·c Ã„â€˜Ã¡Â»â€¹nh: 10, enum: 10, 20, 50, 100, 250)
     * @param pageNumber SÃ¡Â»â€˜ trang (mÃ¡ÂºÂ·c Ã„â€˜Ã¡Â»â€¹nh: 1, >= 1)
     * @param consumer Filter by consumer key
     * @param q Search term for name, abbreviation or description (case insensitive)
     * @param teachingLanguage Filter by teaching language (ISO 639-2 code)
     * @param programType Filter by program type (program, minor, honours, specialisation, track)
     * @param qualificationAwarded Filter by qualification (AD, BA, BSc, LLB, MA, MSc, LLM, PhD, None)
     * @param levelOfQualification Filter by level (1, 2, 3, 4, 4+, 5, 6, 7, 8)
     * @param sector Filter by sector
     * @param fieldsOfStudy Filter by fields of study
     * @param sort Sort by attributes (e.g., "name", "-programId", "name,programId")
     * @return OOAPIProgramResponse vÃ¡Â»â€ºi danh sÃƒÂ¡ch programs Ã„â€˜ÃƒÂ£ Ã„â€˜Ã†Â°Ã¡Â»Â£c chuÃ¡ÂºÂ©n hÃƒÂ³a
     */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPIProgramResponse> getPrograms(
            @RequestParam(value = "primaryCode", required = false) String primaryCode,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "pageNumber", defaultValue = "1") Integer pageNumber,
            @RequestParam(value = "consumer", required = false) String consumer,
            @RequestParam(value = "q", required = false) String q,
            @RequestParam(value = "teachingLanguage", required = false) String teachingLanguage,
            @RequestParam(value = "programType", required = false) String programType,
            @RequestParam(value = "qualificationAwarded", required = false) String qualificationAwarded,
            @RequestParam(value = "levelOfQualification", required = false) String levelOfQualification,
            @RequestParam(value = "sector", required = false) String sector,
            @RequestParam(value = "fieldsOfStudy", required = false) String fieldsOfStudy,
            @RequestParam(value = "sort", required = false) String[] sort) {
        
        // Build query params object
        ProgramQueryParams params = ProgramQueryParams.builder()
                .primaryCode(primaryCode)
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .consumer(consumer)
                .q(q)
                .teachingLanguage(teachingLanguage)
                .programType(programType)
                .qualificationAwarded(qualificationAwarded)
                .levelOfQualification(levelOfQualification)
                .sector(sector)
                .fieldsOfStudy(fieldsOfStudy)
                .sort(sort)
                .build();
        
        log.info("Ã°Å¸â€œÂ¡ Received request: GET /programs with params: {}", params);
        
        return transformService.transformToOOAPI(params)
                .doOnSuccess(response -> log.info("Ã¢Å“â€¦ Successfully returned {} programs", 
                        response.getItems() != null ? response.getItems().size() : 0))
                .doOnError(error -> log.error("Ã¢ÂÅ’ Error processing request: {}", error.getMessage()));
    }

    /**
     * LÃ¡ÂºÂ¥y thÃƒÂ´ng tin chi tiÃ¡ÂºÂ¿t cÃ¡Â»Â§a mÃ¡Â»â„¢t Program theo programId
     * HÃ¡Â»â€” trÃ¡Â»Â£ cÃ¡ÂºÂ£ hai cÃƒÂ¡ch chÃ¡Â»â€° Ã„â€˜Ã¡Â»â€¹nh: returnTimelineOverrides hoÃ¡ÂºÂ·c expand
     * 
     * @param programId UUID cÃ¡Â»Â§a program (externalReferenceCode)
     * @param returnTimelineOverrides Boolean Ã„â€˜Ã¡Â»Æ’ kiÃ¡Â»Æ’m soÃƒÂ¡t cÃƒÂ³ trÃ¡ÂºÂ£ vÃ¡Â»Â timeline overrides hay khÃƒÂ´ng (mÃ¡ÂºÂ·c Ã„â€˜Ã¡Â»â€¹nh: false)
     * @param expand Array of strings - Optional properties to include (e.g., "timelineOverrides")
     * @return OOAPIProgram vÃ¡Â»â€ºi hoÃ¡ÂºÂ·c khÃƒÂ´ng cÃƒÂ³ timelineOverrides
     */
    @GetMapping(value = "/{programId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<vn.edu.ctu.unified_ooapi_gateway.dto.program.ooapi.OOAPIProgram> getProgramById(
            @PathVariable String programId,
            @RequestParam(value = "returnTimelineOverrides", defaultValue = "false") Boolean returnTimelineOverrides,
            @RequestParam(value = "expand", required = false) String[] expand) {
        
        // KiÃ¡Â»Æ’m tra xem cÃƒÂ³ yÃƒÂªu cÃ¡ÂºÂ§u timeline overrides tÃ¡Â»Â« expand hay khÃƒÂ´ng
        final boolean includeTimelineOverrides;
        if (expand != null && expand.length > 0) {
            boolean hasTimelineOverrides = false;
            for (String item : expand) {
                if ("timelineOverrides".equalsIgnoreCase(item)) {
                    hasTimelineOverrides = true;
                    break;
                }
            }
            includeTimelineOverrides = returnTimelineOverrides || hasTimelineOverrides;
        } else {
            includeTimelineOverrides = returnTimelineOverrides;
        }
        
        log.info("Ã°Å¸â€œÂ¡ Received request: GET /programs/{} (includeTimelineOverrides={})", 
                programId, includeTimelineOverrides);
        
        return transformService.getProgramById(programId, includeTimelineOverrides)
                .doOnSuccess(program -> log.info("Ã¢Å“â€¦ Found program: {} (with timelineOverrides={})", 
                        programId, includeTimelineOverrides))
                .doOnError(error -> log.error("Ã¢ÂÅ’ Error finding program {}: {}", programId, error.getMessage()));
    }

    /**
     * LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch nested programs thuÃ¡Â»â„¢c mÃ¡Â»â„¢t program cÃ¡Â»Â¥ thÃ¡Â»Æ’ (children programs)
     * 
     * @param programId UUID cÃ¡Â»Â§a program cha (externalReferenceCode)
     * @param pageSize KÃƒÂ­ch thÃ†Â°Ã¡Â»â€ºc trang (mÃ¡ÂºÂ·c Ã„â€˜Ã¡Â»â€¹nh: 10)
     * @param pageNumber SÃ¡Â»â€˜ trang (mÃ¡ÂºÂ·c Ã„â€˜Ã¡Â»â€¹nh: 1)
     * @param consumer Filter by consumer key
     * @param q Search term for name, abbreviation or description
     * @param teachingLanguage Filter by teaching language (ISO 639-2 code)
     * @param programType Filter by program type (program, minor, honours, specialisation, track)
     * @param qualificationAwarded Filter by qualification awarded
     * @param levelOfQualification Filter by level of qualification
     * @param sector Filter by sector
     * @param fieldsOfStudy Filter by fields of study
     * @param sort Sort by attributes (e.g., "programId", "name", "-programId", "-name")
     * @return OOAPIProgramResponse vÃ¡Â»â€ºi danh sÃƒÂ¡ch nested programs theo chuÃ¡ÂºÂ©n OOAPI
     */
    @GetMapping(value = "/{programId}/programs", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPIProgramResponse> getNestedPrograms(
            @PathVariable String programId,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "pageNumber", defaultValue = "1") Integer pageNumber,
            @RequestParam(value = "consumer", required = false) String consumer,
            @RequestParam(value = "q", required = false) String q,
            @RequestParam(value = "teachingLanguage", required = false) String teachingLanguage,
            @RequestParam(value = "programType", required = false) String programType,
            @RequestParam(value = "qualificationAwarded", required = false) String qualificationAwarded,
            @RequestParam(value = "levelOfQualification", required = false) String levelOfQualification,
            @RequestParam(value = "sector", required = false) String sector,
            @RequestParam(value = "fieldsOfStudy", required = false) String fieldsOfStudy,
            @RequestParam(value = "sort", required = false) String[] sort) {
        
        log.info("Ã°Å¸â€œÂ¡ Received request: GET /programs/{}/programs (page={}, size={}, consumer={}, q={}, teachingLanguage={}, programType={}, qualificationAwarded={}, levelOfQualification={}, sector={}, fieldsOfStudy={}, sort={})", 
                programId, pageNumber, pageSize, consumer, q, teachingLanguage, programType, qualificationAwarded, levelOfQualification, sector, fieldsOfStudy, sort);
        
        // TODO: Implement nested programs logic
        // For now, return empty response
        return Mono.just(OOAPIProgramResponse.builder()
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .items(java.util.Collections.emptyList())
                .build())
                .doOnSuccess(response -> log.info("Ã¢Å“â€¦ Successfully returned {} nested programs for program {}", 
                        response.getItems() != null ? response.getItems().size() : 0, programId))
                .doOnError(error -> log.error("Ã¢ÂÅ’ Error fetching nested programs for program {}: {}", 
                        programId, error.getMessage()));
    }

    /**
     * LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch courses thuÃ¡Â»â„¢c mÃ¡Â»â„¢t program cÃ¡Â»Â¥ thÃ¡Â»Æ’
     * 
     * @param programId UUID cÃ¡Â»Â§a program (externalReferenceCode)
     * @param pageSize KÃƒÂ­ch thÃ†Â°Ã¡Â»â€ºc trang (mÃ¡ÂºÂ·c Ã„â€˜Ã¡Â»â€¹nh: 10)
     * @param pageNumber SÃ¡Â»â€˜ trang (mÃ¡ÂºÂ·c Ã„â€˜Ã¡Â»â€¹nh: 1)
     * @param consumer Filter by consumer key
     * @param q Search term for name, abbreviation or description
     * @param teachingLanguage Filter by teaching language (ISO 639-2 code)
     * @param level Filter by level (e.g., "secondary vocational education", "bachelor", "master")
     * @param modeOfDelivery Filter by mode of delivery (e.g., "distance-learning", "on campus", "online", "hybrid", "situated")
     * @param sort Sort by attributes (e.g., "courseId", "name", "-courseId", "-name")
     * @return OOAPICourseResponse vÃ¡Â»â€ºi danh sÃƒÂ¡ch courses theo chuÃ¡ÂºÂ©n OOAPI
     */
    @GetMapping(value = "/{programId}/courses", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPICourseResponse> getCoursesForProgram(
            @PathVariable String programId,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "pageNumber", defaultValue = "1") Integer pageNumber,
            @RequestParam(value = "consumer", required = false) String consumer,
            @RequestParam(value = "q", required = false) String q,
            @RequestParam(value = "teachingLanguage", required = false) String teachingLanguage,
            @RequestParam(value = "level", required = false) String level,
            @RequestParam(value = "modeOfDelivery", required = false) String[] modeOfDelivery,
            @RequestParam(value = "sort", required = false) String[] sort) {
        
        log.info("Ã°Å¸â€œÂ¡ Received request: GET /programs/{}/courses (page={}, size={}, consumer={}, q={}, teachingLanguage={}, level={}, modeOfDelivery={}, sort={})", 
                programId, pageNumber, pageSize, consumer, q, teachingLanguage, level, modeOfDelivery, sort);
        
        // Note: Query parameters are accepted but filtering/sorting not yet implemented in service layer
        return courseTransformService.getCoursesForProgram(programId, pageNumber, pageSize)
                .doOnSuccess(response -> log.info("Ã¢Å“â€¦ Successfully returned {} courses for program {}", 
                        response.getItems() != null ? response.getItems().size() : 0, programId))
                .doOnError(error -> log.error("Ã¢ÂÅ’ Error fetching courses for program {}: {}", 
                        programId, error.getMessage()));
    }

    /**
     * LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch offerings thuÃ¡Â»â„¢c mÃ¡Â»â„¢t program cÃ¡Â»Â¥ thÃ¡Â»Æ’
     * 
     * @param programId UUID cÃ¡Â»Â§a program (externalReferenceCode)
     * @param pageSize KÃƒÂ­ch thÃ†Â°Ã¡Â»â€ºc trang (mÃ¡ÂºÂ·c Ã„â€˜Ã¡Â»â€¹nh: 10)
     * @param pageNumber SÃ¡Â»â€˜ trang (mÃ¡ÂºÂ·c Ã„â€˜Ã¡Â»â€¹nh: 1)
     * @param consumer Filter by consumer key
     * @param q Search term for name, abbreviation or description
     * @param teachingLanguage Filter by teaching language (ISO 639-2 code)
     * @param modeOfStudy Filter by mode of study (e.g., "full-time", "part-time", "dual training", "self-paced")
     * @param resultExpected Filter by resultExpected (boolean)
     * @param since Filter offerings by minimum start date (RFC3339 full-date)
     * @param until Filter offerings by maximum end date (RFC3339 full-date)
     * @param sort Sort by attributes (e.g., "startDate", "name", "-startDate", "-name")
     * @return OOAPIOfferingResponse vÃ¡Â»â€ºi danh sÃƒÂ¡ch offerings theo chuÃ¡ÂºÂ©n OOAPI
     */
    @GetMapping(value = "/{programId}/offerings", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPIOfferingResponse> getOfferingsForProgram(
            @PathVariable String programId,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "pageNumber", defaultValue = "1") Integer pageNumber,
            @RequestParam(value = "consumer", required = false) String consumer,
            @RequestParam(value = "q", required = false) String q,
            @RequestParam(value = "teachingLanguage", required = false) String teachingLanguage,
            @RequestParam(value = "modeOfStudy", required = false) String modeOfStudy,
            @RequestParam(value = "resultExpected", required = false) Boolean resultExpected,
            @RequestParam(value = "since", required = false) String since,
            @RequestParam(value = "until", required = false) String until,
            @RequestParam(value = "sort", required = false) String[] sort) {
        
        log.info("Ã°Å¸â€œÂ¡ Received request: GET /programs/{}/offerings (page={}, size={}, consumer={}, q={}, teachingLanguage={}, modeOfStudy={}, resultExpected={}, since={}, until={}, sort={})", 
                programId, pageNumber, pageSize, consumer, q, teachingLanguage, modeOfStudy, resultExpected, since, until, sort);
        
        // Note: Query parameters are accepted but filtering/sorting not yet implemented in service layer
        return offeringTransformService.getOfferingsForProgram(programId, pageNumber, pageSize)
                .doOnSuccess(response -> log.info("Ã¢Å“â€¦ Successfully returned {} offerings for program {}", 
                        response.getItems() != null ? response.getItems().size() : 0, programId))
                .doOnError(error -> log.error("Ã¢ÂÅ’ Error fetching offerings for program {}: {}", 
                        programId, error.getMessage()));
    }
}
