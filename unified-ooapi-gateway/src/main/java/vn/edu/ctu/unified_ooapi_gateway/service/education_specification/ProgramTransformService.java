package vn.edu.ctu.unified_ooapi_gateway.service.education_specification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay.*;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.ooapi.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service("educationSpecificationProgramTransformService")
@RequiredArgsConstructor
public class ProgramTransformService {

    private final LiferayService liferayService;

    /**
     * Transforms programs for a given education specification ID to OOAPI format
     */
    public Mono<OOAPIProgramResponse> transformProgramsToOOAPI(Long educationSpecificationId) {
        return transformProgramsToOOAPI(educationSpecificationId, null, null, null, null, null, null, null, null, null, null, null, null);
    }

    /**
     * Transforms programs for a given education specification ID to OOAPI format with query parameters
     */
    public Mono<OOAPIProgramResponse> transformProgramsToOOAPI(
            Long educationSpecificationId,
            Integer pageSize,
            Integer pageNumber,
            String consumer,
            String q,
            String teachingLanguage,
            String programType,
            String qualificationAwarded,
            String levelOfQualification,
            String sector,
            String fieldsOfStudy,
            String crohoCeroboCode,
            String[] sort) {
        
        log.info("Transforming programs for education specification ID: {} with filters", educationSpecificationId);

        return liferayService.getProgramsByEducationSpecificationId(educationSpecificationId)
                .flatMap(response -> {
                    if (response.getItems() == null || response.getItems().isEmpty()) {
                        log.warn("No programs found for education specification {}", educationSpecificationId);
                        return Mono.just(buildEmptyResponse());
                    }

                    // Transform each program reactively
                    return Flux.fromIterable(response.getItems())
                            .flatMap(this::transformProgram)
                            .collectList()
                            .map(programs -> {
                                // Apply filtering
                                List<OOAPIProgram> filtered = filterPrograms(programs, consumer, q, teachingLanguage, 
                                        programType, qualificationAwarded, levelOfQualification, sector, fieldsOfStudy, crohoCeroboCode);
                                
                                // Apply sorting
                                List<OOAPIProgram> sorted = sortPrograms(filtered, sort);
                                
                                // Apply pagination
                                return paginatePrograms(sorted, pageSize, pageNumber);
                            });
                });
    }

    /**
     * Transform a single program with all its related data
     */
    private Mono<OOAPIProgram> transformProgram(LiferayProgram program) {
        log.info("Transforming program ID: {} - {}", program.getId(), program.getName());

        // Fetch organization and coordinators reactively
        Mono<LiferayOrganization> orgMono = liferayService.getOrganization(program.getR_organizationHasProgram_c_organizationId());
        Mono<LiferayPersonResponse> coordinatorsMono = liferayService.getCoordinatorsByProgramId(program.getId());

        return Mono.zip(orgMono, coordinatorsMono)
                .flatMap(tuple -> {
                    LiferayOrganization org = tuple.getT1();
                    LiferayPersonResponse coordinatorsResp = tuple.getT2();

                    // Build addresses with geolocation
                    return buildAddressesWithGeolocation(org)
                            .map(addresses -> buildOOAPIProgram(program, coordinatorsResp, addresses, org));
                });
    }

    /**
     * Build addresses with geolocation for organization
     */
    private Mono<List<OOAPIAddress>> buildAddressesWithGeolocation(LiferayOrganization org) {
        if (org.getId() == null || org.getId() <= 0) {
            return Mono.just(Collections.emptyList());
        }

        return liferayService.getAddressesByOrganizationId(org.getId())
                .flatMapMany(response -> {
                    if (response.getItems() == null || response.getItems().isEmpty()) {
                        return Flux.empty();
                    }
                    return Flux.fromIterable(response.getItems());
                })
                .flatMap(this::convertAddressWithGeoLocation)
                .collectList();
    }

    /**
     * Convert a single address and fetch its geolocation
     */
    private Mono<OOAPIAddress> convertAddressWithGeoLocation(LiferayAddress address) {
        if (address.getId() == null) {
            return Mono.just(buildAddress(address, null));
        }

        return liferayService.getGeoLocationByAddressId(address.getId())
                .map(geoResp -> {
                    OOAPIGeoLocation geo = null;
                    if (geoResp.getItems() != null && !geoResp.getItems().isEmpty()) {
                        LiferayGeoLocation liferayGeo = geoResp.getItems().get(0);
                        geo = OOAPIGeoLocation.builder()
                                .latitude(liferayGeo.getLatitude())
                                .longitude(liferayGeo.getLongitude())
                                .build();
                        log.info("Found geolocation for address {}: lat={}, lon={}",
                                address.getId(), liferayGeo.getLatitude(), liferayGeo.getLongitude());
                    }
                    return buildAddress(address, geo);
                })
                .onErrorResume(e -> {
                    log.warn("Failed to fetch geolocation for address {}, continuing without it", address.getId());
                    return Mono.just(buildAddress(address, null));
                });
    }

