package vn.edu.ctu.unified_ooapi_gateway.service.education_specification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay.LiferayEducationSpecification;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay.LiferayEducationSpecificationResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay.LiferayOrganization;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay.LiferayTimelineOverride;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay.LiferayTimelineOverrideResponse;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.ooapi.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service("educationSpecificationTransformService")
@RequiredArgsConstructor
public class TransformService {

    private final LiferayService liferayService;

    public Mono<OOAPIEducationSpecificationResponse> transformToOOAPI() {
        return transformToOOAPI(200, 1, null, null, null, null, null);
    }

    public Mono<OOAPIEducationSpecificationResponse> transformToOOAPI(Integer pageSize, Integer pageNumber, 
                                                                          String consumer, String q, 
                                                                          String educationSpecificationType, 
                                                                          String primaryCode, String[] sort) {
        log.debug("transformToOOAPI called with - pageSize: {}, pageNumber: {}, consumer: {}, q: {}, educationSpecificationType: {}, primaryCode: {}, sort: {}", 
                pageSize, pageNumber, consumer, q, educationSpecificationType, primaryCode, sort != null ? String.join(",", sort) : null);
        
        return liferayService.getEducationSpecifications(pageSize, pageNumber)
                .flatMap(liferayResp -> {
                    log.debug("Received {} items from Liferay", liferayResp.getItems() != null ? liferayResp.getItems().size() : 0);
                    
                    return Flux.fromIterable(liferayResp.getItems())
                        .flatMap(this::transformEducationSpecification)
                        .collectList()
                        .map(items -> {
                            log.debug("Transformed {} items to OOAPI format", items.size());
                            
                            // Apply filtering
                            List<OOAPIEducationSpecification> filteredItems = filterEducationSpecifications(
                                    items, consumer, q, educationSpecificationType, primaryCode);
                            log.debug("After filtering: {} items remaining", filteredItems.size());
                            
                            // Apply sorting
                            List<OOAPIEducationSpecification> sortedItems = sortEducationSpecifications(
                                    filteredItems, sort);
                            
                            return buildResponse(liferayResp, sortedItems);
                        });
                });
    }

        public Mono<OOAPIEducationSpecification> transformEducationSpecificationById(Long id) {
                return liferayService.getEducationSpecification(id)
                                .flatMap(this::transformEducationSpecification);
        }

    /**
     * Transform education specification by ID with timelineOverrides
     */
    public Mono<OOAPIEducationSpecification> transformEducationSpecificationByIdWithTimeline(Long id) {
        return liferayService.getEducationSpecification(id)
                .flatMap(lfSpec -> {
                    // Fetch timelineOverrides for this education specification
                    Mono<LiferayTimelineOverrideResponse> timelineOverridesMono = (lfSpec.getId() != null && lfSpec.getId() > 0)
                            ? liferayService.getTimelineOverridesByEducationSpecificationId(lfSpec.getId())
                            : Mono.just(new LiferayTimelineOverrideResponse());

                    return timelineOverridesMono.flatMap(timelineResp ->
                            transformEducationSpecificationWithTimelineOverrides(lfSpec, timelineResp)
                    );
                });
    }

    /**
     * Transform education specification by ExternalReferenceCode with timelineOverrides
     */
    public Mono<OOAPIEducationSpecification> transformEducationSpecificationByERC(String externalReferenceCode) {
        return liferayService.getEducationSpecificationByExternalReferenceCode(externalReferenceCode)
                .flatMap(lfSpec -> {
                    // Fetch timelineOverrides for this education specification
                    Mono<LiferayTimelineOverrideResponse> timelineOverridesMono = (lfSpec.getId() != null && lfSpec.getId() > 0)
                            ? liferayService.getTimelineOverridesByEducationSpecificationId(lfSpec.getId())
                            : Mono.just(new LiferayTimelineOverrideResponse());

                    return timelineOverridesMono.flatMap(timelineResp ->
                            transformEducationSpecificationWithTimelineOverrides(lfSpec, timelineResp)
                    );
                });
    }

