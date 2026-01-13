package vn.edu.ctu.program_gateway.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.edu.ctu.program_gateway.dto.liferay.*;
import vn.edu.ctu.program_gateway.dto.ooapi.*;
import vn.edu.ctu.program_gateway.dto.request.ProgramQueryParams;

import java.util.*;
import java.util.stream.Collectors;
import java.util.Comparator;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransformService {

    private final LiferayService liferayService;

    /**
     * Chuyển đổi response từ Liferay sang chuẩn OOAPI với đầy đủ query parameters
     * 
     * @param params Query parameters cho filtering, sorting và pagination
     */
    public Mono<OOAPIProgramResponse> transformToOOAPI(ProgramQueryParams params) {
        log.info("🚀 Starting Program transformation to OOAPI with params: {}", params);
        return liferayService.getPrograms()
                .flatMap(liferayResp -> {
                    if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("⚠️ No programs received from Liferay.");
                        return Mono.just(buildEmptyResponse(params.getPageNumber(), params.getPageSize()));
                    }

                    log.info("📦 Received {} program items from Liferay. Processing...", liferayResp.getItems().size());

                    // Dùng Flux để xử lý bất đồng bộ từng item
                    return Flux.fromIterable(liferayResp.getItems())
                            .flatMap(this::transformSingleProgram)
                            .collectList()
                            .map(ooapiItems -> {
                                log.info("✅ Successfully transformed {} program items.", ooapiItems.size());
                                
                                // Apply filters
                                List<OOAPIProgram> filteredItems = applyFilters(ooapiItems, params);
                                log.info("🔍 After filtering: {} items", filteredItems.size());
                                
                                // Apply sorting
                                List<OOAPIProgram> sortedItems = applySorting(filteredItems, params.getSort());
                                log.info("🔀 After sorting: {} items", sortedItems.size());
                                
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
     * Chuyển đổi response từ Liferay sang chuẩn OOAPI (backward compatibility)
     * 
     * @param pageNumber Số trang (bắt đầu từ 1)
     * @param pageSize Kích thước trang
     */
    public Mono<OOAPIProgramResponse> transformToOOAPI(int pageNumber, int pageSize) {
        ProgramQueryParams params = ProgramQueryParams.builder()
                .pageNumber(pageNumber)
                .pageSize(pageSize)
                .build();
        return transformToOOAPI(params);
    }
    
    /**
     * Chuyển đổi response từ Liferay sang chuẩn OOAPI (không phân trang - cho backward compatibility)
     */
    public Mono<OOAPIProgramResponse> transformToOOAPI() {
        return transformToOOAPI(1, 20);
    }

    /**
     * Chuyển đổi một LiferayProgram thành OOAPIProgram
     * Đây là hàm tổng hợp API
     */
    private Mono<OOAPIProgram> transformSingleProgram(LiferayProgram lfProg) {
        return transformSingleProgram(lfProg, false);
    }

    /**
     * Chuyển đổi một LiferayProgram thành OOAPIProgram với tùy chọn bao gồm timelineOverrides
     * Đây là hàm tổng hợp API
     * 
     * @param lfProg LiferayProgram cần chuyển đổi
     * @param includeTimelineOverrides Có lấy timeline overrides hay không
     */
    private Mono<OOAPIProgram> transformSingleProgram(LiferayProgram lfProg, boolean includeTimelineOverrides) {
        log.debug("Transforming program: '{}' (ID: {})", lfProg.getName(), lfProg.getId());

        // Bước 1: Gọi API để lấy danh sách Address cho Organization
        Mono<List<OOAPIAddress>> ooapiAddressesMono = liferayService.getAddressesForOrganization(lfProg.getOrganizationId())
                .flatMap(addressResponse -> {
                    if (addressResponse.getItems() == null || addressResponse.getItems().isEmpty()) {
                        log.debug("No addresses found for org ID {}", lfProg.getOrganizationId());
                        return Mono.just(Collections.<OOAPIAddress>emptyList());
                    }
                    // Với mỗi address, gọi thêm geolocation
                    return Flux.fromIterable(addressResponse.getItems())
                            .flatMap(this::transformSingleAddress) // Hàm này gọi geolocation bên trong
                            .collectList();
                });

        // Bước 2: Lấy TimelineOverrides nếu cần
        Mono<List<vn.edu.ctu.program_gateway.dto.ooapi.TimelineOverride>> timelineOverridesMono = 
            includeTimelineOverrides ? 
                liferayService.getTimelineOverridesForProgram(lfProg.getId())
                    .flatMap(timelineResponse -> {
                        if (timelineResponse.getItems() == null || timelineResponse.getItems().isEmpty()) {
                            log.debug("No timeline overrides found for program ID {}", lfProg.getId());
                            return Mono.just(Collections.<vn.edu.ctu.program_gateway.dto.ooapi.TimelineOverride>emptyList());
                        }
                        // Transform mỗi timeline override thành OOAPI format
                        return Flux.fromIterable(timelineResponse.getItems())
                                .flatMap(lfTimeline -> transformTimelineOverride(lfTimeline, lfProg))
                                .collectList();
                    }) : 
                Mono.just(Collections.emptyList());

        // Bước 3: Chờ cả Address và TimelineOverrides xong, sau đó build OOAPIProgram
        return Mono.zip(ooapiAddressesMono, timelineOverridesMono)
                .map(tuple -> {
                    List<OOAPIAddress> ooapiAddresses = tuple.getT1();
                    List<vn.edu.ctu.program_gateway.dto.ooapi.TimelineOverride> timelineOverrides = tuple.getT2();
                    
                    // Xây dựng các trường đơn giản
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

                    // Xử lý StudyLoad
                    OOAPIStudyLoad studyLoad = OOAPIStudyLoad.builder()
                            .studyLoadUnit("Tín chỉ") // Giả định
                            .value(getPickListValue(lfProg.getStudyLoad(), "name", null))
                            .build();

                    // Xử lý OtherCodes
                    List<Code> otherCodes = new java.util.ArrayList<>();
                    if (lfProg.getOtherCodes() != null && !lfProg.getOtherCodes().isEmpty()) {
                        otherCodes.add(Code.builder().codeType("legacyCode").code(lfProg.getOtherCodes()).build());
                    }
                    otherCodes.add(Code.builder().codeType("liferayId").code(String.valueOf(lfProg.getId())).build());

                    // Xử lý mảng picklist
                    String modeOfStudy = (lfProg.getModeOfStudyType() != null && !lfProg.getModeOfStudyType().isEmpty()) ?
                            getPickListValue(lfProg.getModeOfStudyType().get(0), "key", null) : null;
                    
                    List<String> modeOfDelivery = (lfProg.getModeOfDelivery() != null) ?
                            lfProg.getModeOfDelivery().stream()
                                .map(item -> getPickListValue(item, "key", null))
                                .collect(Collectors.toList()) : Collections.emptyList();

                    // Xử lý các trường string -> List<LocalizedString>
                    List<LocalizedString> enrollment = wrapInLocalizedString(lfProg.getEnrollment());
                    List<LocalizedString> assessment = wrapInLocalizedString(lfProg.getAssessment());
                    List<LocalizedString> admissionReq = wrapInLocalizedString(lfProg.getAdmissionRequirements());
                    List<LocalizedString> qualificationReq = wrapInLocalizedString(lfProg.getQualificationRequirements());
                    
                    // Xử lý Liferay string -> OOAPI List<String>
                     List<String> resources = (lfProg.getResources() != null && !lfProg.getResources().isEmpty()) ?
                            Collections.singletonList(lfProg.getResources()) : Collections.emptyList();

                    // Xử lý learningOutcomes (String -> List<List<LocalizedString>>)
                    List<List<LocalizedString>> learningOutcomes = (lfProg.getLearningOutcomes() != null && !lfProg.getLearningOutcomes().isEmpty()) ?
                            Collections.singletonList(wrapInLocalizedString(lfProg.getLearningOutcomes())) : Collections.emptyList();

                    // Xử lý children
                     List<String> children = (lfProg.getProgramChildrenERC() != null && !lfProg.getProgramChildrenERC().isEmpty()) ?
                            Collections.singletonList(lfProg.getProgramChildrenERC()) : Collections.emptyList();

                    // Xử lý consumers - Tạo consumer mẫu từ dữ liệu program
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
                            .addresses(ooapiAddresses) // Gắn danh sách address đã xử lý
                            .children(children)
                            .organization(lfProg.getOrganizationERC())
                            // Các trường không có dữ liệu
                            .parent(null) 
                            .coordinators(Collections.emptyList())
                            .consumers(consumers) // Gắn consumer đã xử lý
                            .ext(new HashMap<>())
                            // Ngày hợp lệ
                            .validFrom(lfProg.getValidFrom())
                            .validTo(lfProg.getValidTo())
                            .timelineOverrides(includeTimelineOverrides ? timelineOverrides : null) // Chỉ gắn nếu được yêu cầu
                            .build();
                });
    }

    /**
     * Chuyển đổi một LiferayAddress thành OOAPIAddress
     * Hàm này gọi API Geolocation
     */
    private Mono<OOAPIAddress> transformSingleAddress(LiferayAddress lfAddr) {
        log.debug("Transforming address for ID: {}", lfAddr.getId());

        // Bước 1: Gọi API lấy Geolocation (giả sử chỉ lấy 1)
        Mono<LiferayGeolocation> geolocationMono = liferayService.getGeolocationsForAddress(lfAddr.getId())
                .map(geoResponse -> {
                    if (geoResponse.getItems() != null && !geoResponse.getItems().isEmpty()) {
                        return geoResponse.getItems().get(0); // Lấy cái đầu tiên
                    }
                    return null; // Không tìm thấy
                });

        // Bước 2: Chờ lấy Geolocation xong, sau đó build OOAPIAddress
        return geolocationMono.map(lfGeo -> {
            
            GeoLocation ooapiGeo = null;
            if (lfGeo != null && lfGeo.getLatitude() != null && lfGeo.getLongtituede() != null) {
                ooapiGeo = GeoLocation.builder()
                        .latitude(lfGeo.getLatitude())
                        .longitude(lfGeo.getLongtituede()) // Chú ý lỗi chính tả từ Liferay
                        .build();
            }

            // Lấy addressType từ picklist key
            String addrType = getPickListValue(lfAddr.getType(), "key", "postal");
            
            // Xử lý 'additional' và 'hamletArea'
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
                    .geolocation(ooapiGeo) // Gắn geolocation đã xử lý
                    .ext(new HashMap<>())
                    .build();
        });
    }

    /**
     * Xây dựng response OOAPI hoàn chỉnh với phân trang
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
     * Xây dựng response OOAPI rỗng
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
     * Lấy giá trị từ Picklist (Map)
     */
    private String getPickListValue(Map<String, String> picklist, String preferredKey, String defaultValue) {
        if (picklist == null) return defaultValue;
        String value = picklist.get(preferredKey);
        return (value != null && !value.isEmpty()) ? value : defaultValue;
    }

    /**
     * Gói một String đơn giản thành List<LocalizedString>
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
     * Xây dựng danh sách Consumer từ dữ liệu Liferay Program
     * Theo mẫu OOAPI, consumer chứa thông tin RIO
     */
    private List<Consumer> buildConsumers(LiferayProgram lfProg) {
        // Nếu không có dữ liệu consumer trong Liferay, trả về list rỗng
        if (lfProg.getConsumers() == null || lfProg.getConsumers().isEmpty()) {
            return Collections.emptyList();
        }

        // Tạo consumer mẫu cho RIO
        // Trong thực tế, bạn có thể parse JSON từ field consumers của Liferay
        // hoặc map từ các trường khác
        Consumer rioConsumer = Consumer.builder()
                .consumerKey("rio")
                .educationOffererCode(lfProg.getProgramID()) // Sử dụng programID làm code
                .educationLocationCode(lfProg.getOrganizationERC()) // Sử dụng org ERC
                .jointPartnerCodes(Collections.emptyList())
                .foreignPartners(Collections.emptyList())
                .deficiency("deficiencies") // Giá trị mặc định
                .requirementsActivities("requirements") // Giá trị mặc định
                .propaedeuticPhase("no_propaedeutic_phase") // Giá trị mặc định
                .studyChoiceCheck("no_study_choice_check") // Giá trị mặc định
                .acceleratedRoute("accelerated_route") // Giá trị mặc định
                .lastStartDate(lfProg.getValidTo()) // Sử dụng validTo làm lastStartDate
                .teachingLanguages(lfProg.getTeachingLanguage() != null ? 
                    Collections.singletonList(lfProg.getTeachingLanguage()) : Collections.emptyList())
                .build();

        return Collections.singletonList(rioConsumer);
    }

    /**
     * Apply tất cả các filters từ query parameters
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
     * Filter by search term (q) - tìm trong name, abbreviation, description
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
     * Apply sorting theo các attributes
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
                log.warn("⚠️ Unknown sort attribute: {}. Ignoring.", attribute);
                return null;
        }
    }

    /**
     * Helper để lấy program name (first value)
     */
    private String getProgramName(OOAPIProgram program) {
        if (program.getName() == null || program.getName().isEmpty()) {
            return "";
        }
        return program.getName().get(0).getValue();
    }

    /**
     * Chuyển đổi LiferayTimelineOverride sang OOAPI TimelineOverride
     * Timeline override chứa validFrom, validTo và toàn bộ dữ liệu program (nested)
     * 
     * @param lfTimeline Timeline override từ Liferay
     * @param lfProg Program gốc để tạo nested program data
     */
    private Mono<vn.edu.ctu.program_gateway.dto.ooapi.TimelineOverride> transformTimelineOverride(
            vn.edu.ctu.program_gateway.dto.liferay.LiferayTimelineOverride lfTimeline, 
            vn.edu.ctu.program_gateway.dto.liferay.LiferayProgram lfProg) {
        
        log.debug("Transforming timeline override: validFrom={}, validTo={}", 
                lfTimeline.getValidFrom(), lfTimeline.getValidTo());
        
        // Transform program data (không bao gồm timeline overrides để tránh đệ quy vô hạn)
        return transformSingleProgram(lfProg, false)
                .map(ooapiProgram -> {
                    // Xóa timeline overrides từ nested program để tránh đệ quy
                    ooapiProgram.setTimelineOverrides(null);
                    
                    return vn.edu.ctu.program_gateway.dto.ooapi.TimelineOverride.builder()
                            .validFrom(lfTimeline.getValidFrom())
                            .validTo(lfTimeline.getValidTo())
                            .program(ooapiProgram)
                            .build();
                });
    }

    /**
     * Lấy một program cụ thể theo programId (externalReferenceCode)
     * 
     * @param programId External Reference Code của program
     * @param includeTimelineOverrides Có bao gồm timeline overrides hay không
     */
    public Mono<OOAPIProgram> getProgramById(String programId, boolean includeTimelineOverrides) {
        log.info("🔍 Fetching program by ID: {} (includeTimelineOverrides={})", programId, includeTimelineOverrides);
        
        return liferayService.getPrograms()
                .flatMap(liferayResp -> {
                    if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("⚠️ No programs found in Liferay");
                        return Mono.error(new RuntimeException("Program not found with ID: " + programId));
                    }
                    
                    // Tìm program với programId tương ứng
                    return Flux.fromIterable(liferayResp.getItems())
                            .filter(lfProg -> programId.equals(lfProg.getExternalReferenceCode()))
                            .next()
                            .switchIfEmpty(Mono.error(new RuntimeException("Program not found with ID: " + programId)))
                            .flatMap(lfProg -> transformSingleProgram(lfProg, includeTimelineOverrides));
                });
    }
}