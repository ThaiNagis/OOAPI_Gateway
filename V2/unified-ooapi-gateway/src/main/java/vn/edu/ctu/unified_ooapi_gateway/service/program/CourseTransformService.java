package vn.edu.ctu.unified_ooapi_gateway.service.program;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.program.liferay.*;
import vn.edu.ctu.unified_ooapi_gateway.dto.program.ooapi.*;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service("programCourseTransformService")
@RequiredArgsConstructor
public class CourseTransformService {

    private final LiferayService liferayService;

    /**
     * LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch courses cho mÃ¡Â»â„¢t program vÃƒÂ  transform sang OOAPI format
     * 
     * @param programId ID cÃ¡Â»Â§a program (externalReferenceCode)
     * @param pageNumber SÃ¡Â»â€˜ trang (bÃ¡ÂºÂ¯t Ã„â€˜Ã¡ÂºÂ§u tÃ¡Â»Â« 1)
     * @param pageSize KÃƒÂ­ch thÃ†Â°Ã¡Â»â€ºc trang
     */
    public Mono<OOAPICourseResponse> getCoursesForProgram(String programId, int pageNumber, int pageSize) {
        log.info("Ã°Å¸â€Â Fetching courses for program ID: {} (page={}, size={})", programId, pageNumber, pageSize);
        
        // BÃ†Â°Ã¡Â»â€ºc 1: LÃ¡ÂºÂ¥y program Ã„â€˜Ã¡Â»Æ’ cÃƒÂ³ Ã„â€˜Ã†Â°Ã¡Â»Â£c numeric ID
        return liferayService.getPrograms()
                .flatMap(liferayResp -> {
                    if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("Ã¢Å¡Â Ã¯Â¸Â No programs found in Liferay");
                        return Mono.just(buildEmptyResponse(pageNumber, pageSize));
                    }
                    
                    log.info("Ã°Å¸â€œâ€¹ Total programs from Liferay: {}", liferayResp.getItems().size());
                    
                    // TÃƒÂ¬m program vÃ¡Â»â€ºi programId tÃ†Â°Ã†Â¡ng Ã¡Â»Â©ng
                    return Flux.fromIterable(liferayResp.getItems())
                            .doOnNext(lfProg -> log.debug("Checking program: ERC={}, ID={}", 
                                    lfProg.getExternalReferenceCode(), lfProg.getId()))
                            .filter(lfProg -> programId.equals(lfProg.getExternalReferenceCode()))
                            .next()
                            .switchIfEmpty(Mono.error(new RuntimeException("Program not found with ID: " + programId)))
                            .flatMap(lfProg -> {
                                log.info("Ã¢Å“â€¦ Found program: ERC={}, numeric ID={}, name={}", 
                                        lfProg.getExternalReferenceCode(), lfProg.getId(), lfProg.getName());
                                
                                // BÃ†Â°Ã¡Â»â€ºc 2: LÃ¡ÂºÂ¥y courses cho program nÃƒÂ y
                                return liferayService.getCoursesForProgram(lfProg.getId())
                                        .flatMap(courseResp -> {
                                            log.info("Ã°Å¸â€œÂ¥ Course response received: totalCount={}, pageSize={}, items={}", 
                                                    courseResp.getTotalCount(), 
                                                    courseResp.getPageSize(),
                                                    courseResp.getItems() != null ? courseResp.getItems().size() : "null");
                                            
                                            if (courseResp.getItems() == null || courseResp.getItems().isEmpty()) {
                                                log.info("Ã¢â€žÂ¹Ã¯Â¸Â No courses found for program: {}", programId);
                                                return Mono.just(buildEmptyResponse(pageNumber, pageSize));
                                            }
                                            
                                            log.info("Ã°Å¸â€œÂ¦ Received {} course items from Liferay. Processing...", 
                                                    courseResp.getItems().size());
                                            
                                            // BÃ†Â°Ã¡Â»â€ºc 3: Transform tÃ¡Â»Â«ng course
                                            return Flux.fromIterable(courseResp.getItems())
                                                    .flatMap(lfCourse -> transformSingleCourse(lfCourse, programId))
                                                    .collectList()
                                                    .map(ooapiCourses -> {
                                                        log.info("Ã¢Å“â€¦ Successfully transformed {} course items.", ooapiCourses.size());
                                                        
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
     * Transform mÃ¡Â»â„¢t LiferayCourse thÃƒÂ nh OOAPICourse
     */
    private Mono<OOAPICourse> transformSingleCourse(LiferayCourse lfCourse, String programId) {
        log.debug("Transforming course: '{}' (ID: {})", lfCourse.getName(), lfCourse.getId());

        // BÃ†Â°Ã¡Â»â€ºc 1: GÃ¡Â»Âi API Ã„â€˜Ã¡Â»Æ’ lÃ¡ÂºÂ¥y danh sÃƒÂ¡ch Address cho Organization
        Mono<List<OOAPIAddress>> ooapiAddressesMono = liferayService.getAddressesForOrganization(lfCourse.getRCoursesCOrganizationId())
                .flatMap(addressResponse -> {
                    if (addressResponse.getItems() == null || addressResponse.getItems().isEmpty()) {
                        log.debug("No addresses found for org ID {}", lfCourse.getRCoursesCOrganizationId());
                        return Mono.just(Collections.<OOAPIAddress>emptyList());
                    }
                    // VÃ¡Â»â€ºi mÃ¡Â»â€”i address, gÃ¡Â»Âi thÃƒÂªm geolocation
                    return Flux.fromIterable(addressResponse.getItems())
                            .flatMap(this::transformSingleAddress)
                            .collectList();
                });

        // BÃ†Â°Ã¡Â»â€ºc 2: ChÃ¡Â»Â lÃ¡ÂºÂ¥y Address xong, sau Ã„â€˜ÃƒÂ³ build OOAPICourse
        return ooapiAddressesMono.map(ooapiAddresses -> {
            
            // XÃƒÂ¢y dÃ¡Â»Â±ng cÃƒÂ¡c trÃ†Â°Ã¡Â»Âng Ã„â€˜Ã†Â¡n giÃ¡ÂºÂ£n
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

            // XÃ¡Â»Â­ lÃƒÂ½ StudyLoad
            OOAPIStudyLoad studyLoad = OOAPIStudyLoad.builder()
                    .studyLoadUnit("TÃƒÂ­n chÃ¡Â»â€°")
                    .value(getPickListValue(lfCourse.getStudyLoad(), "name", null))
                    .build();

            // XÃ¡Â»Â­ lÃƒÂ½ modeOfDelivery
            List<String> modeOfDelivery = (lfCourse.getModesOfDelivery() != null) ?
                    lfCourse.getModesOfDelivery().stream()
                        .map(item -> getPickListValue(item, "key", null))
                        .collect(Collectors.toList()) : Collections.emptyList();

            // XÃ¡Â»Â­ lÃƒÂ½ cÃƒÂ¡c trÃ†Â°Ã¡Â»Âng string -> List<LocalizedString>
            List<LocalizedString> enrollment = wrapInLocalizedString(lfCourse.getEnrollment());
            List<LocalizedString> assessment = wrapInLocalizedString(lfCourse.getAssessment());
            List<LocalizedString> admissionReq = wrapInLocalizedString(lfCourse.getAdmissionRequiments());
            List<LocalizedString> qualificationReq = wrapInLocalizedString(lfCourse.getQualificationRequirements());
            
            // XÃ¡Â»Â­ lÃƒÂ½ resources
            List<String> resources = (lfCourse.getResources() != null && !lfCourse.getResources().isEmpty()) ?
                    Collections.singletonList(lfCourse.getResources()) : Collections.emptyList();

            // XÃ¡Â»Â­ lÃƒÂ½ learningOutcomes (String -> List<List<LocalizedString>>)
            List<List<LocalizedString>> learningOutcomes = (lfCourse.getLearningOutcomes() != null && !lfCourse.getLearningOutcomes().isEmpty()) ?
                    Collections.singletonList(wrapInLocalizedString(lfCourse.getLearningOutcomes())) : Collections.emptyList();

            // XÃ¡Â»Â­ lÃƒÂ½ OtherCodes
            List<Code> otherCodes = new java.util.ArrayList<>();
            if (lfCourse.getOtherCodes() != null && !lfCourse.getOtherCodes().isEmpty()) {
                otherCodes.add(Code.builder().codeType("legacyCode").code(lfCourse.getOtherCodes()).build());
            }
            otherCodes.add(Code.builder().codeType("liferayId").code(String.valueOf(lfCourse.getId())).build());

            // XÃ¡Â»Â­ lÃƒÂ½ consumers - TÃ¡ÂºÂ¡o consumer mÃ¡ÂºÂ«u tÃ¡Â»Â« dÃ¡Â»Â¯ liÃ¡Â»â€¡u course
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
     * ChuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i mÃ¡Â»â„¢t LiferayAddress thÃƒÂ nh OOAPIAddress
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
     * XÃƒÂ¢y dÃ¡Â»Â±ng response OOAPI hoÃƒÂ n chÃ¡Â»â€°nh vÃ¡Â»â€ºi phÃƒÂ¢n trang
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
     * XÃƒÂ¢y dÃ¡Â»Â±ng response OOAPI rÃ¡Â»â€”ng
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
     * LÃ¡ÂºÂ¥y giÃƒÂ¡ trÃ¡Â»â€¹ tÃ¡Â»Â« Picklist (Map)
     */
    private String getPickListValue(Map<String, String> picklist, String preferredKey, String defaultValue) {
        if (picklist == null) return defaultValue;
        String value = picklist.get(preferredKey);
        return (value != null && !value.isEmpty()) ? value : defaultValue;
    }

    /**
     * GÃƒÂ³i mÃ¡Â»â„¢t String Ã„â€˜Ã†Â¡n giÃ¡ÂºÂ£n thÃƒÂ nh List<LocalizedString>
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
     * XÃƒÂ¢y dÃ¡Â»Â±ng danh sÃƒÂ¡ch Consumer tÃ¡Â»Â« dÃ¡Â»Â¯ liÃ¡Â»â€¡u Liferay Course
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
