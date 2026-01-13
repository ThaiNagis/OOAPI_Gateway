package vn.edu.ctu.unified_ooapi_gateway.service.education_specification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay.*;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.ooapi.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service("educationSpecificationCourseTransformService")
@RequiredArgsConstructor
public class CourseTransformService {

    private final LiferayService liferayService;

    public Mono<OOAPICourseResponse> transformCoursesToOOAPI(Long educationSpecificationId) {
        return transformCoursesToOOAPI(educationSpecificationId, null, null, null, null, null, null, null, null);
    }

    public Mono<OOAPICourseResponse> transformCoursesToOOAPI(Long educationSpecificationId, 
                                                               Integer pageSize, Integer pageNumber,
                                                               String consumer, String q, String[] sort) {
        return transformCoursesToOOAPI(educationSpecificationId, pageSize, pageNumber, consumer, q, null, null, null, sort);
    }

    public Mono<OOAPICourseResponse> transformCoursesToOOAPI(Long educationSpecificationId, 
                                                               Integer pageSize, Integer pageNumber,
                                                               String consumer, String q,
                                                               String teachingLanguage, String level,
                                                               String[] modeOfDelivery, String[] sort) {
        log.info("transformCoursesToOOAPI called with - educationSpecificationId: {}, pageSize: {}, pageNumber: {}, consumer: {}, q: {}, teachingLanguage: {}, level: {}, modeOfDelivery: {}, sort: {}",
                educationSpecificationId, pageSize, pageNumber, consumer, q, teachingLanguage, level,
                modeOfDelivery != null ? String.join(",", modeOfDelivery) : null,
                sort != null ? String.join(",", sort) : null);
        
        return liferayService.getEducationCoursesByEducationSpecificationId(educationSpecificationId)
                .doOnSuccess(resp -> log.info("Liferay response received - items: {}", resp.getItems() != null ? resp.getItems().size() : 0))
                .doOnError(e -> log.error("Error fetching courses from Liferay: {}", e.getMessage(), e))
                .flatMap(liferayResp -> {
                    log.info("Received {} courses from Liferay for educationSpecificationId: {}", 
                            liferayResp.getItems() != null ? liferayResp.getItems().size() : 0, educationSpecificationId);
                    
                    if (liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("No courses found from Liferay, returning empty response");
                        return Mono.just(buildEmptyResponse());
                    }

                    return Flux.fromIterable(liferayResp.getItems())
                            .flatMap(this::transformCourse)
                            .collectList()
                            .map(courses -> {
                                log.info("Transformed {} courses to OOAPI format", courses.size());
                                
                                // Apply filtering
                                List<OOAPICourse> filteredCourses = filterCourses(courses, consumer, q, teachingLanguage, level, modeOfDelivery);
                                log.info("After filtering: {} courses remaining", filteredCourses.size());
                                
                                // Apply sorting
                                List<OOAPICourse> sortedCourses = sortCourses(filteredCourses, sort);
                                
                                // Apply pagination
                                List<OOAPICourse> paginatedCourses = paginateCourses(sortedCourses, pageSize, pageNumber);
                                log.info("After pagination: {} courses on page {}", paginatedCourses.size(), pageNumber != null ? pageNumber : 1);
                                
                                return buildPaginatedResponse(paginatedCourses, sortedCourses.size(), pageSize, pageNumber);
                            });
                });
    }

