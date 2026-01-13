package vn.edu.ctu.unified_ooapi_gateway.service.program;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.program.liferay.*;
import vn.edu.ctu.unified_ooapi_gateway.dto.program.ooapi.*;
import vn.edu.ctu.unified_ooapi_gateway.dto.program.request.ProgramQueryParams;

import java.util.*;
import java.util.stream.Collectors;
import java.util.Comparator;

@Slf4j
@Service("programTransformService")
@RequiredArgsConstructor
public class TransformService {

    private final LiferayService liferayService;

    /**
     * ChuyÃƒÂ¡Ã‚Â»Ã†â€™n Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¢i response tÃƒÂ¡Ã‚Â»Ã‚Â« Liferay sang chuÃƒÂ¡Ã‚ÂºÃ‚Â©n OOAPI vÃƒÂ¡Ã‚Â»Ã¢â‚¬Âºi Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚ÂºÃ‚Â§y Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã‚Â§ query parameters
     * 
     * @param params Query parameters cho filtering, sorting vÃƒÆ’Ã‚Â  pagination
     */
    public Mono<OOAPIProgramResponse> transformToOOAPI(ProgramQueryParams params) {
        log.info("ÃƒÂ°Ã…Â¸Ã…Â¡Ã¢â€šÂ¬ Starting Program transformation to OOAPI with params: {}", params);
        return liferayService.getPrograms()
                .flatMap(liferayResp -> {
                    if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("ÃƒÂ¢Ã…Â¡Ã‚Â ÃƒÂ¯Ã‚Â¸Ã‚Â No programs received from Liferay.");
                        return Mono.just(buildEmptyResponse(params.getPageNumber(), params.getPageSize()));
                    }

                    log.info("ÃƒÂ°Ã…Â¸Ã¢â‚¬Å“Ã‚Â¦ Received {} program items from Liferay. Processing...", liferayResp.getItems().size());

                    // DÃƒÆ’Ã‚Â¹ng Flux Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã†â€™ xÃƒÂ¡Ã‚Â»Ã‚Â­ lÃƒÆ’Ã‚Â½ bÃƒÂ¡Ã‚ÂºÃ‚Â¥t Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã¢â‚¬Å“ng bÃƒÂ¡Ã‚Â»Ã¢â€žÂ¢ tÃƒÂ¡Ã‚Â»Ã‚Â«ng item
                    return Flux.fromIterable(liferayResp.getItems())
                            .flatMap(this::transformSingleProgram)
                            .collectList()
                            .map(ooapiItems -> {
                                log.info("ÃƒÂ¢Ã…â€œÃ¢â‚¬Â¦ Successfully transformed {} program items.", ooapiItems.size());
                                
                                // Apply filters
                                List<OOAPIProgram> filteredItems = applyFilters(ooapiItems, params);
                                log.info("ÃƒÂ°Ã…Â¸Ã¢â‚¬ÂÃ‚Â After filtering: {} items", filteredItems.size());
                                
                                // Apply sorting
                                List<OOAPIProgram> sortedItems = applySorting(filteredItems, params.getSort());
                                log.info("ÃƒÂ°Ã…Â¸Ã¢â‚¬ÂÃ¢â€šÂ¬ After sorting: {} items", sortedItems.size());
                                
                                // Apply pagination
                                int totalItems = sortedItems.size();
                                int totalPages = (int) Math.ceil((double) totalItems / params.getPageSize());
                                int fromIndex = (params.getPageNumber() - 1) * params.getPageSize();
                                int toIndex = Math.min(fromIndex + params.getPageSize(), totalItems);
                                
                                List<OOAPIProgram> paginatedItems = fromIndex < totalItems 
                                    ? sortedItems.subList(fromIndex, toIndex) 
                                    : Collections.emptyList();
                                
                                return buildResponse(params.getPageNumber(), params.getPageSize(), 
                                        totalPages, totalItems, paginatedItems);
                            });
                });
    }
    
    /**
     * ChuyÃƒÂ¡Ã‚Â»Ã†â€™n Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¢i response tÃƒÂ¡Ã‚Â»Ã‚Â« Liferay sang chuÃƒÂ¡Ã‚ÂºÃ‚Â©n OOAPI (backward compatibility)
     * 
     * @param pageNumber SÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœ trang (bÃƒÂ¡Ã‚ÂºÃ‚Â¯t Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚ÂºÃ‚Â§u tÃƒÂ¡Ã‚Â»Ã‚Â« 1)
     * @param pageSize KÃƒÆ’Ã‚Â­ch thÃƒâ€ Ã‚Â°ÃƒÂ¡Ã‚Â»Ã¢â‚¬Âºc trang
     */
    public Mono<OOAPIProgramResponse> transformToOOAPI(int pageNumber, int pageSize) {
        ProgramQueryParams params = ProgramQueryParams.builder()
                .pageNumber(pageNumber)
                .pageSize(pageSize)
                .build();
        return transformToOOAPI(params);
    }
    
    /**
     * ChuyÃƒÂ¡Ã‚Â»Ã†â€™n Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¢i response tÃƒÂ¡Ã‚Â»Ã‚Â« Liferay sang chuÃƒÂ¡Ã‚ÂºÃ‚Â©n OOAPI (khÃƒÆ’Ã‚Â´ng phÃƒÆ’Ã‚Â¢n trang - cho backward compatibility)
     */
    public Mono<OOAPIProgramResponse> transformToOOAPI() {
        return transformToOOAPI(1, 20);
    }

    /**
     * ChuyÃƒÂ¡Ã‚Â»Ã†â€™n Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¢i mÃƒÂ¡Ã‚Â»Ã¢â€žÂ¢t LiferayProgram thÃƒÆ’Ã‚Â nh OOAPIProgram
     * Ãƒâ€žÃ‚ÂÃƒÆ’Ã‚Â¢y lÃƒÆ’Ã‚Â  hÃƒÆ’Ã‚Â m tÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¢ng hÃƒÂ¡Ã‚Â»Ã‚Â£p API
     */
    private Mono<OOAPIProgram> transformSingleProgram(LiferayProgram lfProg) {
        return transformSingleProgram(lfProg, false);
    }

    /**
     * ChuyÃƒÂ¡Ã‚Â»Ã†â€™n Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¢i mÃƒÂ¡Ã‚Â»Ã¢â€žÂ¢t LiferayProgram thÃƒÆ’Ã‚Â nh OOAPIProgram vÃƒÂ¡Ã‚Â»Ã¢â‚¬Âºi tÃƒÆ’Ã‚Â¹y chÃƒÂ¡Ã‚Â»Ã‚Ân bao gÃƒÂ¡Ã‚Â»Ã¢â‚¬Å“m timelineOverrides
     * Ãƒâ€žÃ‚ÂÃƒÆ’Ã‚Â¢y lÃƒÆ’Ã‚Â  hÃƒÆ’Ã‚Â m tÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¢ng hÃƒÂ¡Ã‚Â»Ã‚Â£p API
     * 
     * @param lfProg LiferayProgram cÃƒÂ¡Ã‚ÂºÃ‚Â§n chuyÃƒÂ¡Ã‚Â»Ã†â€™n Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¢i
     * @param includeTimelineOverrides CÃƒÆ’Ã‚Â³ lÃƒÂ¡Ã‚ÂºÃ‚Â¥y timeline overrides hay khÃƒÆ’Ã‚Â´ng
     */
    private Mono<OOAPIProgram> transformSingleProgram(LiferayProgram lfProg, boolean includeTimelineOverrides) {
        log.debug("Transforming program: '{}' (ID: {})", lfProg.getName(), lfProg.getId());

        // BÃƒâ€ Ã‚Â°ÃƒÂ¡Ã‚Â»Ã¢â‚¬Âºc 1: GÃƒÂ¡Ã‚Â»Ã‚Âi API Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã†â€™ lÃƒÂ¡Ã‚ÂºÃ‚Â¥y danh sÃƒÆ’Ã‚Â¡ch Address cho Organization
        Mono<List<OOAPIAddress>> ooapiAddressesMono = liferayService.getAddressesForOrganization(lfProg.getOrganizationId())
                .flatMap(addressResponse -> {
                    if (addressResponse.getItems() == null || addressResponse.getItems().isEmpty()) {
                        log.debug("No addresses found for org ID {}", lfProg.getOrganizationId());
                        return Mono.just(Collections.<OOAPIAddress>emptyList());
                    }
                    // VÃƒÂ¡Ã‚Â»Ã¢â‚¬Âºi mÃƒÂ¡Ã‚Â»Ã¢â‚¬â€i address, gÃƒÂ¡Ã‚Â»Ã‚Âi thÃƒÆ’Ã‚Âªm geolocation
                    return Flux.fromIterable(addressResponse.getItems())
                            .flatMap(this::transformSingleAddress) // HÃƒÆ’Ã‚Â m nÃƒÆ’Ã‚Â y gÃƒÂ¡Ã‚Â»Ã‚Âi geolocation bÃƒÆ’Ã‚Âªn trong
                            .collectList();
                });

        // BÃƒâ€ Ã‚Â°ÃƒÂ¡Ã‚Â»Ã¢â‚¬Âºc 2: LÃƒÂ¡Ã‚ÂºÃ‚Â¥y TimelineOverrides nÃƒÂ¡Ã‚ÂºÃ‚Â¿u cÃƒÂ¡Ã‚ÂºÃ‚Â§n
        Mono<List<vn.edu.ctu.unified_ooapi_gateway.dto.program.ooapi.TimelineOverride>> timelineOverridesMono = 
            includeTimelineOverrides ? 
                liferayService.getTimelineOverridesForProgram(lfProg.getId())
                    .flatMap(timelineResponse -> {
                        if (timelineResponse.getItems() == null || timelineResponse.getItems().isEmpty()) {
                            log.debug("No timeline overrides found for program ID {}", lfProg.getId());
                            return Mono.just(Collections.<vn.edu.ctu.unified_ooapi_gateway.dto.program.ooapi.TimelineOverride>emptyList());
                        }
                        // Transform mÃƒÂ¡Ã‚Â»Ã¢â‚¬â€i timeline override thÃƒÆ’Ã‚Â nh OOAPI format
                        return Flux.fromIterable(timelineResponse.getItems())
                                .flatMap(lfTimeline -> transformTimelineOverride(lfTimeline, lfProg))
                                .collectList();
                    }) : 
                Mono.just(Collections.emptyList());

        // BÃƒâ€ Ã‚Â°ÃƒÂ¡Ã‚Â»Ã¢â‚¬Âºc 3: ChÃƒÂ¡Ã‚Â»Ã‚Â cÃƒÂ¡Ã‚ÂºÃ‚Â£ Address vÃƒÆ’Ã‚Â  TimelineOverrides xong, sau Ãƒâ€žÃ¢â‚¬ËœÃƒÆ’Ã‚Â³ build OOAPIProgram
        return Mono.zip(ooapiAddressesMono, timelineOverridesMono)
                .map(tuple -> {
                    List<OOAPIAddress> ooapiAddresses = tuple.getT1();
                    List<vn.edu.ctu.unified_ooapi_gateway.dto.program.ooapi.TimelineOverride> timelineOverrides = tuple.getT2();
                    
                    // XÃƒÆ’Ã‚Â¢y dÃƒÂ¡Ã‚Â»Ã‚Â±ng cÃƒÆ’Ã‚Â¡c trÃƒâ€ Ã‚Â°ÃƒÂ¡Ã‚Â»Ã‚Âng Ãƒâ€žÃ¢â‚¬ËœÃƒâ€ Ã‚Â¡n giÃƒÂ¡Ã‚ÂºÃ‚Â£n
                    PrimaryCode primaryCode = PrimaryCode.builder()
                            .codeType("identifier")
                            .code(lfProg.getPrimaryCode() != null ? lfProg.getPrimaryCode() : lfProg.getProgramID())
                            .build();

                    List<LocalizedString> names = Collections.singletonList(
                            LocalizedString.builder().language("vi-VN").value(lfProg.getName()).build()
                    );

                    List<LocalizedString> descriptions = Collections.singletonList(
                            LocalizedString.builder().language("vi-VN").value(lfProg.getDescription()).build()
                    );

                    // XÃƒÂ¡Ã‚Â»Ã‚Â­ lÃƒÆ’Ã‚Â½ StudyLoad
                    OOAPIStudyLoad studyLoad = OOAPIStudyLoad.builder()
                            .studyLoadUnit("TÃƒÆ’Ã‚Â­n chÃƒÂ¡Ã‚Â»Ã¢â‚¬Â°") // GiÃƒÂ¡Ã‚ÂºÃ‚Â£ Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¹nh
                            .value(getPickListValue(lfProg.getStudyLoad(), "name", null))
                            .build();

                    // XÃƒÂ¡Ã‚Â»Ã‚Â­ lÃƒÆ’Ã‚Â½ OtherCodes
                    List<Code> otherCodes = new java.util.ArrayList<>();
                    if (lfProg.getOtherCodes() != null && !lfProg.getOtherCodes().isEmpty()) {
                        otherCodes.add(Code.builder().codeType("legacyCode").code(lfProg.getOtherCodes()).build());
                    }
                    otherCodes.add(Code.builder().codeType("liferayId").code(String.valueOf(lfProg.getId())).build());

                    // XÃƒÂ¡Ã‚Â»Ã‚Â­ lÃƒÆ’Ã‚Â½ mÃƒÂ¡Ã‚ÂºÃ‚Â£ng picklist
                    String modeOfStudy = (lfProg.getModeOfStudyType() != null && !lfProg.getModeOfStudyType().isEmpty()) ?
                            getPickListValue(lfProg.getModeOfStudyType().get(0), "key", null) : null;
                    
                    List<String> modeOfDelivery = (lfProg.getModeOfDelivery() != null) ?
                            lfProg.getModeOfDelivery().stream()
                                .map(item -> getPickListValue(item, "key", null))
                                .collect(Collectors.toList()) : Collections.emptyList();

                    // XÃƒÂ¡Ã‚Â»Ã‚Â­ lÃƒÆ’Ã‚Â½ cÃƒÆ’Ã‚Â¡c trÃƒâ€ Ã‚Â°ÃƒÂ¡Ã‚Â»Ã‚Âng string -> List<LocalizedString>
                    List<LocalizedString> enrollment = wrapInLocalizedString(lfProg.getEnrollment());
                    List<LocalizedString> assessment = wrapInLocalizedString(lfProg.getAssessment());
                    List<LocalizedString> admissionReq = wrapInLocalizedString(lfProg.getAdmissionRequirements());
                    List<LocalizedString> qualificationReq = wrapInLocalizedString(lfProg.getQualificationRequirements());
                    
                    // XÃƒÂ¡Ã‚Â»Ã‚Â­ lÃƒÆ’Ã‚Â½ Liferay string -> OOAPI List<String>
                     List<String> resources = (lfProg.getResources() != null && !lfProg.getResources().isEmpty()) ?
                            Collections.singletonList(lfProg.getResources()) : Collections.emptyList();

                    // XÃƒÂ¡Ã‚Â»Ã‚Â­ lÃƒÆ’Ã‚Â½ learningOutcomes (String -> List<List<LocalizedString>>)
                    List<List<LocalizedString>> learningOutcomes = (lfProg.getLearningOutcomes() != null && !lfProg.getLearningOutcomes().isEmpty()) ?
                            Collections.singletonList(wrapInLocalizedString(lfProg.getLearningOutcomes())) : Collections.emptyList();

                    // XÃƒÂ¡Ã‚Â»Ã‚Â­ lÃƒÆ’Ã‚Â½ children
                     List<String> children = (lfProg.getProgramChildrenERC() != null && !lfProg.getProgramChildrenERC().isEmpty()) ?
                            Collections.singletonList(lfProg.getProgramChildrenERC()) : Collections.emptyList();

                    // XÃƒÂ¡Ã‚Â»Ã‚Â­ lÃƒÆ’Ã‚Â½ consumers - TÃƒÂ¡Ã‚ÂºÃ‚Â¡o consumer mÃƒÂ¡Ã‚ÂºÃ‚Â«u tÃƒÂ¡Ã‚Â»Ã‚Â« dÃƒÂ¡Ã‚Â»Ã‚Â¯ liÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¡u program
                    List<Consumer> consumers = buildConsumers(lfProg);

                    return OOAPIProgram.builder()
                            .programId(lfProg.getExternalReferenceCode())
                            .primaryCode(primaryCode)
                            .programType(getPickListValue(lfProg.getProgramType(), "key", "program"))
                            .name(names)
                            .abbreviation(lfProg.getAbbreviation())
                            .description(descriptions)
                            .teachingLanguage(lfProg.getTeachingLanguage())
                            .studyLoad(studyLoad)
                            .qualificationAwarded(getPickListValue(lfProg.getQualificationAwarded(), "name", null))
                            .modeOfStudy(modeOfStudy)
                            .modeOfDelivery(modeOfDelivery)
                            .duration(lfProg.getDuration())
                            .firstStartDate(lfProg.getFirstStartDate())
                            .levelOfQualification(getPickListValue(lfProg.getLevelOfQualification(), "name", null))
                            .level(getPickListValue(lfProg.getLevel(), "key", null))
                            .sector(getPickListValue(lfProg.getSector(), "name", null))
                            .fieldsOfStudy(lfProg.getFieldsOfStudy())
                            .enrollment(enrollment)
                            .resources(resources)
                            .learningOutcomes(learningOutcomes)
                            .assessment(assessment)
                            .admissionRequirements(admissionReq)
                            .qualificationRequirements(qualificationReq)
                            .link(lfProg.getLink())
                            .educationSpecification(lfProg.getEducationSpecificationERC())
                            .otherCodes(otherCodes)
                            .addresses(ooapiAddresses) // GÃƒÂ¡Ã‚ÂºÃ‚Â¯n danh sÃƒÆ’Ã‚Â¡ch address Ãƒâ€žÃ¢â‚¬ËœÃƒÆ’Ã‚Â£ xÃƒÂ¡Ã‚Â»Ã‚Â­ lÃƒÆ’Ã‚Â½
                            .children(children)
                            .organization(lfProg.getOrganizationERC())
                            // CÃƒÆ’Ã‚Â¡c trÃƒâ€ Ã‚Â°ÃƒÂ¡Ã‚Â»Ã‚Âng khÃƒÆ’Ã‚Â´ng cÃƒÆ’Ã‚Â³ dÃƒÂ¡Ã‚Â»Ã‚Â¯ liÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¡u
                            .parent(null) 
                            .coordinators(Collections.emptyList())
                            .consumers(consumers) // GÃƒÂ¡Ã‚ÂºÃ‚Â¯n consumer Ãƒâ€žÃ¢â‚¬ËœÃƒÆ’Ã‚Â£ xÃƒÂ¡Ã‚Â»Ã‚Â­ lÃƒÆ’Ã‚Â½
                            .ext(new HashMap<>())
                            // NgÃƒÆ’Ã‚Â y hÃƒÂ¡Ã‚Â»Ã‚Â£p lÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¡
                            .validFrom(lfProg.getValidFrom())
                            .validTo(lfProg.getValidTo())
                            .timelineOverrides(includeTimelineOverrides ? timelineOverrides : null) // ChÃƒÂ¡Ã‚Â»Ã¢â‚¬Â° gÃƒÂ¡Ã‚ÂºÃ‚Â¯n nÃƒÂ¡Ã‚ÂºÃ‚Â¿u Ãƒâ€žÃ¢â‚¬ËœÃƒâ€ Ã‚Â°ÃƒÂ¡Ã‚Â»Ã‚Â£c yÃƒÆ’Ã‚Âªu cÃƒÂ¡Ã‚ÂºÃ‚Â§u
                            .build();
                });
    }

    /**
     * ChuyÃƒÂ¡Ã‚Â»Ã†â€™n Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¢i mÃƒÂ¡Ã‚Â»Ã¢â€žÂ¢t LiferayAddress thÃƒÆ’Ã‚Â nh OOAPIAddress
     * HÃƒÆ’Ã‚Â m nÃƒÆ’Ã‚Â y gÃƒÂ¡Ã‚Â»Ã‚Âi API Geolocation
     */
    private Mono<OOAPIAddress> transformSingleAddress(LiferayAddress lfAddr) {
        log.debug("Transforming address for ID: {}", lfAddr.getId());

        // BÃƒâ€ Ã‚Â°ÃƒÂ¡Ã‚Â»Ã¢â‚¬Âºc 1: GÃƒÂ¡Ã‚Â»Ã‚Âi API lÃƒÂ¡Ã‚ÂºÃ‚Â¥y Geolocation (giÃƒÂ¡Ã‚ÂºÃ‚Â£ sÃƒÂ¡Ã‚Â»Ã‚Â­ chÃƒÂ¡Ã‚Â»Ã¢â‚¬Â° lÃƒÂ¡Ã‚ÂºÃ‚Â¥y 1)
        Mono<LiferayGeolocation> geolocationMono = liferayService.getGeolocationsForAddress(lfAddr.getId())
                .map(geoResponse -> {
                    if (geoResponse.getItems() != null && !geoResponse.getItems().isEmpty()) {
                        return geoResponse.getItems().get(0); // LÃƒÂ¡Ã‚ÂºÃ‚Â¥y cÃƒÆ’Ã‚Â¡i Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚ÂºÃ‚Â§u tiÃƒÆ’Ã‚Âªn
                    }
                    return null; // KhÃƒÆ’Ã‚Â´ng tÃƒÆ’Ã‚Â¬m thÃƒÂ¡Ã‚ÂºÃ‚Â¥y
                });

        // BÃƒâ€ Ã‚Â°ÃƒÂ¡Ã‚Â»Ã¢â‚¬Âºc 2: ChÃƒÂ¡Ã‚Â»Ã‚Â lÃƒÂ¡Ã‚ÂºÃ‚Â¥y Geolocation xong, sau Ãƒâ€žÃ¢â‚¬ËœÃƒÆ’Ã‚Â³ build OOAPIAddress
        return geolocationMono.map(lfGeo -> {
            
            GeoLocation ooapiGeo = null;
            if (lfGeo != null && lfGeo.getLatitude() != null && lfGeo.getLongtituede() != null) {
                ooapiGeo = GeoLocation.builder()
                        .latitude(lfGeo.getLatitude())
                        .longitude(lfGeo.getLongtituede()) // ChÃƒÆ’Ã‚Âº ÃƒÆ’Ã‚Â½ lÃƒÂ¡Ã‚Â»Ã¢â‚¬â€i chÃƒÆ’Ã‚Â­nh tÃƒÂ¡Ã‚ÂºÃ‚Â£ tÃƒÂ¡Ã‚Â»Ã‚Â« Liferay
                        .build();
            }

            // LÃƒÂ¡Ã‚ÂºÃ‚Â¥y addressType tÃƒÂ¡Ã‚Â»Ã‚Â« picklist key
            String addrType = getPickListValue(lfAddr.getType(), "key", "postal");
            
            // XÃƒÂ¡Ã‚Â»Ã‚Â­ lÃƒÆ’Ã‚Â½ 'additional' vÃƒÆ’Ã‚Â  'hamletArea'
            List<LocalizedString> additionalStrings = new java.util.ArrayList<>();
            if(lfAddr.getAdditional() != null && !lfAddr.getAdditional().isEmpty()) {
                additionalStrings.add(LocalizedString.builder().language("vi-VN").value(lfAddr.getAdditional()).build());
            }
            if(lfAddr.getHamletArea() != null && !lfAddr.getHamletArea().isEmpty()) {
                 additionalStrings.add(LocalizedString.builder().language("vi-VN-hamlet").value(lfAddr.getHamletArea()).build());
            }

            return OOAPIAddress.builder()
                    .addressType(addrType)
                    .street(lfAddr.getStreet())
                    .streetNumber(lfAddr.getStreetNumber() != null ? lfAddr.getStreetNumber().toString() : null)
                    .additional(additionalStrings)
                    .postalCode(lfAddr.getPostalCode())
                    .city(lfAddr.getCity())
                    .countryCode(lfAddr.getCountryCode())
                    .geolocation(ooapiGeo) // GÃƒÂ¡Ã‚ÂºÃ‚Â¯n geolocation Ãƒâ€žÃ¢â‚¬ËœÃƒÆ’Ã‚Â£ xÃƒÂ¡Ã‚Â»Ã‚Â­ lÃƒÆ’Ã‚Â½
                    .ext(new HashMap<>())
                    .build();
        });
    }

    /**
     * XÃƒÆ’Ã‚Â¢y dÃƒÂ¡Ã‚Â»Ã‚Â±ng response OOAPI hoÃƒÆ’Ã‚Â n chÃƒÂ¡Ã‚Â»Ã¢â‚¬Â°nh vÃƒÂ¡Ã‚Â»Ã¢â‚¬Âºi phÃƒÆ’Ã‚Â¢n trang
     */
    private OOAPIProgramResponse buildResponse(int pageNumber, int pageSize, int totalPages, 
                                                 int totalCount, List<OOAPIProgram> items) {
        return OOAPIProgramResponse.builder()
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .totalPages(totalPages)
                .hasNextPage(pageNumber < totalPages)
                .hasPreviousPage(pageNumber > 1)
                .items(items)
                .ext(new HashMap<>())
                .build();
    }

    /**
     * XÃƒÆ’Ã‚Â¢y dÃƒÂ¡Ã‚Â»Ã‚Â±ng response OOAPI rÃƒÂ¡Ã‚Â»Ã¢â‚¬â€ng
     */
    private OOAPIProgramResponse buildEmptyResponse(int pageNumber, int pageSize) {
        return OOAPIProgramResponse.builder()
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .totalPages(0)
                .hasNextPage(false)
                .hasPreviousPage(false)
                .items(Collections.emptyList())
                .ext(new HashMap<>())
                .build();
    }

    /**
     * LÃƒÂ¡Ã‚ÂºÃ‚Â¥y giÃƒÆ’Ã‚Â¡ trÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¹ tÃƒÂ¡Ã‚Â»Ã‚Â« Picklist (Map)
     */
    private String getPickListValue(Map<String, String> picklist, String preferredKey, String defaultValue) {
        if (picklist == null) return defaultValue;
        String value = picklist.get(preferredKey);
        return (value != null && !value.isEmpty()) ? value : defaultValue;
    }

    /**
     * GÃƒÆ’Ã‚Â³i mÃƒÂ¡Ã‚Â»Ã¢â€žÂ¢t String Ãƒâ€žÃ¢â‚¬ËœÃƒâ€ Ã‚Â¡n giÃƒÂ¡Ã‚ÂºÃ‚Â£n thÃƒÆ’Ã‚Â nh List<LocalizedString>
     */
    private List<LocalizedString> wrapInLocalizedString(String value) {
        if (value == null || value.isEmpty()) {
            return Collections.emptyList();
        }
        return Collections.singletonList(
                LocalizedString.builder().language("vi-VN").value(value).build()
        );
    }

    /**
     * XÃƒÆ’Ã‚Â¢y dÃƒÂ¡Ã‚Â»Ã‚Â±ng danh sÃƒÆ’Ã‚Â¡ch Consumer tÃƒÂ¡Ã‚Â»Ã‚Â« dÃƒÂ¡Ã‚Â»Ã‚Â¯ liÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¡u Liferay Program
     * Theo mÃƒÂ¡Ã‚ÂºÃ‚Â«u OOAPI, consumer chÃƒÂ¡Ã‚Â»Ã‚Â©a thÃƒÆ’Ã‚Â´ng tin RIO
     */
    private List<Consumer> buildConsumers(LiferayProgram lfProg) {
        // NÃƒÂ¡Ã‚ÂºÃ‚Â¿u khÃƒÆ’Ã‚Â´ng cÃƒÆ’Ã‚Â³ dÃƒÂ¡Ã‚Â»Ã‚Â¯ liÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¡u consumer trong Liferay, trÃƒÂ¡Ã‚ÂºÃ‚Â£ vÃƒÂ¡Ã‚Â»Ã‚Â list rÃƒÂ¡Ã‚Â»Ã¢â‚¬â€ng
        if (lfProg.getConsumers() == null || lfProg.getConsumers().isEmpty()) {
            return Collections.emptyList();
        }

        // TÃƒÂ¡Ã‚ÂºÃ‚Â¡o consumer mÃƒÂ¡Ã‚ÂºÃ‚Â«u cho RIO
        // Trong thÃƒÂ¡Ã‚Â»Ã‚Â±c tÃƒÂ¡Ã‚ÂºÃ‚Â¿, bÃƒÂ¡Ã‚ÂºÃ‚Â¡n cÃƒÆ’Ã‚Â³ thÃƒÂ¡Ã‚Â»Ã†â€™ parse JSON tÃƒÂ¡Ã‚Â»Ã‚Â« field consumers cÃƒÂ¡Ã‚Â»Ã‚Â§a Liferay
        // hoÃƒÂ¡Ã‚ÂºÃ‚Â·c map tÃƒÂ¡Ã‚Â»Ã‚Â« cÃƒÆ’Ã‚Â¡c trÃƒâ€ Ã‚Â°ÃƒÂ¡Ã‚Â»Ã‚Âng khÃƒÆ’Ã‚Â¡c
        Consumer rioConsumer = Consumer.builder()
                .consumerKey("rio")
                .educationOffererCode(lfProg.getProgramID()) // SÃƒÂ¡Ã‚Â»Ã‚Â­ dÃƒÂ¡Ã‚Â»Ã‚Â¥ng programID lÃƒÆ’Ã‚Â m code
                .educationLocationCode(lfProg.getOrganizationERC()) // SÃƒÂ¡Ã‚Â»Ã‚Â­ dÃƒÂ¡Ã‚Â»Ã‚Â¥ng org ERC
                .jointPartnerCodes(Collections.emptyList())
                .foreignPartners(Collections.emptyList())
                .deficiency("deficiencies") // GiÃƒÆ’Ã‚Â¡ trÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¹ mÃƒÂ¡Ã‚ÂºÃ‚Â·c Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¹nh
                .requirementsActivities("requirements") // GiÃƒÆ’Ã‚Â¡ trÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¹ mÃƒÂ¡Ã‚ÂºÃ‚Â·c Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¹nh
                .propaedeuticPhase("no_propaedeutic_phase") // GiÃƒÆ’Ã‚Â¡ trÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¹ mÃƒÂ¡Ã‚ÂºÃ‚Â·c Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¹nh
                .studyChoiceCheck("no_study_choice_check") // GiÃƒÆ’Ã‚Â¡ trÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¹ mÃƒÂ¡Ã‚ÂºÃ‚Â·c Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¹nh
                .acceleratedRoute("accelerated_route") // GiÃƒÆ’Ã‚Â¡ trÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¹ mÃƒÂ¡Ã‚ÂºÃ‚Â·c Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¹nh
                .lastStartDate(lfProg.getValidTo()) // SÃƒÂ¡Ã‚Â»Ã‚Â­ dÃƒÂ¡Ã‚Â»Ã‚Â¥ng validTo lÃƒÆ’Ã‚Â m lastStartDate
                .teachingLanguages(lfProg.getTeachingLanguage() != null ? 
                    Collections.singletonList(lfProg.getTeachingLanguage()) : Collections.emptyList())
                .build();

        return Collections.singletonList(rioConsumer);
    }

    /**
     * Apply tÃƒÂ¡Ã‚ÂºÃ‚Â¥t cÃƒÂ¡Ã‚ÂºÃ‚Â£ cÃƒÆ’Ã‚Â¡c filters tÃƒÂ¡Ã‚Â»Ã‚Â« query parameters
     */
    private List<OOAPIProgram> applyFilters(List<OOAPIProgram> programs, ProgramQueryParams params) {
        return programs.stream()
                .filter(program -> filterByPrimaryCode(program, params.getPrimaryCode()))
                .filter(program -> filterByConsumer(program, params.getConsumer()))
                .filter(program -> filterBySearchTerm(program, params.getQ()))
                .filter(program -> filterByTeachingLanguage(program, params.getTeachingLanguage()))
                .filter(program -> filterByProgramType(program, params.getProgramType()))
                .filter(program -> filterByQualificationAwarded(program, params.getQualificationAwarded()))
                .filter(program -> filterByLevelOfQualification(program, params.getLevelOfQualification()))
                .filter(program -> filterBySector(program, params.getSector()))
                .filter(program -> filterByFieldsOfStudy(program, params.getFieldsOfStudy()))
                .collect(Collectors.toList());
    }

    /**
     * Filter by primaryCode (exact match)
     */
    private boolean filterByPrimaryCode(OOAPIProgram program, String primaryCode) {
        if (primaryCode == null || primaryCode.isEmpty()) {
            return true;
        }
        return program.getPrimaryCode() != null && 
               primaryCode.equalsIgnoreCase(program.getPrimaryCode().getCode());
    }

    /**
     * Filter by consumer key
     */
    private boolean filterByConsumer(OOAPIProgram program, String consumer) {
        if (consumer == null || consumer.isEmpty()) {
            return true;
        }
        if (program.getConsumers() == null || program.getConsumers().isEmpty()) {
            return false;
        }
        return program.getConsumers().stream()
                .anyMatch(c -> consumer.equalsIgnoreCase(c.getConsumerKey()));
    }

    /**
     * Filter by search term (q) - tÃƒÆ’Ã‚Â¬m trong name, abbreviation, description
     * Exact partial match, case insensitive
     */
    private boolean filterBySearchTerm(OOAPIProgram program, String q) {
        if (q == null || q.isEmpty()) {
            return true;
        }
        String searchTerm = q.toLowerCase();
        
        // Search in name
        if (program.getName() != null) {
            for (LocalizedString name : program.getName()) {
                if (name.getValue() != null && name.getValue().toLowerCase().contains(searchTerm)) {
                    return true;
                }
            }
        }
        
        // Search in abbreviation
        if (program.getAbbreviation() != null && 
            program.getAbbreviation().toLowerCase().contains(searchTerm)) {
            return true;
        }
        
        // Search in description
        if (program.getDescription() != null) {
            for (LocalizedString desc : program.getDescription()) {
                if (desc.getValue() != null && desc.getValue().toLowerCase().contains(searchTerm)) {
                    return true;
                }
            }
        }
        
        return false;
    }

    /**
     * Filter by teaching language (exact match, case insensitive)
     */
    private boolean filterByTeachingLanguage(OOAPIProgram program, String teachingLanguage) {
        if (teachingLanguage == null || teachingLanguage.isEmpty()) {
            return true;
        }
        return program.getTeachingLanguage() != null && 
               teachingLanguage.equalsIgnoreCase(program.getTeachingLanguage());
    }

    /**
     * Filter by program type (exact match, case insensitive)
     */
    private boolean filterByProgramType(OOAPIProgram program, String programType) {
        if (programType == null || programType.isEmpty()) {
            return true;
        }
        return program.getProgramType() != null && 
               programType.equalsIgnoreCase(program.getProgramType());
    }

    /**
     * Filter by qualification awarded (exact match, case insensitive)
     */
    private boolean filterByQualificationAwarded(OOAPIProgram program, String qualificationAwarded) {
        if (qualificationAwarded == null || qualificationAwarded.isEmpty()) {
            return true;
        }
        return program.getQualificationAwarded() != null && 
               qualificationAwarded.equalsIgnoreCase(program.getQualificationAwarded());
    }

    /**
     * Filter by level of qualification (exact match)
     */
    private boolean filterByLevelOfQualification(OOAPIProgram program, String levelOfQualification) {
        if (levelOfQualification == null || levelOfQualification.isEmpty()) {
            return true;
        }
        return program.getLevelOfQualification() != null && 
               levelOfQualification.equals(program.getLevelOfQualification());
    }

    /**
     * Filter by sector (exact match, case insensitive)
     */
    private boolean filterBySector(OOAPIProgram program, String sector) {
        if (sector == null || sector.isEmpty()) {
            return true;
        }
        return program.getSector() != null && 
               sector.equalsIgnoreCase(program.getSector());
    }

    /**
     * Filter by fields of study (partial match, case insensitive)
     */
    private boolean filterByFieldsOfStudy(OOAPIProgram program, String fieldsOfStudy) {
        if (fieldsOfStudy == null || fieldsOfStudy.isEmpty()) {
            return true;
        }
        return program.getFieldsOfStudy() != null && 
               program.getFieldsOfStudy().toLowerCase().contains(fieldsOfStudy.toLowerCase());
    }

    /**
     * Apply sorting theo cÃƒÆ’Ã‚Â¡c attributes
     * Support: programId, name, -programId (descending), -name (descending)
     */
    private List<OOAPIProgram> applySorting(List<OOAPIProgram> programs, String[] sortParams) {
        if (sortParams == null || sortParams.length == 0) {
            // Default sort by name ascending
            return programs.stream()
                    .sorted(Comparator.comparing(this::getProgramName, String.CASE_INSENSITIVE_ORDER))
                    .collect(Collectors.toList());
        }

        List<OOAPIProgram> sorted = new ArrayList<>(programs);
        
        // Process sort parameters from right to left (last has highest priority)
        for (int i = sortParams.length - 1; i >= 0; i--) {
            String sortParam = sortParams[i];
            boolean descending = sortParam.startsWith("-");
            String attribute = descending ? sortParam.substring(1) : sortParam;
            
            Comparator<OOAPIProgram> comparator = getComparator(attribute);
            if (comparator != null) {
                if (descending) {
                    comparator = comparator.reversed();
                }
                sorted.sort(comparator);
            }
        }
        
        return sorted;
    }

    /**
     * Get comparator cho attribute
     */
    private Comparator<OOAPIProgram> getComparator(String attribute) {
        switch (attribute.toLowerCase()) {
            case "programid":
                return Comparator.comparing(OOAPIProgram::getProgramId, 
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            case "name":
                return Comparator.comparing(this::getProgramName, 
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            default:
                log.warn("ÃƒÂ¢Ã…Â¡Ã‚Â ÃƒÂ¯Ã‚Â¸Ã‚Â Unknown sort attribute: {}. Ignoring.", attribute);
                return null;
        }
    }

    /**
     * Helper Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã†â€™ lÃƒÂ¡Ã‚ÂºÃ‚Â¥y program name (first value)
     */
    private String getProgramName(OOAPIProgram program) {
        if (program.getName() == null || program.getName().isEmpty()) {
            return "";
        }
        return program.getName().get(0).getValue();
    }

    /**
     * ChuyÃƒÂ¡Ã‚Â»Ã†â€™n Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¢i LiferayTimelineOverride sang OOAPI TimelineOverride
     * Timeline override chÃƒÂ¡Ã‚Â»Ã‚Â©a validFrom, validTo vÃƒÆ’Ã‚Â  toÃƒÆ’Ã‚Â n bÃƒÂ¡Ã‚Â»Ã¢â€žÂ¢ dÃƒÂ¡Ã‚Â»Ã‚Â¯ liÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¡u program (nested)
     * 
     * @param lfTimeline Timeline override tÃƒÂ¡Ã‚Â»Ã‚Â« Liferay
     * @param lfProg Program gÃƒÂ¡Ã‚Â»Ã¢â‚¬Ëœc Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã†â€™ tÃƒÂ¡Ã‚ÂºÃ‚Â¡o nested program data
     */
    private Mono<vn.edu.ctu.unified_ooapi_gateway.dto.program.ooapi.TimelineOverride> transformTimelineOverride(
            vn.edu.ctu.unified_ooapi_gateway.dto.program.liferay.LiferayTimelineOverride lfTimeline, 
            vn.edu.ctu.unified_ooapi_gateway.dto.program.liferay.LiferayProgram lfProg) {
        
        log.debug("Transforming timeline override: validFrom={}, validTo={}", 
                lfTimeline.getValidFrom(), lfTimeline.getValidTo());
        
        // Transform program data (khÃƒÆ’Ã‚Â´ng bao gÃƒÂ¡Ã‚Â»Ã¢â‚¬Å“m timeline overrides Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã†â€™ trÃƒÆ’Ã‚Â¡nh Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¡ quy vÃƒÆ’Ã‚Â´ hÃƒÂ¡Ã‚ÂºÃ‚Â¡n)
        return transformSingleProgram(lfProg, false)
                .map(ooapiProgram -> {
                    // XÃƒÆ’Ã‚Â³a timeline overrides tÃƒÂ¡Ã‚Â»Ã‚Â« nested program Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã†â€™ trÃƒÆ’Ã‚Â¡nh Ãƒâ€žÃ¢â‚¬ËœÃƒÂ¡Ã‚Â»Ã¢â‚¬Â¡ quy
                    ooapiProgram.setTimelineOverrides(null);
                    
                    return vn.edu.ctu.unified_ooapi_gateway.dto.program.ooapi.TimelineOverride.builder()
                            .validFrom(lfTimeline.getValidFrom())
                            .validTo(lfTimeline.getValidTo())
                            .program(ooapiProgram)
                            .build();
                });
    }

    /**
     * LÃƒÂ¡Ã‚ÂºÃ‚Â¥y mÃƒÂ¡Ã‚Â»Ã¢â€žÂ¢t program cÃƒÂ¡Ã‚Â»Ã‚Â¥ thÃƒÂ¡Ã‚Â»Ã†â€™ theo programId (externalReferenceCode)
     * 
     * @param programId External Reference Code cÃƒÂ¡Ã‚Â»Ã‚Â§a program
     * @param includeTimelineOverrides CÃƒÆ’Ã‚Â³ bao gÃƒÂ¡Ã‚Â»Ã¢â‚¬Å“m timeline overrides hay khÃƒÆ’Ã‚Â´ng
     */
    public Mono<OOAPIProgram> getProgramById(String programId, boolean includeTimelineOverrides) {
        log.info("ÃƒÂ°Ã…Â¸Ã¢â‚¬ÂÃ‚Â Fetching program by ID: {} (includeTimelineOverrides={})", programId, includeTimelineOverrides);
        
        return liferayService.getPrograms()
                .flatMap(liferayResp -> {
                    if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("ÃƒÂ¢Ã…Â¡Ã‚Â ÃƒÂ¯Ã‚Â¸Ã‚Â No programs found in Liferay");
                        return Mono.error(new RuntimeException("Program not found with ID: " + programId));
                    }
                    
                    // TÃƒÆ’Ã‚Â¬m program vÃƒÂ¡Ã‚Â»Ã¢â‚¬Âºi programId tÃƒâ€ Ã‚Â°Ãƒâ€ Ã‚Â¡ng ÃƒÂ¡Ã‚Â»Ã‚Â©ng
                    return Flux.fromIterable(liferayResp.getItems())
                            .filter(lfProg -> programId.equals(lfProg.getExternalReferenceCode()))
                            .next()
                            .switchIfEmpty(Mono.error(new RuntimeException("Program not found with ID: " + programId)))
                            .flatMap(lfProg -> transformSingleProgram(lfProg, includeTimelineOverrides));
                });
    }
}