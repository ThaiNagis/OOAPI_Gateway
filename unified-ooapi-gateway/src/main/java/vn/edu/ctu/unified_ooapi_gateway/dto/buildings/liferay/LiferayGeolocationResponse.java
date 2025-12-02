package vn.edu.ctu.unified_ooapi_gateway.dto.buildings.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayGeolocationResponse {
    private List<LiferayGeolocation> items;
    private Integer page;
    private Integer pageSize;
    private Integer totalCount;
    private Integer lastPage;
}
