package vn.edu.ctu.unified_ooapi_gateway.dto.buildings.liferay;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayBuildingResponse {
    private List<LiferayBuilding> items;
    private Integer page;
    private Integer pageSize;
    private Integer lastPage;
    private Integer totalCount;
    private List<Object> facets;
    private Map<String, Object> actions;
}