    private Mono<OOAPICourse> transformCourse(LiferayEducationCourse lfCourse) {
        // Fetch related data
        Mono<LiferayAddressResponse> addressesMono = (lfCourse.getOrganizationId() != null && lfCourse.getOrganizationId() > 0)
                ? liferayService.getAddressesByOrganizationId(lfCourse.getOrganizationId())
                : Mono.just(new LiferayAddressResponse());

        Mono<LiferayPersonResponse> coordinatorsMono = (lfCourse.getId() != null && lfCourse.getId() > 0)
                ? liferayService.getCoordinatorsByCourseId(lfCourse.getId())
                : Mono.just(new LiferayPersonResponse());

        Mono<LiferayProgramResponse> programsMono = (lfCourse.getId() != null && lfCourse.getId() > 0)
                ? liferayService.getProgramsByCourseId(lfCourse.getId())
                : Mono.just(new LiferayProgramResponse());

        return Mono.zip(addressesMono, coordinatorsMono, programsMono)
                .flatMap(tuple -> {
                    // Build addresses with geolocation reactively
                    return buildAddressesWithGeolocation(tuple.getT1())
                            .map(addresses -> buildOOAPICourse(lfCourse, addresses, tuple.getT2(), tuple.getT3()));
                });
    }

    private Mono<List<OOAPIAddress>> buildAddressesWithGeolocation(LiferayAddressResponse addressesResp) {
        if (addressesResp == null || addressesResp.getItems() == null || addressesResp.getItems().isEmpty()) {
            return Mono.just(Collections.emptyList());
        }
        
        // Fetch geolocation for each address reactively
        return Flux.fromIterable(addressesResp.getItems())
                .flatMap(this::convertAddressWithGeoLocation)
                .collectList();
    }

    private OOAPICourse buildOOAPICourse(LiferayEducationCourse lfCourse,
                                          List<OOAPIAddress> addresses,
                                          LiferayPersonResponse coordinatorsResp,
                                          LiferayProgramResponse programsResp) {
        Map<String, Object> ext = new HashMap<>();

        return OOAPICourse.builder()
                .courseId(lfCourse.getExternalReferenceCode())
                .primaryCode(PrimaryCode.builder()
                        .codeType("identifier")
                        .code(lfCourse.getCourseID())
                        .build())
                .otherCodes(buildOtherCodes(lfCourse))
                .name(buildLocalizedStringList(lfCourse.getName()))
                .abbreviation(lfCourse.getAbbreviation())
                .studyLoad(buildStudyLoad(lfCourse.getStudyLoad()))
                .modeOfDelivery(buildModesOfDelivery(lfCourse.getModesOfDelivery()))
                .duration(lfCourse.getDuration())
                .firstStartDate(parseDate(lfCourse.getFirstStartDate()))
                .description(buildLocalizedStringList(lfCourse.getDescription()))
                .teachingLanguage(lfCourse.getTeachingLanguage())
                .fieldsOfStudy(lfCourse.getFieldsOfStudy())
                .learningOutcomes(buildLearningOutcomes(lfCourse.getLearningOutcomes()))
                .admissionRequirements(buildLocalizedStringList(lfCourse.getAdmissionRequiments()))
                .qualificationRequirements(buildLocalizedStringList(lfCourse.getQualificationRequirements()))
                .level(getPickListValue(lfCourse.getLevel(), "key"))
                .enrollment(buildLocalizedStringList(lfCourse.getEnrollment()))
                .resources(lfCourse.getResources() != null ? Arrays.asList(lfCourse.getResources().split(",")) : Collections.emptyList())
                .assessment(buildLocalizedStringList(lfCourse.getAssessment()))
                .link(lfCourse.getLink())
                .educationSpecification(lfCourse.getEducationSpecificationERC())
                .addresses(addresses)
                .consumers(Collections.emptyList())
                .ext(ext)
                .programs(buildPrograms(programsResp))
                .coordinators(buildCoordinators(coordinatorsResp))
                .organization(lfCourse.getOrganizationERC())
                .validFrom(parseDate(lfCourse.getValidFrom()))
                .validTo(parseDate(lfCourse.getValidTo()))
                .build();
    }

    private List<Code> buildOtherCodes(LiferayEducationCourse lfCourse) {
        List<Code> codes = new ArrayList<>();
        if (lfCourse.getId() != null) {
            codes.add(Code.builder()
                    .codeType("liferayId")
                    .code(String.valueOf(lfCourse.getId()))
                    .build());
        }
        if (lfCourse.getEducationCoursesERC() != null) {
            codes.add(Code.builder()
                    .codeType("educationCoursesERC")
                    .code(lfCourse.getEducationCoursesERC())
                    .build());
        }
        return codes;
    }