    /**
     * Build OOAPI Program object
     */
    private OOAPIProgram buildOOAPIProgram(LiferayProgram program,
                                           LiferayPersonResponse coordinatorsResp,
                                           List<OOAPIAddress> addresses,
                                           LiferayOrganization org) {
        return OOAPIProgram.builder()
                .programId(program.getExternalReferenceCode())
                .primaryCode(buildPrimaryCode(program))
                .programType(getPicklistKey(program.getProgramType()))
                .name(buildLocalizedString(program.getName()))
                .abbreviation(program.getAbbreviation())
                .description(null) // Not in Liferay data
                .teachingLanguage(program.getTeachingLanguage())
                .studyLoad(buildStudyLoad(program))
                .qualificationAwarded(getPicklistKey(program.getQualifiactionAwarded()))
                .modeOfStudy(getModeOfStudy(program))
                .modeOfDelivery(getModeOfDelivery(program))
                .duration(program.getDuration())
                .firstStartDate(formatDate(program.getFirstStartDate()))
                .levelOfQualification(getPicklistKey(program.getLevelOfQualification()))
                .level(getPicklistKey(program.getLevel()))
                .sector(getPicklistKey(program.getSector()))
                .fieldsOfStudy(program.getFieldsOfStudy())
                .enrollment(buildLocalizedString(program.getEnrollment()))
                .resources(buildResources(program.getResources()))
                .learningOutcomes(buildLearningOutcomes(program.getLearningOutcomes()))
                .assessment(buildLocalizedString(program.getAssessment()))
                .admissionRequirements(buildLocalizedString(program.getAdmissionRequirements()))
                .qualificationRequirements(buildLocalizedString(program.getQualificationRequirements()))
                .link(program.getLink())
                .educationSpecification(program.getR_educationProgram_c_educationSpecificationERC())
                .otherCodes(buildOtherCodes(program))
                .addresses(addresses)
                .parent(program.getProgramParentERC())
                .children(null) // Not directly available
                .coordinators(buildCoordinators(coordinatorsResp))
                .organization(org.getExternalReferenceCode())
                .consumers(buildConsumers(program))
                .validFrom(formatDate(program.getValidFrom()))
                .validTo(formatDate(program.getValidTo()))
                .build();
    }

    private PrimaryCode buildPrimaryCode(LiferayProgram program) {
        return PrimaryCode.builder()
                .codeType("identifier")
                .code(program.getProgramID())
                .build();
    }

    private OOAPIStudyLoad buildStudyLoad(LiferayProgram program) {
        if (program.getStudyLoad() == null) {
            return null;
        }
        String key = program.getStudyLoad().get("key");
        if (key == null) {
            return null;
        }
        return OOAPIStudyLoad.builder()
                .studyLoadUnit("ects")
                .value(key)
                .build();
    }

    private String getModeOfStudy(LiferayProgram program) {
        if (program.getModeOfStudy() != null && !program.getModeOfStudy().isEmpty()) {
            return program.getModeOfStudy().get(0).get("key");
        }
        return null;
    }

    private List<String> getModeOfDelivery(LiferayProgram program) {
        if (program.getModeOfDelivery() == null || program.getModeOfDelivery().isEmpty()) {
            return null;
        }
        return program.getModeOfDelivery().stream()
                .map(m -> m.get("key"))
                .collect(Collectors.toList());
    }

    private List<LocalizedString> buildLocalizedString(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        return Collections.singletonList(LocalizedString.builder()
                .language("vi-VN")
                .value(text)
                .build());
    }

    private List<String> buildResources(String resources) {
        if (resources == null || resources.isEmpty()) {
            return null;
        }
        return Collections.singletonList(resources);
    }

    private List<List<LocalizedString>> buildLearningOutcomes(String learningOutcomes) {
        if (learningOutcomes == null || learningOutcomes.isEmpty()) {
            return null;
        }
        return Collections.singletonList(
                Collections.singletonList(LocalizedString.builder()
                        .language("vi-VN")
                        .value(learningOutcomes)
                        .build())
        );
    }

