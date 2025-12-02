package vn.edu.ctu.unified_ooapi_gateway.controller.academic_sessions;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.MediaType;

import vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.liferay.LiferayAcademicSessionResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.ooapi.OOAPIAccademicSession;
import vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.ooapi.OOAPIAccademicSessionResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.ooapi.OOAPIOfferingResponse;
import vn.edu.ctu.unified_ooapi_gateway.service.academic_sessions.LiferayService;
import vn.edu.ctu.unified_ooapi_gateway.service.academic_sessions.TransformService;
import vn.edu.ctu.unified_ooapi_gateway.service.academic_sessions.OfferingTransformService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import org.springframework.web.bind.annotation.RestController;


@Slf4j
@RestController
@RequestMapping("/api/ooapi")
@RequiredArgsConstructor
public class AcademicSessionController {

    private final TransformService transformService;
    private final LiferayService liferayService;
    private final OfferingTransformService offeringTransformService;

    /**
     * GET http://localhost:9010/api/ooapi/academic-sessions
     * Trả về danh sách AcademicSession đã chuẩn hoá theo OOAPI
     * @param primaryCode Filter by primary code
     * @param pageSize Number of items per page (default: 20)
     * @param pageNumber Page number (default: 1)
     * @param consumer Filter by consumer key
     * @param academicSessionType Filter by type (e.g., semester, year)
     * @param parent Filter by parent ID
     * @param year Filter by year
     * @param sort Sort order (e.g., name, startDate)
     */
    @GetMapping(value = "/academic-sessions", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPIAccademicSessionResponse> getAcademicSessions(
            @RequestParam(required = false) String primaryCode,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize,
            @RequestParam(required = false, defaultValue = "1") Integer pageNumber,
            @RequestParam(required = false) String consumer,
            @RequestParam(required = false) String academicSessionType,
            @RequestParam(required = false) String parent,
            @RequestParam(required = false) String year,
            @RequestParam(required = false) String sort) {
        log.info("=== Received GET request for /api/ooapi/academic-sessions ===");
        log.debug("Query params: primaryCode={}, pageSize={}, pageNumber={}, type={}, year={}", 
                  primaryCode, pageSize, pageNumber, academicSessionType, year);
        return transformService.transformToOOAPI(primaryCode, pageSize, pageNumber, consumer, 
                                                academicSessionType, parent, year, sort)
                .doOnSuccess(resp -> log.info("✅ Returned {} academic sessions.", resp.getItems().size()))
                .doOnError(e -> log.error("❌ Error processing request for academic-sessions", e));
    }

    /**
     * GET http://localhost:9010/api/ooapi/academic-sessions/{academicSessionId}
     * Trả về một AcademicSession cụ thể đã chuẩn hoá theo OOAPI
     * @param academicSessionId ID của học kỳ (có thể là id số hoặc externalReferenceCode)
     * @return Mono chứa OOAPIAccademicSession (trực tiếp, không có wrapper)
     */
    @GetMapping(value = "/academic-sessions/{academicSessionId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPIAccademicSession> getAcademicSessionById(@PathVariable String academicSessionId) {
        log.info("=== Received GET request for /api/ooapi/academic-sessions/{} ===", academicSessionId);
        return transformService.transformSingleToOOAPI(academicSessionId)
                .doOnSuccess(resp -> log.info("✅ Returned academic session {}", academicSessionId))
                .doOnError(e -> log.error("❌ Error processing request for academic-session with ID: {}", academicSessionId, e));
    }

    /**
     * GET http://localhost:9010/api/debug/liferay-academic-sessions
     * Endpoint để xem dữ liệu gốc từ Liferay trả về
     */
    @GetMapping(value = "/debug/liferay-academic-sessions", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<LiferayAcademicSessionResponse> debugLiferayAcademicSessions() {
        log.info("=== Received GET request for /api/debug/liferay-academic-sessions ===");
        return liferayService.getAccademicSessions(null, null, null, null, null, null, null)
                .doOnError(e -> log.error("❌ Error fetching raw academic sessions from Liferay for debug", e));
    }

    /**
     * GET http://localhost:9010/api/debug/liferay-offerings/{academicSessionId}/{relationshipKey}
     * Debug endpoint để xem dữ liệu offerings gốc từ Liferay
     */
    @GetMapping(value = "/debug/liferay-offerings/{academicSessionId}/{relationshipKey}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<String> debugLiferayOfferings(
            @PathVariable String academicSessionId,
            @PathVariable String relationshipKey) {
        log.info("=== DEBUG: Fetching offerings from Liferay for session {} with key {} ===", academicSessionId, relationshipKey);
        return liferayService.getOfferingsByAcademicSession(academicSessionId, relationshipKey, null, null, null)
                .map(resp -> {
                    log.info("📦 DEBUG: Got {} offerings", resp.getItems() != null ? resp.getItems().size() : 0);
                    try {
                        return new com.fasterxml.jackson.databind.ObjectMapper()
                                .writerWithDefaultPrettyPrinter()
                                .writeValueAsString(resp);
                    } catch (Exception e) {
                        return "{\"error\": \"" + e.getMessage() + "\"}";
                    }
                })
                .doOnError(e -> log.error("❌ DEBUG: Error fetching offerings", e));
    }

    /**
     * GET http://localhost:9010/api/ooapi/academic-sessions/{academicSessionId}/offerings
     * Trả về danh sách offerings của một academic session theo chuẩn OOAPI
     * 
     * @param academicSessionId ID của academic session (có thể là id số hoặc externalReferenceCode)
     * @param relationshipKey Relationship key để lấy offerings (mặc định: academicSessionOffering)
     * @param pageSize Số lượng items trên mỗi trang (10, 20, 50, 100, 250)
     * @param pageNumber Số trang (bắt đầu từ 1)
     * @param consumer Filter theo consumer key
     * @param q Tìm kiếm theo name, abbreviation, description (exact partial match, case insensitive)
     * @param teachingLanguage Filter theo ngôn ngữ giảng dạy
     * @param offeringType Filter theo loại offering (program, course, component)
     * @param resultExpected Filter theo kết quả mong đợi (true/false)
     * @param since Filter offerings bắt đầu từ ngày này (yyyy-MM-dd hoặc ISO 8601)
     * @param until Filter offerings kết thúc đến ngày này (yyyy-MM-dd hoặc ISO 8601)
     * @param sort Sắp xếp theo attribute (ví dụ: name, -startDate)
     * @return Mono chứa OOAPIOfferingResponse với nested addresses, geolocations, prices, rooms
     */
    @GetMapping(value = "/academic-sessions/{academicSessionId}/offerings", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<OOAPIOfferingResponse> getOfferingsByAcademicSession(
            @PathVariable String academicSessionId,
            @RequestParam(required = false, defaultValue = "academicSessionOffering") String relationshipKey,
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
        
        log.info("=== Received GET request for /api/ooapi/academic-sessions/{}/offerings ===", academicSessionId);
        log.info("📌 Parameters: relationshipKey={}, pageSize={}, pageNumber={}, consumer={}, q={}, teachingLanguage={}, offeringType={}, resultExpected={}, since={}, until={}, sort={}", 
                 relationshipKey, pageSize, pageNumber, consumer, q, teachingLanguage, offeringType, resultExpected, since, until, sort);
        
        return offeringTransformService.transformOfferings(
                academicSessionId, relationshipKey, pageSize, pageNumber, consumer, q, 
                teachingLanguage, offeringType, resultExpected, since, until, sort)
                .doOnSuccess(resp -> log.info("✅ Returned {} offerings", resp.getItems().size()))
                .doOnError(e -> log.error("❌ Error processing offerings for academic session: {}", academicSessionId, e));
    }

    

}