    private Mono<OOAPIEducationSpecification> transformEducationSpecificationWithTimelineOverrides(
            LiferayEducationSpecification lfSpec,
            LiferayTimelineOverrideResponse timelineOverridesResp) {

        // Get organization
        Mono<LiferayOrganization> organizationMono = lfSpec.getOrganizationId() != null
                ? liferayService.getOrganization(lfSpec.getOrganizationId())
                : Mono.empty();

        return organizationMono.defaultIfEmpty(new LiferayOrganization()).map(org -> {
            // Build base education specification
            OOAPIEducationSpecification baseSpec = buildOOAPIEducationSpecification(lfSpec, org);

            // Build timeline overrides if present
            List<TimelineOverride> timelineOverrides = null;
            if (timelineOverridesResp != null && timelineOverridesResp.getItems() != null && !timelineOverridesResp.getItems().isEmpty()) {
                timelineOverrides = timelineOverridesResp.getItems().stream()
                        .map(to -> buildTimelineOverride(to, lfSpec, org))
                        .collect(Collectors.toList());
            }

            // Add timelineOverrides to the base spec
            return baseSpec.toBuilder()
                    .timelineOverrides(timelineOverrides)
                    .build();
        });
    }

    private TimelineOverride buildTimelineOverride(LiferayTimelineOverride lfTimelineOverride,
                                                    LiferayEducationSpecification lfSpec,
                                                    LiferayOrganization org) {
        LocalDate validFrom = null;
        LocalDate validTo = null;

        if (lfTimelineOverride.getValidFrom() != null && !lfTimelineOverride.getValidFrom().isEmpty()) {
            try {
                validFrom = OffsetDateTime.parse(lfTimelineOverride.getValidFrom()).toLocalDate();
            } catch (Exception e) {
                log.warn("Failed to parse validFrom: {}", lfTimelineOverride.getValidFrom(), e);
            }
        }

        if (lfTimelineOverride.getValidTo() != null && !lfTimelineOverride.getValidTo().isEmpty()) {
            try {
                validTo = OffsetDateTime.parse(lfTimelineOverride.getValidTo()).toLocalDate();
            } catch (Exception e) {
                log.warn("Failed to parse validTo: {}", lfTimelineOverride.getValidTo(), e);
            }
        }

        // Build nested education specification WITHOUT educationSpecificationId, validFrom/validTo, timelineOverrides
        // Use timeline's learningOutcomes instead of base spec's
        OOAPIEducationSpecification nestedSpec = buildOOAPIEducationSpecification(lfSpec, org).toBuilder()
                .educationSpecificationId(null)  // Remove ID from nested spec
                .validFrom(null)                  // Remove dates (they're in timeline override level)
                .validTo(null)
                .timelineOverrides(null)          // Remove timelineOverrides to avoid recursion
                .learningOutcomes(buildLearningOutcomes(lfTimelineOverride.getLearningOutcomes()))
                .build();

        return TimelineOverride.builder()
                .validFrom(validFrom)
                .validTo(validTo)
                .educationSpecification(nestedSpec)
                .build();
    }

