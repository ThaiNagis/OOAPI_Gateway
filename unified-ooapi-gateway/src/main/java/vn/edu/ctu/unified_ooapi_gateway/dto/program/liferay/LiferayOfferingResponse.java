package vn.edu.ctu.unified_ooapi_gateway.dto.program.liferay;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * DTO cho Response tá»« Liferay Offering API
 * Endpoint: /o/c/programofferings/{programOfferingId}/96e1382c-6ff1-923e-fb42-977ae74322b2
 */
@Data
public class LiferayOfferingResponse {
    private List<LiferayOffering> items;
    private Integer page;
    private Integer pageSize;
    private Integer lastPage;
    private Integer totalCount;
    private Map<String, Object> actions;
    private List<Object> facets;
}
