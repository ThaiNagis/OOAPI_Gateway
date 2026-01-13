package vn.edu.ctu.offering_gateway.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import vn.edu.ctu.offering_gateway.dto.liferay.LiferayGroup;
import vn.edu.ctu.offering_gateway.dto.liferay.LiferayGroupResponse;
import vn.edu.ctu.offering_gateway.dto.ooapi.*;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GroupTransformService {

    private final LiferayService liferayService;

    /**
     * Chuyển đổi danh sách Groups cho một Offering (theo ID) sang chuẩn OOAPI
     */
    public Mono<GroupsResponse> transformGroupsForOffering(Long offeringId, Integer pageSize, Integer pageNumber,
                                                            String consumer, String q, String groupType, String sort) {
        log.info("🚀 Starting Groups transformation to OOAPI for Offering ID: {} with filters", offeringId);

        return liferayService.getGroupsForOffering(offeringId, pageSize, pageNumber, q, groupType, sort)
                .map(lfResponse -> transformGroupsResponse(lfResponse, consumer));
    }

    /**
     * Chuyển đổi danh sách Groups cho một Offering (theo ERC) sang chuẩn OOAPI
     * Lấy offering trước để có ID, sau đó dùng ID để lấy groups
     */
    public Mono<GroupsResponse> transformGroupsForOfferingByErc(String offeringErc, Integer pageSize, Integer pageNumber,
                                                                  String consumer, String q, String groupType, String sort) {
        log.info("🚀 Starting Groups transformation to OOAPI for Offering ERC: {} with filters", offeringErc);

        // Bước 1: Lấy offering theo ERC để có ID
        return liferayService.getOfferingByErc(offeringErc)
                .flatMap(offering -> {
                    log.debug("Found offering with ID: {} for ERC: {}", offering.getId(), offeringErc);
                    // Bước 2: Dùng ID để lấy groups
                    return liferayService.getGroupsForOffering(offering.getId(), pageSize, pageNumber, q, groupType, sort);
                })
                .map(lfResponse -> transformGroupsResponse(lfResponse, consumer));
    }

    /**
     * Chuyển đổi LiferayGroupResponse thành GroupsResponse (OOAPI)
     * Lọc theo consumer nếu có
     */
    private GroupsResponse transformGroupsResponse(LiferayGroupResponse lfResponse, String consumerFilter) {
        if (lfResponse.getItems() == null || lfResponse.getItems().isEmpty()) {
            log.warn("⚠️ No groups found in response");
            return GroupsResponse.builder()
                    .pageSize(0)
                    .pageNumber(1)
                    .hasPreviousPage(false)
                    .hasNextPage(false)
                    .totalPages(0)
                    .items(Collections.emptyList())
                    .ext(new HashMap<>())
                    .build();
        }

        log.info("✅ Transforming {} groups", lfResponse.getItems().size());

        // Transform từng group
        List<Group> ooapiGroups = lfResponse.getItems().stream()
                .map(this::transformSingleGroup)
                .collect(Collectors.toList());

        // Lọc theo consumer nếu có (client-side filtering vì Liferay không hỗ trợ)
        if (consumerFilter != null && !consumerFilter.isEmpty()) {
            log.debug("Filtering groups by consumer: {}", consumerFilter);
            ooapiGroups = ooapiGroups.stream()
                    .filter(group -> group.getConsumers() != null && 
                            group.getConsumers().stream()
                                .anyMatch(c -> consumerFilter.equals(c.getConsumerKey())))
                    .collect(Collectors.toList());
        }

        // Tính toán pagination
        Integer currentPage = lfResponse.getPage() != null ? lfResponse.getPage() : 1;
        Integer pageSize = lfResponse.getPageSize() != null ? lfResponse.getPageSize() : 20;
        Integer totalCount = lfResponse.getTotalCount() != null ? lfResponse.getTotalCount() : 0;
        Integer lastPage = lfResponse.getLastPage() != null ? lfResponse.getLastPage() : 1;

        boolean hasPrevious = currentPage > 1;
        boolean hasNext = currentPage < lastPage;

        return GroupsResponse.builder()
                .pageSize(pageSize)
                .pageNumber(currentPage)
                .hasPreviousPage(hasPrevious)
                .hasNextPage(hasNext)
                .totalPages(lastPage)
                .items(ooapiGroups)
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Chuyển đổi một LiferayGroup thành Group (OOAPI)
     */
    private Group transformSingleGroup(LiferayGroup lfGroup) {
        log.debug("Transforming group ID: {}", lfGroup.getId());

        // Primary Code
        PrimaryCode primaryCode = PrimaryCode.builder()
                .codeType("identifier")
                .code(lfGroup.getPrimaryCode() != null ? lfGroup.getPrimaryCode() : lfGroup.getGroupsID())
                .build();

        // Name và Description
        List<LocalizedString> names = wrapInLocalizedString(lfGroup.getName());
        List<LocalizedString> descriptions = wrapInLocalizedString(lfGroup.getDescription());

        // Group Type
        String groupTypeValue = getPickListValue(lfGroup.getGroupType(), "key", "learning group");

        // Other Codes
        List<Code> otherCodes = new ArrayList<>();
        if (lfGroup.getOtherCodes() != null && !lfGroup.getOtherCodes().isEmpty()) {
            otherCodes.add(Code.builder()
                    .codeType("identifier")
                    .code(lfGroup.getOtherCodes())
                    .build());
        }
        otherCodes.add(Code.builder()
                .codeType("liferayId")
                .code(String.valueOf(lfGroup.getId()))
                .build());

        return Group.builder()
                .groupId(lfGroup.getExternalReferenceCode())
                .primaryCode(primaryCode)
                .groupType(groupTypeValue)
                .name(names)
                .description(descriptions)
                .startDate(formatDate(lfGroup.getStartDate()))
                .endDate(formatDate(lfGroup.getEndDate()))
                .personCount(lfGroup.getPersonCount())
                .otherCodes(otherCodes)
                .consumers(Collections.emptyList())
                .organization(lfGroup.getOrganizationERC())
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
        return dateTimeString.substring(0, 10);
    }
}