    private OOAPIEducationSpecification buildOOAPIEducationSpecification(LiferayEducationSpecification lfSpec, LiferayOrganization org) {
        Map<String, Object> ext = new HashMap<>();
        // ext intentionally left empty per request

        return OOAPIEducationSpecification.builder()
                .educationSpecificationId(lfSpec.getExternalReferenceCode())
                .primaryCode(PrimaryCode.builder()
                        .codeType("identifier")
                        .code(lfSpec.getEducationSpecificationID() != null
                                ? String.valueOf(lfSpec.getEducationSpecificationID())
                                : null)
                        .build())
                .otherCodes(lfSpec.getId() != null
                        ? Collections.singletonList(
                                Code.builder()
                                        .codeType("liferayId")
                                        .code(String.valueOf(lfSpec.getId()))
                                        .build()
                        )
                        : Collections.emptyList())
                .educationSpecificationType(getPickListValue(lfSpec.getEducationSpecificationType(), "key"))
                .name(lfSpec.getName() != null
                        ? Collections.singletonList(
                                LocalizedString.builder()
                                        .language("vi-VN")
                                        .value(lfSpec.getName())
                                        .build()
                        )
                        : null)
                .abbreviation(lfSpec.getName() != null && !lfSpec.getName().isEmpty()
                        ? lfSpec.getName()
                        : (org.getShortName() != null ? org.getShortName() : null))
                .description(Collections.singletonList(
                        LocalizedString.builder().language("vi-VN").value("").build()
                ))
                .formalDocument(getPickListValue(lfSpec.getFormalDocument(), "key"))
                .level(getPickListValue(lfSpec.getLevelOfQualification(), "key"))
                .sector(getPickListValue(lfSpec.getSector(), "key"))
                .levelOfQualification(getPickListValue(lfSpec.getLevelOfQualification(), "name"))
                .fieldsOfStudy(lfSpec.getFieldsOfStudy())
                .studyLoad(buildStudyLoad(lfSpec.getStudyLoad()))
                .learningOutcomes(buildLearningOutcomes(lfSpec.getLearningOutcomes()))
                .link(lfSpec.getLink())
                .parent(lfSpec.getParentERC())
                .children(lfSpec.getChildren() != null ? lfSpec.getChildren() : Collections.emptyList())
                .organization(lfSpec.getOrganizationERC())
                .consumers(Collections.emptyList())
                .validFrom(lfSpec.getValidFrom())
                .validTo(lfSpec.getValidTo())
                .ext(ext)
                .build();
    }

    private Mono<OOAPIEducationSpecification> transformEducationSpecification(LiferayEducationSpecification lfSpec) {
        // GÃ¡Â»Âi API Ã„â€˜Ã¡Â»Æ’ lÃ¡ÂºÂ¥y thÃƒÂ´ng tin Organization
        Mono<LiferayOrganization> organizationMono = lfSpec.getOrganizationId() != null 
                ? liferayService.getOrganization(lfSpec.getOrganizationId())
                : Mono.empty();

                                return organizationMono.defaultIfEmpty(new LiferayOrganization()).map(org -> {
            Map<String, Object> ext = new HashMap<>();
            
                        // ext intentionally left empty per request

            // no timelineOverride override Ã¢â‚¬â€ always use educationSpecification's validFrom/validTo

            return OOAPIEducationSpecification.builder()
                    .educationSpecificationId(lfSpec.getExternalReferenceCode())
                    .primaryCode(PrimaryCode.builder()
                            .codeType("identifier")
                            .code(lfSpec.getEducationSpecificationID() != null 
                                    ? String.valueOf(lfSpec.getEducationSpecificationID()) 
                                    : null)
                            .build())
                    .otherCodes(lfSpec.getId() != null 
                            ? Collections.singletonList(
                                    Code.builder()
                                            .codeType("liferayId")
                                            .code(String.valueOf(lfSpec.getId()))
                                            .build()
                            )
                            : Collections.emptyList())
                    .educationSpecificationType(getPickListValue(lfSpec.getEducationSpecificationType(), "key"))
                    .name(lfSpec.getName() != null
                            ? Collections.singletonList(
                                    LocalizedString.builder()
                                            .language("vi-VN")
                                            .value(lfSpec.getName())
                                            .build()
                            )
                            : null)
                    // Abbreviation should be the value of name (if present), otherwise fall back to organization shortName
                    .abbreviation(lfSpec.getName() != null && !lfSpec.getName().isEmpty()
                            ? lfSpec.getName()
                            : (org.getShortName() != null ? org.getShortName() : null))
                    // Always provide description as localized object with empty value (vi-VN)
                    .description(Collections.singletonList(
                            LocalizedString.builder().language("vi-VN").value("").build()
                    ))
                    .formalDocument(getPickListValue(lfSpec.getFormalDocument(), "key"))
                    // Use key of levelOfQualification for OOAPI level as requested
                    .level(getPickListValue(lfSpec.getLevelOfQualification(), "key"))
                    .sector(getPickListValue(lfSpec.getSector(), "key"))
                    .levelOfQualification(getPickListValue(lfSpec.getLevelOfQualification(), "name"))
                    .fieldsOfStudy(lfSpec.getFieldsOfStudy())
                    .studyLoad(buildStudyLoad(lfSpec.getStudyLoad()))
                    .learningOutcomes(buildLearningOutcomes(lfSpec.getLearningOutcomes()))
                    .link(lfSpec.getLink())
                    .parent(lfSpec.getParentERC())
                    .children(lfSpec.getChildren() != null ? lfSpec.getChildren() : Collections.emptyList())
                    .organization(lfSpec.getOrganizationERC())
                    .consumers(Collections.emptyList())
                                        .validFrom(lfSpec.getValidFrom())
                                        .validTo(lfSpec.getValidTo())
                    .ext(ext)
                    .build();
                });
    }
    

