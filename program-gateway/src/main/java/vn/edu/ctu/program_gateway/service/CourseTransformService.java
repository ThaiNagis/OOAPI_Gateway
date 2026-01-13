package vn.edu.ctu.program_gateway.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.edu.ctu.program_gateway.dto.liferay.*;
import vn.edu.ctu.program_gateway.dto.ooapi.*;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CourseTransformService {

    private final LiferayService liferayService;

    /**
     * Lấy danh sách courses cho một program và transform sang OOAPI format
     * 
     * @param programId ID của program (externalReferenceCode)
     * @param pageNumber Số trang (bắt đầu từ 1)
     * @param pageSize Kích thước trang
     */
    public Mono<OOAPICourseResponse> getCoursesForProgram(String programId, int pageNumber, int pageSize) {
        log.info("🔍 Fetching courses for program ID: {} (page={}, size={})", programId, pageNumber, pageSize);
        
        // Bước 1: Lấy program để có được numeric ID
        return liferayService.getPrograms()
                .flatMap(liferayResp -> {
                    if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("⚠️ No programs found in Liferay");
                        return Mono.just(buildEmptyResponse(pageNumber, pageSize));
                    }
                    
                    log.info("📋 Total programs from Liferay: {}", liferayResp.getItems().size());
                    
                    // Tìm program với programId tương ứng
                    return Flux.fromIterable(liferayResp.getItems())
                            .doOnNext(lfProg -> log.debug("Checking program: ERC={}, ID={}", 
                                    lfProg.getExternalReferenceCode(), lfProg.getId()))
                            .filter(lfProg -> programId.equals(lfProg.getExternalReferenceCode()))
                            .next()
                            .switchIfEmpty(Mono.error(new RuntimeException("Program not found with ID: " + programId)))
                            .flatMap(lfProg -> {
                                log.info("✅ Found program: ERC={}, numeric ID={}, name={}", 
                                        lfProg.getExternalReferenceCode(), lfProg.getId(), lfProg.getName());
                                
                                // Bước 2: Lấy courses cho program này
                                return liferayService.getCoursesForProgram(lfProg.getId())
                                        .flatMap(courseResp -> {
                                            log.info("📥 Course response received: totalCount={}, pageSize={}, items={}", 
                                                    courseResp.getTotalCount(), 
                                                    courseResp.getPageSize(),
                                                    courseResp.getItems() != null ? courseResp.getItems().size() : "null");
                                            
                                            if (courseResp.getItems() == null || courseResp.getItems().isEmpty()) {
                                                log.info("ℹ️ No courses found for program: {}", programId);
                                                return Mono.just(buildEmptyResponse(pageNumber, pageSize));
                                            }
                                            
                                            log.info("📦 Received {} course items from Liferay. Processing...", 
                                                    courseResp.getItems().size());
                                            
                                            // Bước 3: Transform từng course
                                            return Flux.fromIterable(courseResp.getItems())
                                                    .flatMap(lfCourse -> transformSingleCourse(lfCourse, programId))
                                                    .collectList()
                                                    .map(ooapiCourses -> {
                                                        log.info("✅ Successfully transformed {} course items.", ooapiCourses.size());
                                                        
                                                        // Apply pagination
                                                        int totalItems = ooapiCourses.size();
                                                        int totalPages = (int) Math.ceil((double) totalItems / pageSize);
                                                        int fromIndex = (pageNumber - 1) * pageSize;
                                                        int toIndex = Math.min(fromIndex + pageSize, totalItems);
                                                        
                                                        List<OOAPICourse> paginatedItems = fromIndex < totalItems 
                                                            ? ooapiCourses.subList(fromIndex, toIndex) 
                                                            : Collections.emptyList();
                                                        
                                                        return buildResponse(pageNumber, pageSize, totalPages, paginatedItems);
                                                    });
                                        });
                            });
                });
    }

    /**
     * Transform một LiferayCourse thành OOAPICourse
     */
    private Mono<OOAPICourse> transformSingleCourse(LiferayCourse lfCourse, String programId) {
        log.debug("Transforming course: '{}' (ID: {})", lfCourse.getName(), lfCourse.getId());

        // Bước 1: Gọi API để lấy danh sách Address cho Organization
        Mono<List<OOAPIAddress>> ooapiAddressesMono = liferayService.getAddressesForOrganization(lfCourse.getRCoursesCOrganizationId())
                .flatMap(addressResponse -> {
                    if (addressResponse.getItems() == null || addressResponse.getItems().isEmpty()) {
                        log.debug("No addresses found for org ID {}", lfCourse.getRCoursesCOrganizationId());
                        return Mono.just(Collections.<OOAPIAddress>emptyList());
                    }
                    // Với mỗi address, gọi thêm geolocation
                    return Flux.fromIterable(addressResponse.getItems())
                            .flatMap(this::transformSingleAddress)
                            .collectList();
                });

        // Bước 2: Chờ lấy Address xong, sau đó build OOAPICourse
        return ooapiAddressesMono.map(ooapiAddresses -> {
            
            // Xây dựng các trường đơn giản
            PrimaryCode primaryCode = PrimaryCode.builder()
                    .codeType("identifier")
                    .code(getPickListValue(lfCourse.getPrimaryCode(), "key", lfCourse.getCourseID()))
                    .build();

            List<LocalizedString> names = Collections.singletonList(
                    LocalizedString.builder().language("vi-VN").value(lfCourse.getName()).build()
            );

            List<LocalizedString> descriptions = Collections.singletonList(
                    LocalizedString.builder().language("vi-VN").value(lfCourse.getDescription()).build()
            );

            // Xử lý StudyLoad
            OOAPIStudyLoad studyLoad = OOAPIStudyLoad.builder()
                    .studyLoadUnit("Tín chỉ")
                    .value(getPickListValue(lfCourse.getStudyLoad(), "name", null))
                    .build();

            // Xử lý modeOfDelivery
            List<String> modeOfDelivery = (lfCourse.getModesOfDelivery() != null) ?
                    lfCourse.getModesOfDelivery().stream()
                        .map(item -> getPickListValue(item, "key", null))
                        .collect(Collectors.toList()) : Collections.emptyList();

            // Xử lý các trường string -> List<LocalizedString>
            List<LocalizedString> enrollment = wrapInLocalizedString(lfCourse.getEnrollment());
            List<LocalizedString> assessment = wrapInLocalizedString(lfCourse.getAssessment());
            List<LocalizedString> admissionReq = wrapInLocalizedString(lfCourse.getAdmissionRequiments());
            List<LocalizedString> qualificationReq = wrapInLocalizedString(lfCourse.getQualificationRequirements());
            
            // Xử lý resources
            List<String> resources = (lfCourse.getResources() != null && !lfCourse.getResources().isEmpty()) ?
                    Collections.singletonList(lfCourse.getResources()) : Collections.emptyList();

            // Xử lý learningOutcomes (String -> List<List<LocalizedString>>)
            List<List<LocalizedString>> learningOutcomes = (lfCourse.getLearningOutcomes() != null && !lfCourse.getLearningOutcomes().isEmpty()) ?
                    Collections.singletonList(wrapInLocalizedString(lfCourse.getLearningOutcomes())) : Collections.emptyList();

            // Xử lý OtherCodes
            List<Code> otherCodes = new java.util.ArrayList<>();
            if (lfCourse.getOtherCodes() != null && !lfCourse.getOtherCodes().isEmpty()) {
                otherCodes.add(Code.builder().codeType("legacyCode").code(lfCourse.getOtherCodes()).build());
            }
            otherCodes.add(Code.builder().codeType("liferayId").code(String.valueOf(lfCourse.getId())).build());

            // Xử lý consumers - Tạo consumer mẫu từ dữ liệu course
            List<Consumer> consumers = buildConsumers(lfCourse);

            return OOAPICourse.builder()
                    .courseId(lfCourse.getExternalReferenceCode())
                    .primaryCode(primaryCode)
                    .name(names)
                    .abbreviation(lfCourse.getAbbreviation())
                    .studyLoad(studyLoad)
                    .modeOfDelivery(modeOfDelivery)
                    .duration(lfCourse.getDuration())
                    .firstStartDate(lfCourse.getFirstStartDate())
                    .description(descriptions)
                    .teachingLanguage(lfCourse.getTeachingLanguage())
                    .fieldsOfStudy(lfCourse.getFieldsOfStudy())
                    .learningOutcomes(learningOutcomes)
                    .admissionRequirements(admissionReq)
                    .qualificationRequirements(qualificationReq)
                    .level(getPickListValue(lfCourse.getLevel(), "key", null))
                    .enrollment(enrollment)
                    .resources(resources)
                    .assessment(assessment)
                    .link(lfCourse.getLink())
                    .educationSpecification(lfCourse.getRCourseCEducationSpecificationERC())
                    .addresses(ooapiAddresses)
                    .otherCodes(otherCodes)
                    .consumers(consumers)
                    .ext(new HashMap<>())
                    .programs(Collections.singletonList(programId)) // Link back to program
                    .coordinators(Collections.emptyList())
                    .organization(lfCourse.getRCoursesCOrganizationERC())
                    .validFrom(lfCourse.getValidFrom())
                    .validTo(lfCourse.getValidTo())
                    .build();
        });
    }

    /**
     * Chuyển đổi một LiferayAddress thành OOAPIAddress
     */
    private Mono<OOAPIAddress> transformSingleAddress(LiferayAddress lfAddr) {
        log.debug("Transforming address for ID: {}", lfAddr.getId());

        Mono<LiferayGeolocation> geolocationMono = liferayService.getGeolocationsForAddress(lfAddr.getId())
                .map(geoResponse -> {
                    if (geoResponse.getItems() != null && !geoResponse.getItems().isEmpty()) {
                        return geoResponse.getItems().get(0);
                    }
                    return null;
                });

        return geolocationMono.map(lfGeo -> {
            
            GeoLocation ooapiGeo = null;
            if (lfGeo != null && lfGeo.getLatitude() != null && lfGeo.getLongtituede() != null) {
                ooapiGeo = GeoLocation.builder()
                        .latitude(lfGeo.getLatitude())
                        .longitude(lfGeo.getLongtituede())
                        .build();
            }

            String addrType = getPickListValue(lfAddr.getType(), "key", "postal");
            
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
                    .geolocation(ooapiGeo)
                    .ext(new HashMap<>())
                    .build();
        });
    }

    /**
     * Xây dựng response OOAPI hoàn chỉnh với phân trang
     */
    private OOAPICourseResponse buildResponse(int pageNumber, int pageSize, int totalPages, 
                                               List<OOAPICourse> items) {
        return OOAPICourseResponse.builder()
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .hasNextPage(pageNumber < totalPages)
                .hasPreviousPage(pageNumber > 1)
                .totalPages(totalPages)
                .items(items)
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Xây dựng response OOAPI rỗng
     */
    private OOAPICourseResponse buildEmptyResponse(int pageNumber, int pageSize) {
        return OOAPICourseResponse.builder()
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
     * Xây dựng danh sách Consumer từ dữ liệu Liferay Course
     */
    private List<Consumer> buildConsumers(LiferayCourse lfCourse) {
        if (lfCourse.getConsumers() == null || lfCourse.getConsumers().isEmpty()) {
            return Collections.emptyList();
        }

        Consumer rioConsumer = Consumer.builder()
                .consumerKey("rio")
                .educationOffererCode(lfCourse.getCourseID())
                .educationLocationCode(lfCourse.getRCoursesCOrganizationERC())
                .jointPartnerCodes(Collections.emptyList())
                .foreignPartners(Collections.emptyList())
                .lastStartDate(lfCourse.getValidTo())
                .teachingLanguages(lfCourse.getTeachingLanguage() != null ? 
                    Collections.singletonList(lfCourse.getTeachingLanguage()) : Collections.emptyList())
                .build();

        return Collections.singletonList(rioConsumer);
    }
}
