package ctu.edu.vn.academic_sessions_gateway.service;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import ctu.edu.vn.academic_sessions_gateway.dto.ooapi.OOAPIAccademicSession;
import ctu.edu.vn.academic_sessions_gateway.dto.ooapi.OOAPICode;
import ctu.edu.vn.academic_sessions_gateway.dto.ooapi.OOAPIConsumer;
import ctu.edu.vn.academic_sessions_gateway.dto.ooapi.OOAPIAccademicSessionResponse;
import ctu.edu.vn.academic_sessions_gateway.dto.ooapi.LocalizedString;
import ctu.edu.vn.academic_sessions_gateway.dto.liferay.LiferayAcademicSession;
import ctu.edu.vn.academic_sessions_gateway.dto.liferay.LiferayAcademicSessionResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransformService {
    private final LiferayService liferayService;
    
    // OOAPI date format: yyyy-MM-dd
    private static final DateTimeFormatter OOAPI_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            .withZone(ZoneId.systemDefault());

    /**
     * Lấy danh sách học kỳ từ Liferay và chuyển sang OOAPI với query parameters.
     */
    public Mono<OOAPIAccademicSessionResponse> transformToOOAPI(
            String primaryCode, Integer pageSize, Integer pageNumber, String consumer,
            String academicSessionType, String parent, String year, String sort) {
        
        log.info("🚀 Starting AcademicSession transformation to OOAPI...");
        log.debug("Filters: primaryCode={}, type={}, year={}, parent={}", 
                  primaryCode, academicSessionType, year, parent);

        return liferayService.getAccademicSessions(primaryCode, pageSize, pageNumber, 
                                                   academicSessionType, parent, year, sort)
                .flatMap(liferayResp -> {
                    if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("⚠️ No academic sessions found from Liferay.");
                        return Mono.just(buildEmptyResponse());
                    }

                    log.info("📦 Received {} academic session(s) from Liferay.", liferayResp.getItems().size());

                    List<OOAPIAccademicSession> ooapiItems = liferayResp.getItems().stream()
                            .map(this::transformSingleAccademicSession)
                            .collect(Collectors.toList());

                    log.info("✅ Successfully transformed {} academic sessions.", ooapiItems.size());
                    return Mono.just(buildResponse(liferayResp, ooapiItems));
                });
    }

    /**
     * Lấy 1 học kỳ theo ID và chuyển sang OOAPI (trả về trực tiếp object, không wrapper).
     */
    public Mono<OOAPIAccademicSession> transformSingleToOOAPI(String academicSessionId) {
        log.info("🚀 Starting single AcademicSession transformation to OOAPI for ID: {}", academicSessionId);

        return liferayService.getAccademicSessionById(academicSessionId)
                .map(this::transformSingleAccademicSession)
                .doOnError(e -> log.error("❌ Error transforming academic session with ID: {}", academicSessionId, e));
    }

    /**
     * Chuyển đổi 1 đối tượng học kỳ đơn lẻ.
     */
    private OOAPIAccademicSession transformSingleAccademicSession(LiferayAcademicSession lfSession) {
        if (lfSession == null) {
            return null;
        }

        log.debug("Transforming academic session: '{}' (ID: {})", 
            lfSession.getName(), lfSession.getAcademicSessionId());

        // 🏷️ academicSessionId: ưu tiên externalReferenceCode
        String ooapiId = lfSession.getExternalReferenceCode() != null
                ? lfSession.getExternalReferenceCode()
                : lfSession.getAcademicSessionId();

        // 🧩 Tên hiển thị (đa ngôn ngữ)
        List<LocalizedString> names = List.of(
            LocalizedString.builder()
                .language("vi-VN")
                .value(lfSession.getName() != null ? lfSession.getName() : "")
                .build()
        );

        // 🔢 Primary code - OOAPI format: {codeType: "identifier", code: "qhk1"}
        OOAPICode primaryCode = null;
        if (lfSession.getPrimaryCode() != null && !lfSession.getPrimaryCode().isEmpty()) {
            primaryCode = OOAPICode.builder()
                    .codeType("identifier")
                    .code(lfSession.getPrimaryCode())
                    .build();
        }

        // 🔢 Other codes - OOAPI format: [{codeType: "identifier", code: "..."}]
        List<OOAPICode> otherCodes = new ArrayList<>();
        if (lfSession.getPrimaryCode() != null && !lfSession.getPrimaryCode().isEmpty()) {
            otherCodes.add(OOAPICode.builder()
                    .codeType("identifier")
                    .code(lfSession.getPrimaryCode())
                    .build());
        }

        // 📅 Date format: OOAPI yêu cầu yyyy-MM-dd (không có time)
        String startDate = formatDateToOOAPI(lfSession.getStartDate());
        String endDate = formatDateToOOAPI(lfSession.getEndDate());

        // 👨‍👧 Quan hệ parent / children
        String parent = (lfSession.getRAcademicChildrenCAcademicSessionERC() != null 
                        && !lfSession.getRAcademicChildrenCAcademicSessionERC().isEmpty())
                ? lfSession.getRAcademicChildrenCAcademicSessionERC()
                : null;

        List<String> children = new ArrayList<>();
        if (lfSession.getChildrenERC() != null && !lfSession.getChildrenERC().isEmpty()) {
            children.add(lfSession.getChildrenERC());
        }

        // 🧭 academicSessionType: lấy key từ object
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
     * Chuyển đổi ISO 8601 timestamp sang yyyy-MM-dd format.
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
            log.warn("⚠️ Failed to parse date: {}", isoDate);
            return isoDate.substring(0, 10); // fallback: lấy 10 ký tự đầu
        }
    }



    /**
     * Xây dựng response OOAPI đầy đủ.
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
     * Xây dựng response rỗng khi không có dữ liệu.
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
