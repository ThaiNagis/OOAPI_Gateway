package vn.edu.ctu.unified_ooapi_gateway.dto.offering.liferay;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class LiferayAssociationResponse {
    private Integer page;
    private Integer pageSize;
    private Integer totalCount;
    private Integer lastPage;
    private List<LiferayAssociation> items;
    private Map<String, Object> actions;
    private List<Object> facets;
}
