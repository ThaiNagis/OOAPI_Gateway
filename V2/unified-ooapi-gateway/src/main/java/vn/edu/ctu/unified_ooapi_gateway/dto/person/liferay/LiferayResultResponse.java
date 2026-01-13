package vn.edu.ctu.unified_ooapi_gateway.dto.person.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayResultResponse {
    private List<LiferayResult> items;
    private Integer totalCount;
    private Integer page;
    private Integer pageSize;
}
