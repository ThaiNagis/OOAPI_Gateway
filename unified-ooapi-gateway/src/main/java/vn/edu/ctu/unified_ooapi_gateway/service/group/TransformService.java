package vn.edu.ctu.unified_ooapi_gateway.service.group;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.group.GroupQueryParams;
import vn.edu.ctu.unified_ooapi_gateway.dto.group.liferay.LiferayGroup;
import vn.edu.ctu.unified_ooapi_gateway.dto.group.liferay.LiferayGroupResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.group.ooapi.*; // Import tÃ¡ÂºÂ¥t cÃ¡ÂºÂ£ DTO con

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service("groupTransformService")
@RequiredArgsConstructor
public class TransformService {

    private final LiferayService liferayService;

    /**
     * ChuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i response tÃ¡Â»Â« Liferay sang chuÃ¡ÂºÂ©n OOAPI
     * @param params Query parameters Ã„â€˜Ã¡Â»Æ’ filter, search, sort, vÃƒÂ  phÃƒÂ¢n trang
     * @return Mono chÃ¡Â»Â©a OOAPIGroupResponse
     */
    public Mono<OOAPIGroupResponse> transformToOOAPI(GroupQueryParams params) {
        log.info("Ã°Å¸Å¡â‚¬ Starting Group transformation to OOAPI with params: {}", params);
        return liferayService.getGroups()
                .map(liferayResp -> { // DÃƒÂ¹ng .map vÃƒÂ¬ khÃƒÂ´ng cÃ¡ÂºÂ§n gÃ¡Â»Âi API phÃ¡Â»Â¥ (non-blocking)
                    // XÃ¡Â»Â­ lÃƒÂ½ trÃ†Â°Ã¡Â»Âng hÃ¡Â»Â£p khÃƒÂ´ng cÃƒÂ³ item nÃƒÂ o
                    if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("Ã¢Å¡Â Ã¯Â¸Â No groups received from Liferay or items list is null/empty.");
                        return buildEmptyResponse(); // TrÃ¡ÂºÂ£ vÃ¡Â»Â response rÃ¡Â»â€”ng
                    }

                    log.info("Ã°Å¸â€œÂ¦ Received {} group items from Liferay. Processing...", liferayResp.getItems().size());

                    // ChuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i Ã„â€˜Ã¡Â»â€œng bÃ¡Â»â„¢ tÃ¡Â»Â«ng item
                    Stream<OOAPIGroup> ooapiStream = liferayResp.getItems().stream()
                            .map(this::transformSingleGroup); // GÃ¡Â»Âi hÃƒÂ m chuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i cho tÃ¡Â»Â«ng item

                    // Apply filters
                    if (params != null) {
                        // Filter by primaryCode
                        if (params.getPrimaryCode() != null && !params.getPrimaryCode().isEmpty()) {
                            final String primaryCodeFilter = params.getPrimaryCode().toLowerCase();
                            ooapiStream = ooapiStream.filter(group -> 
                                group.getPrimaryCode() != null && 
                                group.getPrimaryCode().getCode() != null &&
                                group.getPrimaryCode().getCode().toLowerCase().contains(primaryCodeFilter)
                            );
                        }

                        // Filter by groupType
                        if (params.getGroupType() != null && !params.getGroupType().isEmpty()) {
                            final String groupTypeFilter = params.getGroupType().toLowerCase();
                            ooapiStream = ooapiStream.filter(group -> 
                                group.getGroupType() != null && 
                                group.getGroupType().toLowerCase().equals(groupTypeFilter)
                            );
                        }

                        // Filter by consumer
                        if (params.getConsumer() != null && !params.getConsumer().isEmpty()) {
                            final String consumerFilter = params.getConsumer();
                            ooapiStream = ooapiStream.filter(group -> 
                                group.getConsumers() != null && 
                                group.getConsumers().stream().anyMatch(c -> 
                                    c.getConsumerKey() != null && c.getConsumerKey().equals(consumerFilter)
                                )
                            );
                        }

                        // Search by q (name, abbreviation, description)
                        if (params.getQ() != null && !params.getQ().isEmpty()) {
                            final String searchQuery = params.getQ().toLowerCase();
                            ooapiStream = ooapiStream.filter(group -> {
                                boolean matchesName = group.getName() != null && 
                                    group.getName().stream().anyMatch(name -> 
                                        name.getValue() != null && name.getValue().toLowerCase().contains(searchQuery)
                                    );
                                boolean matchesDescription = group.getDescription() != null && 
                                    group.getDescription().stream().anyMatch(desc -> 
                                        desc.getValue() != null && desc.getValue().toLowerCase().contains(searchQuery)
                                    );
                                // Note: abbreviation is not in current OOAPIGroup, add if needed
                                return matchesName || matchesDescription;
                            });
                        }
                    }

                    // Convert to list before sorting and pagination
                    List<OOAPIGroup> filteredItems = ooapiStream.collect(Collectors.toList());

                    // Apply sorting
                    if (params != null && params.getSort() != null && !params.getSort().isEmpty()) {
                        filteredItems = applySorting(filteredItems, params.getSort());
                    }

                    // Calculate pagination
                    int pageSize = (params != null && params.getPageSize() != null) ? params.getPageSize() : 10;
                    int pageNumber = (params != null && params.getPageNumber() != null) ? params.getPageNumber() : 1;
                    
                    int totalItems = filteredItems.size();
                    int totalPages = (int) Math.ceil((double) totalItems / pageSize);
                    int startIndex = (pageNumber - 1) * pageSize;
                    int endIndex = Math.min(startIndex + pageSize, totalItems);

                    // Apply pagination
                    List<OOAPIGroup> paginatedItems = (startIndex < totalItems) 
                        ? filteredItems.subList(startIndex, endIndex) 
                        : Collections.emptyList();

                    log.info("Ã¢Å“â€¦ Successfully transformed and filtered {} items (showing {} items on page {})", 
                        totalItems, paginatedItems.size(), pageNumber);
                    
                    return OOAPIGroupResponse.builder()
                            .pageSize(pageSize)
                            .pageNumber(pageNumber)
                            .totalPages(totalPages)
                            .hasNextPage(pageNumber < totalPages)
                            .hasPreviousPage(pageNumber > 1)
                            .items(paginatedItems)
                            .ext(new HashMap<>())
                            .build();
                });
    }

    /**
     * Apply sorting to the list of groups
     */
    private List<OOAPIGroup> applySorting(List<OOAPIGroup> items, List<String> sortParams) {
        if (sortParams == null || sortParams.isEmpty()) {
            return items;
        }

        Comparator<OOAPIGroup> comparator = null;

        for (String sortParam : sortParams) {
            boolean descending = sortParam.startsWith("-");
            String field = descending ? sortParam.substring(1) : sortParam;

            Comparator<OOAPIGroup> fieldComparator = null;

            switch (field.toLowerCase()) {
                case "groupid":
                    fieldComparator = Comparator.comparing(
                        g -> g.getGroupId() != null ? g.getGroupId() : "",
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
                    );
                    break;
                case "name":
                    fieldComparator = Comparator.comparing(
                        g -> g.getName() != null && !g.getName().isEmpty() && g.getName().get(0).getValue() != null 
                            ? g.getName().get(0).getValue() : "",
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
                    );
                    break;
                case "startdate":
                    fieldComparator = Comparator.comparing(
                        g -> g.getStartDate() != null ? g.getStartDate() : "",
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
                    );
                    break;
                default:
                    log.warn("Unknown sort field: {}, skipping", field);
                    continue;
            }

            if (fieldComparator != null) {
                if (descending) {
                    fieldComparator = fieldComparator.reversed();
                }
                comparator = (comparator == null) ? fieldComparator : comparator.thenComparing(fieldComparator);
            }
        }

        if (comparator != null) {
            items.sort(comparator);
        }

        return items;
    }

    /**
     * ChuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i mÃ¡Â»â„¢t LiferayGroup thÃƒÂ nh OOAPIGroup
     */
    private OOAPIGroup transformSingleGroup(LiferayGroup lfGroup) {
        if (lfGroup == null) {
            return null;
        }
        log.debug("Transforming group: '{}' (ID: {})", lfGroup.getName(), lfGroup.getId());

        // LÃ¡ÂºÂ¥y groupType tÃ¡Â»Â« picklist key
        String ooapiType = getPickListValue(lfGroup.getGroupType(), "key", "learning group");

        // TÃ¡ÂºÂ¡o PrimaryCode (Ã†Â¯u tiÃƒÂªn primaryCode, nÃ¡ÂºÂ¿u khÃƒÂ´ng cÃƒÂ³ thÃƒÂ¬ dÃƒÂ¹ng groupsID)
        PrimaryCode primaryCode = PrimaryCode.builder()
                .codeType("identifier")
                .code(lfGroup.getPrimaryCode() != null ? lfGroup.getPrimaryCode() : lfGroup.getGroupsID())
                .build();
        
        // TÃ¡ÂºÂ¡o OtherCodes
        List<Code> otherCodes = new java.util.ArrayList<>();
        if (lfGroup.getOtherCodes() != null && !lfGroup.getOtherCodes().isEmpty()) {
            otherCodes.add(Code.builder().codeType("legacyCode").code(lfGroup.getOtherCodes()).build());
        }
        otherCodes.add(Code.builder().codeType("liferayId").code(String.valueOf(lfGroup.getId())).build());


        // TÃ¡ÂºÂ¡o danh sÃƒÂ¡ch tÃƒÂªn Ã„â€˜a ngÃƒÂ´n ngÃ¡Â»Â¯ (hiÃ¡Â»â€¡n chÃ¡Â»â€° cÃƒÂ³ tiÃ¡ÂºÂ¿ng ViÃ¡Â»â€¡t)
        List<LocalizedString> names = wrapInLocalizedString(lfGroup.getName());

        // TÃ¡ÂºÂ¡o danh sÃƒÂ¡ch mÃƒÂ´ tÃ¡ÂºÂ£ Ã„â€˜a ngÃƒÂ´n ngÃ¡Â»Â¯ (hiÃ¡Â»â€¡n chÃ¡Â»â€° cÃƒÂ³ tiÃ¡ÂºÂ¿ng ViÃ¡Â»â€¡t)
        List<LocalizedString> descriptions = wrapInLocalizedString(lfGroup.getDescription());
        
        // Ã„ÂÃ¡Â»â€¹nh dÃ¡ÂºÂ¡ng lÃ¡ÂºÂ¡i ngÃƒÂ y (BÃ¡Â»Â phÃ¡ÂºÂ§n T...Z)
        String startDate = formatDate(lfGroup.getStartDate());
        String endDate = formatDate(lfGroup.getEndDate());

        return OOAPIGroup.builder()
                .groupId(lfGroup.getExternalReferenceCode())
                .primaryCode(primaryCode)
                .groupType(ooapiType)
                .name(names)
                .description(descriptions)
                .startDate(startDate)
                .endDate(endDate)
                .personCount(lfGroup.getPersonCount())
                .otherCodes(otherCodes)
                .organization(lfGroup.getOrganizationERC()) // LÃ¡ÂºÂ¥y ERC cÃ¡Â»Â§a Organization
                .consumers(Collections.emptyList())
                .ext(new HashMap<>())
                .build();
    }

    /**
     * XÃƒÂ¢y dÃ¡Â»Â±ng response OOAPI hoÃƒÂ n chÃ¡Â»â€°nh
     */
    private OOAPIGroupResponse buildResponse(LiferayGroupResponse lf, List<OOAPIGroup> items) {
        int currentPage = (lf.getPage() != null) ? lf.getPage() : 1;
        int lastPage = (lf.getLastPage() != null) ? lf.getLastPage() : 1;

        return OOAPIGroupResponse.builder()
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
     * XÃƒÂ¢y dÃ¡Â»Â±ng response OOAPI rÃ¡Â»â€”ng
     */
    private OOAPIGroupResponse buildEmptyResponse() {
        return OOAPIGroupResponse.builder()
                .pageSize(0)
                .pageNumber(1)
                .totalPages(1)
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
     * Ã„ÂÃ¡Â»â€¹nh dÃ¡ÂºÂ¡ng ngÃƒÂ y "yyyy-MM-ddTHH:mm:ss.SSSZ" sang "yyyy-MM-dd"
     */
     private String formatDate(String dateTimeString) {
        if (dateTimeString == null || dateTimeString.length() < 10) {
            return null;
        }
        return dateTimeString.substring(0, 10); // LÃ¡ÂºÂ¥y 10 kÃƒÂ½ tÃ¡Â»Â± Ã„â€˜Ã¡ÂºÂ§u tiÃƒÂªn
     }

    /**
     * LÃ¡ÂºÂ¥y mÃ¡Â»â„¢t Group theo ID (hÃ¡Â»â€” trÃ¡Â»Â£ cÃ¡ÂºÂ£ numeric ID vÃƒÂ  ERC)
     */
    public Mono<OOAPIGroup> getGroupById(String groupId) {
        log.info("Ã°Å¸â€Â Fetching group by ID: {}", groupId);
        
        return liferayService.getGroupById(groupId)
                .map(liferayGroup -> {
                    if (liferayGroup == null) {
                        log.warn("Ã¢Å¡Â Ã¯Â¸Â Group not found: {}", groupId);
                        return null;
                    }
                    log.info("Ã¢Å“â€¦ Found group: {} (ID: {})", liferayGroup.getName(), liferayGroup.getId());
                    return transformSingleGroup(liferayGroup);
                })
                .doOnError(e -> log.error("Ã¢ÂÅ’ Error fetching group {}", groupId, e));
    }
}