package vn.edu.ctu.program_gateway.dto.liferay;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * DTO cho Response từ Liferay Cost API
 * Endpoint: /o/c/offerings/{offeringId}/priceInformation
 */
@Data
public class LiferayCostResponse {
    private List<LiferayCost> items;
    private Integer page;
    private Integer pageSize;
    private Integer lastPage;
    private Integer totalCount;
    private Map<String, Object> actions;
    private List<Object> facets;
}
