package vn.edu.ctu.unified_ooapi_gateway.service.offering;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import vn.edu.ctu.unified_ooapi_gateway.dto.offering.liferay.LiferayGroup;
import vn.edu.ctu.unified_ooapi_gateway.dto.offering.liferay.LiferayGroupResponse;
import vn.edu.ctu.unified_ooapi_gateway.dto.offering.ooapi.*;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service("offeringGroupTransformService")
@RequiredArgsConstructor
public class GroupTransformService {

    private final LiferayService liferayService;

    /**
     * ChuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i danh sÃƒÂ¡ch Groups cho mÃ¡Â»â„¢t Offering (theo ID) sang chuÃ¡ÂºÂ©n OOAPI
     */
    public Mono<GroupsResponse> transformGroupsForOffering(Long offeringId, Integer pageSize, Integer pageNumber,
                                                            String consumer, String q, String groupType, String sort) {
        log.info("Ã°Å¸Å¡â‚¬ Starting Groups transformation to OOAPI for Offering ID: {} with filters", offeringId);

        return liferayService.getGroupsForOffering(offeringId, pageSize, pageNumber, q, groupType, sort)
                .map(lfResponse -> transformGroupsResponse(lfResponse, consumer));
    }

    /**
     * ChuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i danh sÃƒÂ¡ch Groups cho mÃ¡Â»â„¢t Offering (theo ERC) sang chuÃ¡ÂºÂ©n OOAPI
     * LÃ¡ÂºÂ¥y offering trÃ†Â°Ã¡Â»â€ºc Ã„â€˜Ã¡Â»Æ’ cÃƒÂ³ ID, sau Ã„â€˜ÃƒÂ³ dÃƒÂ¹ng ID Ã„â€˜Ã¡Â»Æ’ lÃ¡ÂºÂ¥y groups
     */
    public Mono<GroupsResponse> transformGroupsForOfferingByErc(String offeringErc, Integer pageSize, Integer pageNumber,
                                                                  String consumer, String q, String groupType, String sort) {
        log.info("Ã°Å¸Å¡â‚¬ Starting Groups transformation to OOAPI for Offering ERC: {} with filters", offeringErc);

        // BÃ†Â°Ã¡Â»â€ºc 1: LÃ¡ÂºÂ¥y offering theo ERC Ã„â€˜Ã¡Â»Æ’ cÃƒÂ³ ID
        return liferayService.getOfferingByErc(offeringErc)
                .flatMap(offering -> {
                    log.debug("Found offering with ID: {} for ERC: {}", offering.getId(), offeringErc);
                    // BÃ†Â°Ã¡Â»â€ºc 2: DÃƒÂ¹ng ID Ã„â€˜Ã¡Â»Æ’ lÃ¡ÂºÂ¥y groups
                    return liferayService.getGroupsForOffering(offering.getId(), pageSize, pageNumber, q, groupType, sort);
                })
                .map(lfResponse -> transformGroupsResponse(lfResponse, consumer));
    }

    /**
     * ChuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i LiferayGroupResponse thÃƒÂ nh GroupsResponse (OOAPI)
     * LÃ¡Â»Âc theo consumer nÃ¡ÂºÂ¿u cÃƒÂ³
     */
    private GroupsResponse transformGroupsResponse(LiferayGroupResponse lfResponse, String consumerFilter) {
        if (lfResponse.getItems() == null || lfResponse.getItems().isEmpty()) {
            log.warn("Ã¢Å¡Â Ã¯Â¸Â No groups found in response");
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

        log.info("Ã¢Å“â€¦ Transforming {} groups", lfResponse.getItems().size());

        // Transform tÃ¡Â»Â«ng group
        List<Group> ooapiGroups = lfResponse.getItems().stream()
                .map(this::transformSingleGroup)
                .collect(Collectors.toList());

        // LÃ¡Â»Âc theo consumer nÃ¡ÂºÂ¿u cÃƒÂ³ (client-side filtering vÃƒÂ¬ Liferay khÃƒÂ´ng hÃ¡Â»â€” trÃ¡Â»Â£)
        if (consumerFilter != null && !consumerFilter.isEmpty()) {
            log.debug("Filtering groups by consumer: {}", consumerFilter);
            ooapiGroups = ooapiGroups.stream()
                    .filter(group -> group.getConsumers() != null && 
                            group.getConsumers().stream()
                                .anyMatch(c -> consumerFilter.equals(c.getConsumerKey())))
                    .collect(Collectors.toList());
        }

        // TÃƒÂ­nh toÃƒÂ¡n pagination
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
     * ChuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i mÃ¡Â»â„¢t LiferayGroup thÃƒÂ nh Group (OOAPI)
     */
    private Group transformSingleGroup(LiferayGroup lfGroup) {
        log.debug("Transforming group ID: {}", lfGroup.getId());

        // Primary Code
        PrimaryCode primaryCode = PrimaryCode.builder()
                .codeType("identifier")
                .code(lfGroup.getPrimaryCode() != null ? lfGroup.getPrimaryCode() : lfGroup.getGroupsID())
                .build();

        // Name vÃƒÂ  Description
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
        return dateTimeString.substring(0, 10);
    }
}