        /**
         * Return a field from a Liferay picklist map. Preferred can be "key" or "name".
         */
        private String getPickListValue(Map<String, String> picklist, String preferred) {
                if (picklist == null) return null;
                if (preferred != null && picklist.containsKey(preferred)) {
                        return picklist.get(preferred);
                }
                // fallback to name then key
                if (picklist.containsKey("name")) return picklist.get("name");
                if (picklist.containsKey("key")) return picklist.get("key");
                return null;
        }

        /**
         * Build OOAPI StudyLoad from Liferay picklist
         * Mapping: studyLoadUnit = picklist.key, value = picklist.name
         */
        private OOAPIStudyLoad buildStudyLoad(Map<String, String> studyLoadPicklist) {
                if (studyLoadPicklist == null) return null;

                String unit = getPickListValue(studyLoadPicklist, "key");
                String value = getPickListValue(studyLoadPicklist, "name");

                return OOAPIStudyLoad.builder()
                        .studyLoadUnit(unit)
                        .value(value)
                        .build();
        }

        /**
         * Build learning outcomes from Liferay string to OOAPI format
         * Remove HTML tags like <p> and </p> (encoded as \u003Cp\u003E and \u003C/p\u003E)
         */
        private List<List<LocalizedString>> buildLearningOutcomes(String learningOutcomes) {
                if (learningOutcomes == null || learningOutcomes.trim().isEmpty()) {
                        return null;
                }
                
                // Remove HTML tags: <p>, </p> and their unicode encoded versions
                String cleanValue = learningOutcomes
                        .replaceAll("\\u003Cp\\u003E", "")  // Remove <p>
                        .replaceAll("\\u003C/p\\u003E", "") // Remove </p>
                        .replaceAll("<p>", "")               // Remove literal <p>
                        .replaceAll("</p>", "")              // Remove literal </p>
                        .trim();
                
                // Return as single learning outcome with Vietnamese language
                LocalizedString outcome = LocalizedString.builder()
                        .language("vi-VN")
                        .value(cleanValue)
                        .build();
                
                return Collections.singletonList(Collections.singletonList(outcome));
        }