    private List<Code> buildOtherCodes(LiferayProgram program) {
        List<Code> codes = new ArrayList<>();
        if (program.getId() != null) {
            codes.add(Code.builder()
                    .codeType("liferayId")
                    .code(program.getId().toString())
                    .build());
        }
        return codes.isEmpty() ? null : codes;
    }

    private List<String> buildCoordinators(LiferayPersonResponse coordinatorsResp) {
        if (coordinatorsResp == null || coordinatorsResp.getItems() == null || coordinatorsResp.getItems().isEmpty()) {
            return null;
        }
        return coordinatorsResp.getItems().stream()
                .map(LiferayPerson::getExternalReferenceCode)
                .collect(Collectors.toList());
    }

    private List<Consumer> buildConsumers(LiferayProgram program) {
        if (program.getConsumers() == null || program.getConsumers().isEmpty()) {
            return null;
        }
        return Collections.singletonList(Consumer.builder()
                .consumerKey("ctu")
                .build());
    }

    private OOAPIAddress buildAddress(LiferayAddress address, OOAPIGeoLocation geo) {
        return OOAPIAddress.builder()
                .addressType("postal")
                .street(address.getStreet())
                .streetNumber(address.getStreetNumber() != null ? address.getStreetNumber().toString() : null)
                .additional(buildLocalizedString(address.getAdditional()))
                .postalCode(address.getPostalCode())
                .city(address.getCity())
                .countryCode(address.getCountryCode())
                .geolocation(geo)
                .build();
    }

    private String formatDate(String date) {
        if (date == null || date.isEmpty()) {
            return null;
        }
        // Convert ISO 8601 to simple date format (YYYY-MM-DD)
        if (date.contains("T")) {
            return date.substring(0, 10);
        }
        return date;
    }

    private String getPicklistKey(Map<String, String> picklist) {
        if (picklist == null) {
            return null;
        }
        return picklist.get("key");
    }

    /**
     * Build empty response
     */
    private OOAPIProgramResponse buildEmptyResponse() {
        return OOAPIProgramResponse.builder()
                .pageSize(0)
                .pageNumber(1)
                .hasPreviousPage(false)
                .hasNextPage(false)
                .totalPages(0)
                .items(Collections.emptyList())
                .build();
    }

    /**
     * Build paginated response
     */
    private OOAPIProgramResponse buildPaginatedResponse(List<OOAPIProgram> items, int pageSize, int pageNumber, int totalItems) {
        int totalPages = (int) Math.ceil((double) totalItems / pageSize);
        
        return OOAPIProgramResponse.builder()
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .hasPreviousPage(pageNumber > 1)
                .hasNextPage(pageNumber < totalPages)
                .totalPages(totalPages)
                .items(items)
                .build();
    }

    /**
     * Filter programs based on query parameters
     */
    private List<OOAPIProgram> filterPrograms(
            List<OOAPIProgram> programs,
            String consumer,
            String q,
            String teachingLanguage,
            String programType,
            String qualificationAwarded,
            String levelOfQualification,
            String sector,
            String fieldsOfStudy,
            String crohoCeroboCode) {
        
        return programs.stream()
                .filter(program -> {
                    // Filter by consumer
                    if (consumer != null && !consumer.isEmpty()) {
                        if (program.getConsumers() == null ||
                                program.getConsumers().stream().noneMatch(c -> consumer.equals(c.getConsumerKey()))) {
                            return false;
                        }
                    }

                    // Filter by search query (q) - searches in name
                    if (q != null && !q.isEmpty()) {
                        boolean found = false;
                        if (program.getName() != null) {
                            found = program.getName().stream()
                                    .anyMatch(name -> name.getValue() != null &&
                                            name.getValue().toLowerCase().contains(q.toLowerCase()));
                        }
                        if (!found) {
                            return false;
                        }
                    }

                    // Filter by teaching language
                    if (teachingLanguage != null && !teachingLanguage.isEmpty()) {
                        if (!teachingLanguage.equalsIgnoreCase(program.getTeachingLanguage())) {
                            return false;
                        }
                    }

                    // Filter by program type
                    if (programType != null && !programType.isEmpty()) {
                        if (!programType.equalsIgnoreCase(program.getProgramType())) {
                            return false;
                        }
                    }

                    // Filter by qualification awarded
                    if (qualificationAwarded != null && !qualificationAwarded.isEmpty()) {
                        if (!qualificationAwarded.equalsIgnoreCase(program.getQualificationAwarded())) {
                            return false;
                        }
                    }

                    // Filter by level of qualification
                    if (levelOfQualification != null && !levelOfQualification.isEmpty()) {
                        if (!levelOfQualification.equalsIgnoreCase(program.getLevelOfQualification())) {
                            return false;
                        }
                    }

                    // Filter by sector
                    if (sector != null && !sector.isEmpty()) {
                        if (!sector.equalsIgnoreCase(program.getSector())) {
                            return false;
                        }
                    }

                    // Filter by fields of study
                    if (fieldsOfStudy != null && !fieldsOfStudy.isEmpty()) {
                        if (program.getFieldsOfStudy() == null ||
                                !program.getFieldsOfStudy().toLowerCase().contains(fieldsOfStudy.toLowerCase())) {
                            return false;
                        }
                    }

                    // Filter by croho-crebo code (in otherCodes)
                    if (crohoCeroboCode != null && !crohoCeroboCode.isEmpty()) {
                        if (program.getOtherCodes() == null) {
                            return false;
                        }
                        boolean found = program.getOtherCodes().stream()
                                .anyMatch(code -> "crohoCreboCode".equals(code.getCodeType()) &&
                                        crohoCeroboCode.equals(code.getCode()));
                        if (!found) {
                            return false;
                        }
                    }

                    return true;
                })
                .collect(Collectors.toList());
    }

