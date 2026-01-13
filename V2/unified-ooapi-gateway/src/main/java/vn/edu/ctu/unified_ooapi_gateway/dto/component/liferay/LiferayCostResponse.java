package vn.edu.ctu.unified_ooapi_gateway.dto.component.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayCostResponse {
    private List<LiferayCost> items;
    private Integer page;
    private Integer pageSize;
    private Integer lastPage;
    private Long totalCount;
}