    private OOAPIEducationSpecificationResponse buildResponse(LiferayEducationSpecificationResponse lf, List<OOAPIEducationSpecification> items) {
        return OOAPIEducationSpecificationResponse.builder()
                .pageSize(lf.getPageSize())
                .pageNumber(lf.getPage())
                .totalPages(lf.getLastPage())
                .hasNextPage(lf.getPage() < lf.getLastPage())
                .hasPreviousPage(lf.getPage() > 1)
                .items(items)
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Filter education specifications based on query parameters
     */
    private List<OOAPIEducationSpecification> filterEducationSpecifications(
            List<OOAPIEducationSpecification> items, String consumer, String q, 
            String educationSpecificationType, String primaryCode) {
        
        return items.stream()
                .filter(item -> {
                    // Filter by consumer
                    if (consumer != null && !consumer.isEmpty()) {
                        if (item.getConsumers() == null || 
                            item.getConsumers().stream().noneMatch(c -> c.equals(consumer))) {
                            return false;
                        }
                    }
                    
                    // Filter by q (search in name, abbreviation, description)
                    if (q != null && !q.isEmpty()) {
                        String searchTerm = q.toLowerCase();
                        boolean matchFound = false;
                        
                        // Search in name
                        if (item.getName() != null) {
                            matchFound = item.getName().stream()
                                    .anyMatch(name -> name.getValue() != null && 
                                            name.getValue().toLowerCase().contains(searchTerm));
                        }
                        
                        // Search in abbreviation
                        if (!matchFound && item.getAbbreviation() != null) {
                            matchFound = item.getAbbreviation().toLowerCase().contains(searchTerm);
                        }
                        
                        // Search in description
                        if (!matchFound && item.getDescription() != null) {
                            matchFound = item.getDescription().stream()
                                    .anyMatch(desc -> desc.getValue() != null && 
                                            desc.getValue().toLowerCase().contains(searchTerm));
                        }
                        
                        if (!matchFound) {
                            return false;
                        }
                    }
                    
                    // Filter by educationSpecificationType
                    if (educationSpecificationType != null && !educationSpecificationType.isEmpty()) {
                        if (item.getEducationSpecificationType() == null || 
                            !item.getEducationSpecificationType().equals(educationSpecificationType)) {
                            return false;
                        }
                    }
                    
                    // Filter by primaryCode
                    if (primaryCode != null && !primaryCode.isEmpty()) {
                        if (item.getPrimaryCode() == null || 
                            item.getPrimaryCode().getCode() == null ||
                            !item.getPrimaryCode().getCode().equals(primaryCode)) {
                            return false;
                        }
                    }
                    
                    return true;
                })
                .collect(Collectors.toList());
    }

    /**
     * Sort education specifications based on sort parameter
     * Format: ["attribute1", "-attribute2"] where - prefix means descending
     */
    private List<OOAPIEducationSpecification> sortEducationSpecifications(
            List<OOAPIEducationSpecification> items, String[] sort) {
        
        if (sort == null || sort.length == 0) {
            // Default sort by name ascending
            return items.stream()
                    .sorted((a, b) -> compareName(a, b, false))
                    .collect(Collectors.toList());
        }
        
        return items.stream()
                .sorted((a, b) -> {
                    for (String sortParam : sort) {
                        boolean descending = sortParam.startsWith("-");
                        String attribute = descending ? sortParam.substring(1) : sortParam;
                        
                        int comparison = 0;
                        switch (attribute) {
                            case "educationSpecificationType":
                                comparison = compareString(
                                        a.getEducationSpecificationType(), 
                                        b.getEducationSpecificationType(), 
                                        descending);
                                break;
                            case "name":
                                comparison = compareName(a, b, descending);
                                break;
                            case "primaryCode":
                                comparison = comparePrimaryCode(a, b, descending);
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

    private int compareName(OOAPIEducationSpecification a, OOAPIEducationSpecification b, boolean descending) {
        String nameA = (a.getName() != null && !a.getName().isEmpty()) 
                ? a.getName().get(0).getValue() : "";
        String nameB = (b.getName() != null && !b.getName().isEmpty()) 
                ? b.getName().get(0).getValue() : "";
        return descending ? nameB.compareTo(nameA) : nameA.compareTo(nameB);
    }

    private int comparePrimaryCode(OOAPIEducationSpecification a, OOAPIEducationSpecification b, boolean descending) {
        String codeA = (a.getPrimaryCode() != null) ? a.getPrimaryCode().getCode() : "";
        String codeB = (b.getPrimaryCode() != null) ? b.getPrimaryCode().getCode() : "";
        return descending ? codeB.compareTo(codeA) : codeA.compareTo(codeB);
    }
}