    /**
     * Sort programs based on sort parameter
     */
    private List<OOAPIProgram> sortPrograms(List<OOAPIProgram> programs, String[] sort) {
        if (sort == null || sort.length == 0) {
            return programs;
        }

        List<OOAPIProgram> sorted = new ArrayList<>(programs);

        for (String sortField : sort) {
            boolean descending = sortField.startsWith("-");
            String field = descending ? sortField.substring(1) : sortField;

            sorted.sort((p1, p2) -> {
                int comparison = 0;

                switch (field.toLowerCase()) {
                    case "name":
                        comparison = compareName(p1.getName(), p2.getName());
                        break;
                    case "programid":
                        comparison = compareString(p1.getProgramId(), p2.getProgramId());
                        break;
                    case "primarycode":
                        String code1 = p1.getPrimaryCode() != null ? p1.getPrimaryCode().getCode() : null;
                        String code2 = p2.getPrimaryCode() != null ? p2.getPrimaryCode().getCode() : null;
                        comparison = compareString(code1, code2);
                        break;
                    case "programtype":
                        comparison = compareString(p1.getProgramType(), p2.getProgramType());
                        break;
                    case "teachinglanguage":
                        comparison = compareString(p1.getTeachingLanguage(), p2.getTeachingLanguage());
                        break;
                    case "level":
                        comparison = compareString(p1.getLevel(), p2.getLevel());
                        break;
                    case "sector":
                        comparison = compareString(p1.getSector(), p2.getSector());
                        break;
                    default:
                        log.warn("Unknown sort field: {}", field);
                }

                return descending ? -comparison : comparison;
            });
        }

        return sorted;
    }

    /**
     * Paginate programs
     */
    private OOAPIProgramResponse paginatePrograms(List<OOAPIProgram> programs, Integer pageSize, Integer pageNumber) {
        if (programs.isEmpty()) {
            return buildEmptyResponse();
        }

        int size = (pageSize != null && pageSize > 0) ? pageSize : 10;
        int page = (pageNumber != null && pageNumber > 0) ? pageNumber : 1;

        int totalItems = programs.size();
        int startIndex = (page - 1) * size;

        if (startIndex >= totalItems) {
            return buildEmptyResponse();
        }

        int endIndex = Math.min(startIndex + size, totalItems);
        List<OOAPIProgram> paginatedItems = programs.subList(startIndex, endIndex);

        return buildPaginatedResponse(paginatedItems, size, page, totalItems);
    }

    private int compareString(String s1, String s2) {
        if (s1 == null && s2 == null) return 0;
        if (s1 == null) return 1;
        if (s2 == null) return -1;
        return s1.compareToIgnoreCase(s2);
    }

    private int compareName(List<LocalizedString> name1, List<LocalizedString> name2) {
        String n1 = (name1 != null && !name1.isEmpty()) ? name1.get(0).getValue() : null;
        String n2 = (name2 != null && !name2.isEmpty()) ? name2.get(0).getValue() : null;
        return compareString(n1, n2);
    }
}
