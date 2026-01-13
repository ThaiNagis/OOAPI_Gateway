package vn.edu.ctu.group_gateway.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import vn.edu.ctu.group_gateway.dto.GroupQueryParams;
import vn.edu.ctu.group_gateway.dto.liferay.LiferayGroup;
import vn.edu.ctu.group_gateway.dto.liferay.LiferayGroupResponse;
import vn.edu.ctu.group_gateway.dto.ooapi.*; // Import tất cả DTO con

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransformService {

    private final LiferayService liferayService;

    /**
     * Chuyển đổi response từ Liferay sang chuẩn OOAPI
     * @param params Query parameters để filter, search, sort, và phân trang
     * @return Mono chứa OOAPIGroupResponse
     */
    public Mono<OOAPIGroupResponse> transformToOOAPI(GroupQueryParams params) {
        log.info("🚀 Starting Group transformation to OOAPI with params: {}", params);
        return liferayService.getGroups()
                .map(liferayResp -> { // Dùng .map vì không cần gọi API phụ (non-blocking)
                    // Xử lý trường hợp không có item nào
                    if (liferayResp == null || liferayResp.getItems() == null || liferayResp.getItems().isEmpty()) {
                        log.warn("⚠️ No groups received from Liferay or items list is null/empty.");
                        return buildEmptyResponse(); // Trả về response rỗng
                    }

                    log.info("📦 Received {} group items from Liferay. Processing...", liferayResp.getItems().size());

                    // Chuyển đổi đồng bộ từng item
                    Stream<OOAPIGroup> ooapiStream = liferayResp.getItems().stream()
                            .map(this::transformSingleGroup); // Gọi hàm chuyển đổi cho từng item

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

                    log.info("✅ Successfully transformed and filtered {} items (showing {} items on page {})", 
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
     * Chuyển đổi một LiferayGroup thành OOAPIGroup
     */
    private OOAPIGroup transformSingleGroup(LiferayGroup lfGroup) {
        if (lfGroup == null) {
            return null;
        }
        log.debug("Transforming group: '{}' (ID: {})", lfGroup.getName(), lfGroup.getId());

        // Lấy groupType từ picklist key
        String ooapiType = getPickListValue(lfGroup.getGroupType(), "key", "learning group");

        // Tạo PrimaryCode (Ưu tiên primaryCode, nếu không có thì dùng groupsID)
        PrimaryCode primaryCode = PrimaryCode.builder()
                .codeType("identifier")
                .code(lfGroup.getPrimaryCode() != null ? lfGroup.getPrimaryCode() : lfGroup.getGroupsID())
                .build();
        
        // Tạo OtherCodes
        List<Code> otherCodes = new java.util.ArrayList<>();
        if (lfGroup.getOtherCodes() != null && !lfGroup.getOtherCodes().isEmpty()) {
            otherCodes.add(Code.builder().codeType("legacyCode").code(lfGroup.getOtherCodes()).build());
        }
        otherCodes.add(Code.builder().codeType("liferayId").code(String.valueOf(lfGroup.getId())).build());


        // Tạo danh sách tên đa ngôn ngữ (hiện chỉ có tiếng Việt)
        List<LocalizedString> names = wrapInLocalizedString(lfGroup.getName());

        // Tạo danh sách mô tả đa ngôn ngữ (hiện chỉ có tiếng Việt)
        List<LocalizedString> descriptions = wrapInLocalizedString(lfGroup.getDescription());
        
        // Định dạng lại ngày (Bỏ phần T...Z)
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
                .organization(lfGroup.getOrganizationERC()) // Lấy ERC của Organization
                .consumers(Collections.emptyList())
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Xây dựng response OOAPI hoàn chỉnh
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
     * Xây dựng response OOAPI rỗng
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
     * Định dạng ngày "yyyy-MM-ddTHH:mm:ss.SSSZ" sang "yyyy-MM-dd"
     */
     private String formatDate(String dateTimeString) {
        if (dateTimeString == null || dateTimeString.length() < 10) {
            return null;
        }
        return dateTimeString.substring(0, 10); // Lấy 10 ký tự đầu tiên
     }

    /**
     * Lấy một Group theo ID (hỗ trợ cả numeric ID và ERC)
     */
    public Mono<OOAPIGroup> getGroupById(String groupId) {
        log.info("🔍 Fetching group by ID: {}", groupId);
        
        return liferayService.getGroupById(groupId)
                .map(liferayGroup -> {
                    if (liferayGroup == null) {
                        log.warn("⚠️ Group not found: {}", groupId);
                        return null;
                    }
                    log.info("✅ Found group: {} (ID: {})", liferayGroup.getName(), liferayGroup.getId());
                    return transformSingleGroup(liferayGroup);
                })
                .doOnError(e -> log.error("❌ Error fetching group {}", groupId, e));
    }
}