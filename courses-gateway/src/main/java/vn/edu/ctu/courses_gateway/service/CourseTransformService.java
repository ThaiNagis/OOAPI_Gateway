package vn.edu.ctu.courses_gateway.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.edu.ctu.courses_gateway.dto.liferay.*;
import vn.edu.ctu.courses_gateway.dto.ooapi.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CourseTransformService {

    private final LiferayApiService liferayService;
    private static final String DEFAULT_LANGUAGE = "vi-VN";

    /**
     * Getter cho LiferayApiService để dùng trong controller
     */
    public LiferayApiService getLiferayApiService() {
        return liferayService;
    }

    /**
     * Transform danh sách courses sang OOAPI format (KHÔNG có timeline overrides)
     */
    public Mono<OOAPICourseResponse> transformCoursesToOOAPI(Integer pageNumber, Integer pageSize,
                                                              String primaryCode, String consumer, String q,
                                                              String teachingLanguage, String level,
                                                              String modeOfDelivery, String sort) {
        return liferayService.getCourses(pageNumber, pageSize, primaryCode, consumer, q, teachingLanguage, level, modeOfDelivery, sort)
                .flatMap(liferayResp -> {
                    List<LiferayCourse> courses = liferayResp.getItems() != null ? liferayResp.getItems() : Collections.emptyList();
                    
                    // Client-side filtering - Tối ưu: chain filters theo độ selective
                    // primaryCode (exact match) -> level -> teachingLanguage -> modeOfDelivery (array)
                    List<LiferayCourse> filteredCourses = courses.stream()
                            .filter(course -> {
                                // 1. Filter by primaryCode (most selective - exact match)
                                if (primaryCode != null && !primaryCode.isEmpty()) {
                                    return course.getCourseID() != null && course.getCourseID().equals(primaryCode);
                                }
                                return true;
                            })
                            .filter(course -> {
                                // 2. Filter by level
                                if (level != null && !level.isEmpty()) {
                                    if (course.getLevel() == null || course.getLevel().get("key") == null) {
                                        return false;
                                    }
                                    return course.getLevel().get("key").equals(level);
                                }
                                return true;
                            })
                            .filter(course -> {
                                // 3. Filter by teachingLanguage
                                if (teachingLanguage != null && !teachingLanguage.isEmpty()) {
                                    return course.getTeachingLanguage() != null && course.getTeachingLanguage().equals(teachingLanguage);
                                }
                                return true;
                            })
                            .filter(course -> {
                                // 4. Filter by modeOfDelivery (least selective - array check)
                                if (modeOfDelivery != null && !modeOfDelivery.isEmpty()) {
                                    if (course.getModesOfDelivery() == null) {
                                        return false;
                                    }
                                    return course.getModesOfDelivery().stream()
                                            .anyMatch(mode -> modeOfDelivery.equals(mode.get("key")));
                                }
                                return true;
                            })
                            .collect(Collectors.toList());
                    
                    log.info("Filtered {} courses from {} total (primaryCode={}, teachingLanguage={}, level={}, modeOfDelivery={})",
                            filteredCourses.size(), courses.size(), primaryCode, teachingLanguage, level, modeOfDelivery);
                    
                    return Flux.fromIterable(filteredCourses)
                            .flatMap(this::transformCourseForList) // Không có timeline overrides
                            .collectList()
                            .map(items -> buildResponse(liferayResp, items, pageNumber));
                });
    }

    /**
     * Transform course theo ID (CÓ timeline overrides)
     */
    public Mono<OOAPICourse> transformCourseById(Long id) {
        return liferayService.getCourse(id)
                .flatMap(this::transformCourseForDetail); // Có timeline overrides
    }

    /**
     * Transform course theo ExternalReferenceCode (CÓ timeline overrides)
     */
    public Mono<OOAPICourse> transformCourseByERC(String externalReferenceCode) {
        return liferayService.getCourseByExternalReferenceCode(externalReferenceCode)
                .flatMap(this::transformCourseForDetail); // Có timeline overrides
    }

    /**
     * Transform course cho danh sách - KHÔNG có timeline overrides
     */
    private Mono<OOAPICourse> transformCourseForList(LiferayCourse liferayCourse) {
        return transformCourse(liferayCourse, false); // false = không fetch timeline overrides
    }

    /**
     * Transform course cho chi tiết - CÓ timeline overrides
     */
    private Mono<OOAPICourse> transformCourseForDetail(LiferayCourse liferayCourse) {
        return transformCourse(liferayCourse, true); // true = fetch timeline overrides
    }

    /**
     * Transform một LiferayCourse sang OOAPICourse
     * @param includeTimelineOverrides - true nếu cần fetch timeline overrides
     */
    private Mono<OOAPICourse> transformCourse(LiferayCourse liferayCourse, boolean includeTimelineOverrides) {
        log.debug("Transforming course: {} - {} (includeTimelineOverrides={})", 
                liferayCourse.getCourseID(), liferayCourse.getName(), includeTimelineOverrides);

        // Lấy addresses của organization theo organizationId
        Mono<LiferayAddressResponse> addressesMono = liferayCourse.getOrganizationId() != null
                ? liferayService.getOrganizationAddresses(liferayCourse.getOrganizationId())
                : Mono.just(new LiferayAddressResponse());

        // Lấy programs
        Mono<LiferayProgramResponse> programsMono = liferayCourse.getId() != null
                ? liferayService.getCourseProgramCourse(liferayCourse.getId())
                : Mono.just(new LiferayProgramResponse());

        // Lấy coordinators
        Mono<LiferayPersonResponse> coordinatorsMono = liferayCourse.getId() != null
                ? liferayService.getCourseCoordinators(liferayCourse.getId())
                : Mono.just(new LiferayPersonResponse());

        // Lấy timeline overrides CHỈ KHI includeTimelineOverrides = true
        Mono<LiferayCourseTimelineOverrideResponse> timelineOverridesMono = 
                (includeTimelineOverrides && liferayCourse.getId() != null)
                ? liferayService.getCourseTimelineOverrides(liferayCourse.getId())
                : Mono.just(new LiferayCourseTimelineOverrideResponse());

        // Combine tất cả và transform
        return Mono.zip(addressesMono, programsMono, coordinatorsMono, timelineOverridesMono)
                .flatMap(tuple -> {
                    List<LiferayAddress> addresses = tuple.getT1().getItems() != null 
                            ? tuple.getT1().getItems() : Collections.emptyList();
                    List<LiferayProgram> programs = tuple.getT2().getItems() != null 
                            ? tuple.getT2().getItems() : Collections.emptyList();
                    List<LiferayPerson> coordinators = tuple.getT3().getItems() != null 
                            ? tuple.getT3().getItems() : Collections.emptyList();
                    List<LiferayCourseTimelineOverride> timelineOverrides = tuple.getT4().getItems() != null 
                            ? tuple.getT4().getItems() : Collections.emptyList();

                    log.debug("Found {} addresses, {} programs, {} coordinators, {} timeline overrides for course {}", 
                            addresses.size(), programs.size(), coordinators.size(), 
                            timelineOverrides.size(), liferayCourse.getCourseID());

                    // Transform addresses với geolocation
                    Mono<List<OOAPIAddress>> transformedAddressesMono = transformAddressesWithGeoLocation(addresses);
                    
                    // Transform timeline overrides với addresses CHỈ KHI includeTimelineOverrides = true
                    if (includeTimelineOverrides && !timelineOverrides.isEmpty()) {
                        return transformedAddressesMono.flatMap(transformedAddresses -> {
                            Mono<List<CourseTimelineOverride>> transformedTimelinesMono = 
                                    transformTimelineOverrides(timelineOverrides, liferayCourse, transformedAddresses);

                            return transformedTimelinesMono.map(transformedTimelines -> buildOOAPICourse(
                                    liferayCourse, 
                                    transformedAddresses, 
                                    programs, 
                                    coordinators,
                                    transformedTimelines)); // Có timeline overrides
                        });
                    } else {
                        // Không có timeline overrides
                        return transformedAddressesMono.map(transformedAddresses -> buildOOAPICourse(
                                liferayCourse, 
                                transformedAddresses, 
                                programs, 
                                coordinators,
                                null)); // null = không có timeline overrides
                    }
                });
    }

    /**
     * Transform addresses và lấy geolocation cho mỗi address
     */
    private Mono<List<OOAPIAddress>> transformAddressesWithGeoLocation(List<LiferayAddress> addresses) {
        if (addresses == null || addresses.isEmpty()) {
            log.debug("No addresses to transform");
            return Mono.just(Collections.emptyList());
        }

        log.debug("Transforming {} addresses with geolocation", addresses.size());

        return Flux.fromIterable(addresses)
                .flatMap(address -> {
                    log.debug("Fetching geolocation for address ID: {}", address.getId());
                    
                    // Lấy geolocation cho address
                    Mono<LiferayGeoLocationResponse> geoMono = address.getId() != null
                            ? liferayService.getGeoLocationByAddressId(address.getId())
                            : Mono.just(new LiferayGeoLocationResponse());

                    return geoMono.map(geoResp -> {
                        LiferayGeoLocation geo = null;
                        if (geoResp.getItems() != null && !geoResp.getItems().isEmpty()) {
                            geo = geoResp.getItems().get(0);
                            log.debug("Found geolocation: lat={}, lon={}", geo.getLatitude(), geo.getLongitude());
                        } else {
                            log.debug("No geolocation found for address ID: {}", address.getId());
                        }
                        return mapAddress(address, geo);
                    });
                })
                .collectList();
    }

    /**
     * Transform timeline overrides từ Liferay sang OOAPI format
     */
    private Mono<List<CourseTimelineOverride>> transformTimelineOverrides(
            List<LiferayCourseTimelineOverride> timelineOverrides,
            LiferayCourse baseCourse,
            List<OOAPIAddress> addresses) {
        
        if (timelineOverrides == null || timelineOverrides.isEmpty()) {
            log.debug("No timeline overrides to transform");
            return Mono.just(Collections.emptyList());
        }

        log.debug("Transforming {} timeline overrides", timelineOverrides.size());

        return Flux.fromIterable(timelineOverrides)
                .map(override -> {
                    log.debug("Transforming timeline override with validFrom={}, validTo={}", 
                            override.getValidFrom(), override.getValidTo());

                    // Build nested course data từ timeline override với addresses
                    OOAPICourse nestedCourse = buildNestedCourseFromTimelineOverride(override, baseCourse, addresses);

                    return CourseTimelineOverride.builder()
                            .validFrom(parseDate(override.getValidFrom()))
                            .validTo(parseDate(override.getValidTo()))
                            .course(nestedCourse)
                            .build();
                })
                .collectList();
    }

    /**
     * Build nested course từ timeline override
     */
    private OOAPICourse buildNestedCourseFromTimelineOverride(
            LiferayCourseTimelineOverride override,
            LiferayCourse baseCourse,
            List<OOAPIAddress> addresses) {
        
        // Timeline override chỉ chứa một số field có thể override: 
        // learningOutcomes, description, assessment, validFrom, validTo
        // Các field khác sẽ lấy từ baseCourse
        // Addresses sẽ được include từ base course
        
        return OOAPICourse.builder()
                .courseId(baseCourse.getExternalReferenceCode())
                .primaryCode(mapPrimaryCode(baseCourse))
                .otherCodes(mapOtherCodes(baseCourse))
                .name(mapLocalizedString(baseCourse.getName()))
                .abbreviation(baseCourse.getAbbreviation())
                .studyLoad(mapStudyLoad(baseCourse.getStudyLoad()))
                .modeOfDelivery(mapModesOfDelivery(baseCourse.getModesOfDelivery()))
                .duration(baseCourse.getDuration())
                .firstStartDate(parseDate(baseCourse.getFirstStartDate()))
                // Override fields từ timeline override
                .description(override.getDescription() != null 
                        ? mapLocalizedString(override.getDescription()) 
                        : mapLocalizedString(baseCourse.getDescription()))
                .learningOutcomes(override.getLearningOutcomes() != null 
                        ? mapLearningOutcomes(override.getLearningOutcomes()) 
                        : mapLearningOutcomes(baseCourse.getLearningOutcomes()))
                .assessment(override.getAssessment() != null 
                        ? mapLocalizedString(override.getAssessment()) 
                        : mapLocalizedString(baseCourse.getAsessment()))
                // Các field còn lại từ baseCourse
                .teachingLanguage(baseCourse.getTeachingLanguage())
                .fieldsOfStudy(baseCourse.getFieldsOfStudy())
                .admissionRequirements(mapLocalizedString(baseCourse.getAdmissionRequiments()))
                .qualificationRequirements(mapLocalizedString(baseCourse.getQualificationRequirements()))
                .level(mapLevel(baseCourse.getLevel()))
                .enrollment(mapLocalizedString(baseCourse.getEnrollment()))
                .resources(mapResources(baseCourse.getResources()))
                .link(baseCourse.getLink())
                .educationSpecification(baseCourse.getEducationSpecificationERC())
                .organization(baseCourse.getOrganizationERC())
                // Thêm addresses
                .addresses(addresses.isEmpty() ? null : addresses)
                // Timeline override có validFrom/validTo riêng
                .validFrom(parseDate(override.getValidFrom()))
                .validTo(parseDate(override.getValidTo()))
                .build();
    }

    /**
     * Build OOAPICourse từ Liferay data
     */
    private OOAPICourse buildOOAPICourse(
            LiferayCourse course,
            List<OOAPIAddress> addresses,
            List<LiferayProgram> programs,
            List<LiferayPerson> coordinators,
            List<CourseTimelineOverride> timelineOverrides) {

        return OOAPICourse.builder()
                .courseId(course.getExternalReferenceCode())
                .primaryCode(mapPrimaryCode(course))
                .otherCodes(mapOtherCodes(course))
                .name(mapLocalizedString(course.getName()))
                .abbreviation(course.getAbbreviation())
                .studyLoad(mapStudyLoad(course.getStudyLoad()))
                .modeOfDelivery(mapModesOfDelivery(course.getModesOfDelivery()))
                .duration(course.getDuration())
                .firstStartDate(parseDate(course.getFirstStartDate()))
                .description(mapLocalizedString(course.getDescription()))
                .teachingLanguage(course.getTeachingLanguage())
                .fieldsOfStudy(course.getFieldsOfStudy())
                .learningOutcomes(mapLearningOutcomes(course.getLearningOutcomes()))
                .admissionRequirements(mapLocalizedString(course.getAdmissionRequiments()))
                .qualificationRequirements(mapLocalizedString(course.getQualificationRequirements()))
                .level(mapLevel(course.getLevel()))
                .enrollment(mapLocalizedString(course.getEnrollment()))
                .resources(mapResources(course.getResources()))
                .assessment(mapLocalizedString(course.getAsessment()))
                .link(course.getLink())
                .educationSpecification(course.getEducationSpecificationERC())
                .addresses(addresses.isEmpty() ? null : addresses)
                .programs(mapProgramIds(programs))
                .coordinators(mapCoordinatorIds(coordinators))
                .organization(course.getOrganizationERC())
                .validFrom(parseDate(course.getValidFrom()))
                .validTo(parseDate(course.getValidTo()))
                // CHỈ set timelineOverrides nếu không null và không empty
                .timelineOverrides(timelineOverrides != null && !timelineOverrides.isEmpty() ? timelineOverrides : null)
                .ext(new HashMap<>())
                .build();
    }

    // ==================== Mapping Methods ====================

    private PrimaryCode mapPrimaryCode(LiferayCourse course) {
        if (course.getCourseID() == null) return null;
        return PrimaryCode.builder()
                .codeType("identifier")
                .code(course.getCourseID())
                .build();
    }

    private List<Code> mapOtherCodes(LiferayCourse course) {
        List<Code> codes = new ArrayList<>();
        if (course.getEducationCoursesERC() != null) {
            codes.add(Code.builder()
                    .codeType("educationCoursesERC")
                    .code(course.getEducationCoursesERC())
                    .build());
        }
        if (course.getId() != null) {
            codes.add(Code.builder()
                    .codeType("liferayId")
                    .code(String.valueOf(course.getId()))
                    .build());
        }
        return codes.isEmpty() ? null : codes;
    }

    private List<LocalizedString> mapLocalizedString(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        return Collections.singletonList(
                LocalizedString.builder()
                        .language(DEFAULT_LANGUAGE)
                        .value(value)
                        .build()
        );
    }

    private OOAPIStudyLoad mapStudyLoad(Map<String, String> studyLoadMap) {
        if (studyLoadMap == null || studyLoadMap.isEmpty()) return null;
        String value = studyLoadMap.get("key");
        if (value == null) value = studyLoadMap.get("name");
        
        return OOAPIStudyLoad.builder()
                .studyLoadUnit("ects")
                .value(value)
                .build();
    }

    private List<String> mapModesOfDelivery(List<Map<String, String>> modesOfDelivery) {
        if (modesOfDelivery == null || modesOfDelivery.isEmpty()) return null;
        return modesOfDelivery.stream()
                .map(mode -> mode.get("key"))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private List<List<LocalizedString>> mapLearningOutcomes(String learningOutcomes) {
        if (learningOutcomes == null || learningOutcomes.trim().isEmpty()) return null;
        
        // Remove HTML tags
        String cleanValue = learningOutcomes
                .replaceAll("\\u003Cp\\u003E", "")
                .replaceAll("\\u003C/p\\u003E", "")
                .replaceAll("<p>", "")
                .replaceAll("</p>", "")
                .trim();
        
        List<LocalizedString> outcome = Collections.singletonList(
                LocalizedString.builder()
                        .language(DEFAULT_LANGUAGE)
                        .value(cleanValue)
                        .build()
        );
        return Collections.singletonList(outcome);
    }

    private String mapLevel(Map<String, String> levelMap) {
        if (levelMap == null || levelMap.isEmpty()) return null;
        return levelMap.get("key");
    }

    private List<String> mapResources(String resources) {
        if (resources == null || resources.trim().isEmpty()) return null;
        return Arrays.stream(resources.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private OOAPIAddress mapAddress(LiferayAddress address, LiferayGeoLocation geoLocation) {
        return OOAPIAddress.builder()
                .addressType(mapAddressType(address.getType()))
                .street(address.getStreet())
                .streetNumber(address.getStreetNumber() != null ? 
                        address.getStreetNumber().toString() : null)
                .additional(mapLocalizedString(address.getAdditional()))
                .postalCode(address.getPostalCode())
                .city(address.getCity())
                .countryCode(address.getCountryCode())
                .geolocation(mapGeoLocation(geoLocation))
                .ext(new HashMap<>())
                .build();
    }

    private String mapAddressType(Map<String, String> typeMap) {
        if (typeMap == null || typeMap.isEmpty()) return null;
        return typeMap.get("key");
    }

    private OOAPIGeoLocation mapGeoLocation(LiferayGeoLocation geoLocation) {
        if (geoLocation == null) return null;
        return OOAPIGeoLocation.builder()
                .latitude(geoLocation.getLatitude())
                .longitude(geoLocation.getLongitude())
                .build();
    }

    private List<String> mapProgramIds(List<LiferayProgram> programs) {
        if (programs == null || programs.isEmpty()) return null;
        return programs.stream()
                .map(LiferayProgram::getExternalReferenceCode)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private List<String> mapCoordinatorIds(List<LiferayPerson> coordinators) {
        if (coordinators == null || coordinators.isEmpty()) return null;
        return coordinators.stream()
                .map(LiferayPerson::getExternalReferenceCode)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private LocalDate parseDate(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) return null;
        try {
            if (dateString.contains("T")) {
                return OffsetDateTime.parse(dateString).toLocalDate();
            }
            return LocalDate.parse(dateString);
        } catch (Exception e) {
            log.warn("Failed to parse date: {}", dateString);
            return null;
        }
    }

    private OOAPICourseResponse buildResponse(
            LiferayCourseResponse liferayResp, 
            List<OOAPICourse> items,
            Integer pageNumber) {
        
        int totalCount = liferayResp.getTotalCount() != null ? liferayResp.getTotalCount() : 0;
        int pageSize = liferayResp.getPageSize() != null ? liferayResp.getPageSize() : 10;
        int totalPages = (int) Math.ceil((double) totalCount / pageSize);

        return OOAPICourseResponse.builder()
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .totalPages(totalPages)
                .hasNextPage(pageNumber < totalPages)
                .hasPreviousPage(pageNumber > 1)
                .items(items)
                .ext(new HashMap<>())
                .build();
    }
}
