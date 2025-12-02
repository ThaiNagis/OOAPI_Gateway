package vn.edu.ctu.unified_ooapi_gateway.dto.courses.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayComponentResponse {
    private List<LiferayComponent> items;
    private Integer page;
    private Integer pageSize;
    private Integer totalCount;
    private Integer lastPage;
}
