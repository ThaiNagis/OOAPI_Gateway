package vn.edu.ctu.unified_ooapi_gateway.dto.group.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayGroupResponse {
    private List<LiferayGroup> items;
    private Integer page;
    private Integer pageSize;
    private Integer lastPage;
    private Integer totalCount;
}