    private OOAPIStudyLoad buildStudyLoad(Map<String, String> studyLoad) {
        if (studyLoad == null || studyLoad.isEmpty()) {
            return null;
        }
        return OOAPIStudyLoad.builder()
                .studyLoadUnit(studyLoad.get("key"))
                .value(studyLoad.get("name"))
                .build();
    }

    private List<String> buildModesOfDelivery(List<Map<String, String>> modes) {
        if (modes == null || modes.isEmpty()) {
            return Collections.emptyList();
        }
        return modes.stream()
                .map(m -> m.get("key"))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private List<LocalizedString> buildLocalizedStringList(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        // Remove HTML tags
        String cleaned = value.replaceAll("<[^>]*>", "").trim();
        if (cleaned.isEmpty()) {
            return null;
        }
        return Collections.singletonList(
                LocalizedString.builder()
                        .language("vi-VN")
                        .value(cleaned)
                        .build()
        );
    }

    private List<List<LocalizedString>> buildLearningOutcomes(String outcomes) {
        if (outcomes == null || outcomes.isEmpty()) {
            return Collections.emptyList();
        }
        String cleaned = outcomes.replaceAll("<[^>]*>", "").trim();
        if (cleaned.isEmpty()) {
            return Collections.emptyList();
        }
        return Collections.singletonList(
                Collections.singletonList(
                        LocalizedString.builder()
                                .language("vi-VN")
                                .value(cleaned)
                                .build()
                )
        );
    }

    private Mono<OOAPIAddress> convertAddressWithGeoLocation(LiferayAddress lfAddr) {
        if (lfAddr.getId() == null || lfAddr.getId() <= 0) {
            return Mono.just(buildOOAPIAddress(lfAddr, null));
        }
        
        return liferayService.getGeoLocationByAddressId(lfAddr.getId())
                .map(geoResp -> {
                    OOAPIGeoLocation geolocation = null;
                    if (geoResp.getItems() != null && !geoResp.getItems().isEmpty()) {
                        LiferayGeoLocation lfGeo = geoResp.getItems().get(0);
                        if (lfGeo.getLatitude() != null && lfGeo.getLongitude() != null) {
                            geolocation = OOAPIGeoLocation.builder()
                                    .latitude(lfGeo.getLatitude())
                                    .longitude(lfGeo.getLongitude())
                                    .build();
                            log.debug("Found geolocation for address {}: lat={}, lon={}", 
                                    lfAddr.getId(), lfGeo.getLatitude(), lfGeo.getLongitude());
                        }
                    } else {
                        log.debug("No geolocation found for address {}", lfAddr.getId());
                    }
                    return buildOOAPIAddress(lfAddr, geolocation);
                })
                .onErrorResume(e -> {
                    log.warn("Error fetching geolocation for address {}: {}", lfAddr.getId(), e.getMessage());
                    return Mono.just(buildOOAPIAddress(lfAddr, null));
                });
    }

    private OOAPIAddress buildOOAPIAddress(LiferayAddress lfAddr, OOAPIGeoLocation geolocation) {
        return OOAPIAddress.builder()
                .addressType(getPickListValue(lfAddr.getType(), "key"))
                .street(lfAddr.getStreet())
                .streetNumber(lfAddr.getStreetNumber() != null ? String.valueOf(lfAddr.getStreetNumber()) : null)
                .additional(buildLocalizedStringList(lfAddr.getAdditional()))
                .postalCode(lfAddr.getPostalCode())
                .city(lfAddr.getCity())
                .countryCode(lfAddr.getCountryCode())
                .geolocation(geolocation)
                .ext(new HashMap<>())
                .build();
    }

    private List<String> buildPrograms(LiferayProgramResponse programsResp) {
        if (programsResp == null || programsResp.getItems() == null || programsResp.getItems().isEmpty()) {
            return Collections.emptyList();
        }
        return programsResp.getItems().stream()
                .map(LiferayProgram::getExternalReferenceCode)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private List<String> buildCoordinators(LiferayPersonResponse coordinatorsResp) {
        if (coordinatorsResp == null || coordinatorsResp.getItems() == null || coordinatorsResp.getItems().isEmpty()) {
            return Collections.emptyList();
        }
        return coordinatorsResp.getItems().stream()
                .map(LiferayPerson::getExternalReferenceCode)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private String getPickListValue(Map<String, String> picklist, String field) {
        if (picklist == null || picklist.isEmpty()) {
            return null;
        }
        return picklist.get(field);
    }

    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return null;
        }
        try {
            return OffsetDateTime.parse(dateStr).toLocalDate();
        } catch (Exception e) {
            log.warn("Failed to parse date: {}", dateStr, e);
            return null;
        }
    }

    private OOAPICourseResponse buildResponse(LiferayEducationCourseResponse liferayResp, List<OOAPICourse> courses) {
        int pageSize = liferayResp.getPageSize() != null ? liferayResp.getPageSize() : 20;
        int pageNumber = liferayResp.getPage() != null ? liferayResp.getPage() : 1;
        int lastPage = liferayResp.getLastPage() != null ? liferayResp.getLastPage() : 1;

        return OOAPICourseResponse.builder()
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .hasPreviousPage(pageNumber > 1)
                .hasNextPage(pageNumber < lastPage)
                .totalPages(lastPage)
                .items(courses)
                .ext(new HashMap<>())
                .build();
    }

    private OOAPICourseResponse buildEmptyResponse() {
        return OOAPICourseResponse.builder()
                .pageSize(20)
                .pageNumber(1)
                .hasPreviousPage(false)
                .hasNextPage(false)
                .totalPages(0)
                .items(Collections.emptyList())
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Filter courses based on consumer, q, teachingLanguage, level, and modeOfDelivery
     */
    private List<OOAPICourse> filterCourses(List<OOAPICourse> courses, String consumer, String q,
                                             String teachingLanguage, String level, String[] modeOfDelivery) {
        return courses.stream()
                .filter(course -> {
                    // Filter by consumer
                    if (consumer != null && !consumer.isEmpty()) {
                        if (course.getConsumers() == null || 
                            course.getConsumers().stream().noneMatch(c -> c.equals(consumer))) {
                            return false;
                        }
                    }
                    
                    // Filter by q (search in name, abbreviation, description)
                    if (q != null && !q.isEmpty()) {
                        String searchTerm = q.toLowerCase();
                        boolean matchFound = false;
                        
                        // Search in name
                        if (course.getName() != null) {
                            matchFound = course.getName().stream()
                                    .anyMatch(name -> name.getValue() != null && 
                                            name.getValue().toLowerCase().contains(searchTerm));
                        }
                        
                        // Search in abbreviation
                        if (!matchFound && course.getAbbreviation() != null) {
                            matchFound = course.getAbbreviation().toLowerCase().contains(searchTerm);
                        }
                        
                        // Search in description
                        if (!matchFound && course.getDescription() != null) {
                            matchFound = course.getDescription().stream()
                                    .anyMatch(desc -> desc.getValue() != null && 
                                            desc.getValue().toLowerCase().contains(searchTerm));
                        }
                        
                        if (!matchFound) {
                            return false;
                        }
                    }
                    
                    // Filter by teachingLanguage
                    if (teachingLanguage != null && !teachingLanguage.isEmpty()) {
                        if (course.getTeachingLanguage() == null || 
                            !course.getTeachingLanguage().equalsIgnoreCase(teachingLanguage)) {
                            return false;
                        }
                    }
                    
                    // Filter by level
                    if (level != null && !level.isEmpty()) {
                        if (course.getLevel() == null || 
                            !course.getLevel().equalsIgnoreCase(level)) {
                            return false;
                        }
                    }
                    
                    // Filter by modeOfDelivery (course must have at least one matching mode)
                    if (modeOfDelivery != null && modeOfDelivery.length > 0) {
                        if (course.getModeOfDelivery() == null || course.getModeOfDelivery().isEmpty()) {
                            return false;
                        }
                        boolean hasMatchingMode = false;
                        for (String requiredMode : modeOfDelivery) {
                            if (course.getModeOfDelivery().stream()
                                    .anyMatch(mode -> mode.equalsIgnoreCase(requiredMode))) {
                                hasMatchingMode = true;
                                break;
                            }
                        }
                        if (!hasMatchingMode) {
                            return false;
                        }
                    }
                    
                    return true;
                })
                .collect(Collectors.toList());
    }

    /**
     * Sort courses based on sort parameter
     * Format: ["attribute1", "-attribute2"] where - prefix means descending
     */
    private List<OOAPICourse> sortCourses(List<OOAPICourse> courses, String[] sort) {
        if (sort == null || sort.length == 0) {
            // Default sort by name ascending
            return courses.stream()
                    .sorted((a, b) -> compareCourseName(a, b, false))
                    .collect(Collectors.toList());
        }
        
        return courses.stream()
                .sorted((a, b) -> {
                    for (String sortParam : sort) {
                        boolean descending = sortParam.startsWith("-");
                        String attribute = descending ? sortParam.substring(1) : sortParam;
                        
                        int comparison = 0;
                        switch (attribute) {
                            case "name":
                                comparison = compareCourseName(a, b, descending);
                                break;
                            case "abbreviation":
                                comparison = compareString(a.getAbbreviation(), b.getAbbreviation(), descending);
                                break;
                            case "courseId":
                                comparison = compareString(a.getCourseId(), b.getCourseId(), descending);
                                break;
                        }
                        
                        if (comparison != 0) {
                            return comparison;
                        }
                    }
                    return 0;
                })
                .collect(Collectors.toList());
    }

    private int compareString(String a, String b, boolean descending) {
        if (a == null && b == null) return 0;
        if (a == null) return descending ? -1 : 1;
        if (b == null) return descending ? 1 : -1;
        return descending ? b.compareTo(a) : a.compareTo(b);
    }

    private int compareCourseName(OOAPICourse a, OOAPICourse b, boolean descending) {
        String nameA = (a.getName() != null && !a.getName().isEmpty()) 
                ? a.getName().get(0).getValue() : "";
        String nameB = (b.getName() != null && !b.getName().isEmpty()) 
                ? b.getName().get(0).getValue() : "";
        return descending ? nameB.compareTo(nameA) : nameA.compareTo(nameB);
    }

    /**
     * Apply pagination to the course list
     */
    private List<OOAPICourse> paginateCourses(List<OOAPICourse> courses, Integer pageSize, Integer pageNumber) {
        int size = (pageSize != null && pageSize > 0) ? pageSize : 10;
        int page = (pageNumber != null && pageNumber > 0) ? pageNumber : 1;
        
        int startIndex = (page - 1) * size;
        if (startIndex >= courses.size()) {
            return Collections.emptyList();
        }
        
        int endIndex = Math.min(startIndex + size, courses.size());
        return courses.subList(startIndex, endIndex);
    }

    /**
     * Build paginated response with correct page information
     */
    private OOAPICourseResponse buildPaginatedResponse(List<OOAPICourse> courses, int totalItems, 
                                                         Integer pageSize, Integer pageNumber) {
        int size = (pageSize != null && pageSize > 0) ? pageSize : 10;
        int page = (pageNumber != null && pageNumber > 0) ? pageNumber : 1;
        int totalPages = (int) Math.ceil((double) totalItems / size);
        
        return OOAPICourseResponse.builder()
                .pageSize(size)
                .pageNumber(page)
                .hasPreviousPage(page > 1)
                .hasNextPage(page < totalPages)
                .totalPages(totalPages)
                .items(courses)
                .ext(new HashMap<>())
                .build();
    }
}
