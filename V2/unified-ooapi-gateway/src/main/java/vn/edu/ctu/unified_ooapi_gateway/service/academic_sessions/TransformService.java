package vn.edu.ctu.unified_ooapi_gateway.service.academic_sessions;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.ooapi.OOAPIAccademicSession;
import vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.ooapi.OOAPICode;
import vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.ooapi.OOAPIConsumer;
import vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.ooapi.OOAPIAccademicSessionResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.ooapi.LocalizedString;
import vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.liferay.LiferayAcademicSession;
import vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.liferay.LiferayAcademicSessionResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Service("academicSessionsTransformService")
@RequiredArgsConstructor
public class TransformService {
    private final LiferayService liferayService;
    
    // OOAPI date format: yyyy-MM-dd
    private static final DateTimeFormatter OOAPI_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            .withZone(ZoneId.systemDefault());

    /**
     * Láº¥y danh sÃ¡ch há»c ká»³ tá»« Liferay vÃ  chuyá»ƒn sang OOAPI vá»›i query parameters.
     */
    public Mono<OOAPIAccademicSessionResponse> transformToOOAPI(
            String primaryCode, Integer pageSize, Integer pageNumber, String consumer,
            String academicSessionType, String parent, String year, String sort) {
        
        log.info("ðŸš€ Starting AcademicSession transformation to OOAPI...");
        log.debug("Filters: primaryCode={}, type={}, year={}, parent={}", 
                  primaryCode, academicSessionType, year, parent);

        return liferayService.getAccademicSessions(primaryCode, pageSize, pageNumber, 
                                                   academicSessionType, parent, year, sort)
                .flatMap(liferayResp -> {
                    if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("âš ï¸ No academic sessions found from Liferay.");
                        return Mono.just(buildEmptyResponse());
                    }

                    log.info("📦 Received {} academic session(s) from Liferay.", liferayResp.getItems().size());

                    // Lọc theo academicSessionType nếu có (client-side filtering)
                    List<LiferayAcademicSession> filteredItems = liferayResp.getItems();
                    if (academicSessionType != null && !academicSessionType.isEmpty()) {
                        filteredItems = filteredItems.stream()
                                .filter(item -> item.getAcademicSessionType() != null 
                                        && academicSessionType.equalsIgnoreCase(item.getAcademicSessionType().getKey()))
                                .collect(Collectors.toList());
                        log.debug("Filtered to {} items with academicSessionType={}", 
                                filteredItems.size(), academicSessionType);
                    }

                    if (filteredItems.isEmpty()) {
                        log.warn("⚠️ No academic sessions found after filtering.");
                        return Mono.just(buildEmptyResponse());
                    }

                    List<OOAPIAccademicSession> ooapiItems = filteredItems.stream()
                            .map(this::transformSingleAccademicSession)
                            .collect(Collectors.toList());

                    log.info("âœ… Successfully transformed {} academic sessions.", ooapiItems.size());
                    return Mono.just(buildResponse(liferayResp, ooapiItems));
                });
    }

    /**
     * Láº¥y 1 há»c ká»³ theo ID vÃ  chuyá»ƒn sang OOAPI (tráº£ vá» trá»±c tiáº¿p object, khÃ´ng wrapper).
     */
    public Mono<OOAPIAccademicSession> transformSingleToOOAPI(String academicSessionId) {
        log.info("ðŸš€ Starting single AcademicSession transformation to OOAPI for ID: {}", academicSessionId);

        return liferayService.getAccademicSessionById(academicSessionId)
                .map(this::transformSingleAccademicSession)
                .doOnError(e -> log.error("âŒ Error transforming academic session with ID: {}", academicSessionId, e));
    }

    /**
     * Chuyá»ƒn Ä‘á»•i 1 Ä‘á»‘i tÆ°á»£ng há»c ká»³ Ä‘Æ¡n láº».
     */
    private OOAPIAccademicSession transformSingleAccademicSession(LiferayAcademicSession lfSession) {
        if (lfSession == null) {
            return null;
        }

        log.debug("Transforming academic session: '{}' (ID: {})", 
            lfSession.getName(), lfSession.getAcademicSessionId());

        // ðŸ·ï¸ academicSessionId: Æ°u tiÃªn externalReferenceCode
        String ooapiId = lfSession.getExternalReferenceCode() != null
                ? lfSession.getExternalReferenceCode()
                : lfSession.getAcademicSessionId();

        // ðŸ§© TÃªn hiá»ƒn thá»‹ (Ä‘a ngÃ´n ngá»¯)
        List<LocalizedString> names = List.of(
            LocalizedString.builder()
                .language("vi-VN")
                .value(lfSession.getName() != null ? lfSession.getName() : "")
                .build()
        );

        // ðŸ”¢ Primary code - OOAPI format: {codeType: "identifier", code: "qhk1"}
        OOAPICode primaryCode = null;
        if (lfSession.getPrimaryCode() != null && !lfSession.getPrimaryCode().isEmpty()) {
            primaryCode = OOAPICode.builder()
                    .codeType("identifier")
                    .code(lfSession.getPrimaryCode())
                    .build();
        }

        // ðŸ”¢ Other codes - OOAPI format: [{codeType: "identifier", code: "..."}]
        List<OOAPICode> otherCodes = new ArrayList<>();
        if (lfSession.getPrimaryCode() != null && !lfSession.getPrimaryCode().isEmpty()) {
            otherCodes.add(OOAPICode.builder()
                    .codeType("identifier")
                    .code(lfSession.getPrimaryCode())
                    .build());
        }

        // ðŸ“… Date format: OOAPI yÃªu cáº§u yyyy-MM-dd (khÃ´ng cÃ³ time)
        String startDate = formatDateToOOAPI(lfSession.getStartDate());
        String endDate = formatDateToOOAPI(lfSession.getEndDate());

        // ðŸ‘¨â€ðŸ‘§ Quan há»‡ parent / children
        String parent = (lfSession.getRAcademicChildrenCAcademicSessionERC() != null 
                        && !lfSession.getRAcademicChildrenCAcademicSessionERC().isEmpty())
                ? lfSession.getRAcademicChildrenCAcademicSessionERC()
                : null;

        List<String> children = new ArrayList<>();
        if (lfSession.getChildrenERC() != null && !lfSession.getChildrenERC().isEmpty()) {
            children.add(lfSession.getChildrenERC());
        }

        // ðŸ§­ academicSessionType: láº¥y key tá»« object
        String type = (lfSession.getAcademicSessionType() != null)
                ? lfSession.getAcademicSessionType().getKey()
                : null;

        return OOAPIAccademicSession.builder()
                .academicSessionId(ooapiId)
                .academicSessionType(type)
                .primaryCode(primaryCode)
                .name(names)
                .startDate(startDate)
                .endDate(endDate)
                .parent(parent)
                .children(children)
                .year(lfSession.getYear())
                .otherCodes(otherCodes)
                .consumers(new ArrayList<>())
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Chuyá»ƒn Ä‘á»•i ISO 8601 timestamp sang yyyy-MM-dd format.
     * VD: "2025-06-06T00:00:00.000Z" -> "2025-06-06"
     */
    private String formatDateToOOAPI(String isoDate) {
        if (isoDate == null || isoDate.isEmpty()) {
            return null;
        }
        try {
            Instant instant = Instant.parse(isoDate);
            return OOAPI_DATE_FORMATTER.format(instant);
        } catch (Exception e) {
            log.warn("âš ï¸ Failed to parse date: {}", isoDate);
            return isoDate.substring(0, 10); // fallback: láº¥y 10 kÃ½ tá»± Ä‘áº§u
        }
    }



    /**
     * XÃ¢y dá»±ng response OOAPI Ä‘áº§y Ä‘á»§.
     */
    private OOAPIAccademicSessionResponse buildResponse(LiferayAcademicSessionResponse lf, List<OOAPIAccademicSession> items) {
        int currentPage = (lf.getPage() != null) ? lf.getPage() : 1;
        int lastPage = (lf.getLastPage() != null) ? lf.getLastPage() : 1;

        return OOAPIAccademicSessionResponse.builder()
                .pageSize(lf.getPageSize())
                .pageNumber(currentPage)
                .totalPages(lastPage)
                .hasNextPage(currentPage < lastPage)
                .hasPreviousPage(currentPage > 1)
                .items(items)
                .ext(new HashMap<>())
                .build();
    }

    /**
     * XÃ¢y dá»±ng response rá»—ng khi khÃ´ng cÃ³ dá»¯ liá»‡u.
     */
    private OOAPIAccademicSessionResponse buildEmptyResponse() {
        return OOAPIAccademicSessionResponse.builder()
                .pageSize(0)
                .pageNumber(1)
                .totalPages(1)
                .hasNextPage(false)
                .hasPreviousPage(false)
                .items(Collections.emptyList())
                .ext(new HashMap<>())
                .build();
    }
}
