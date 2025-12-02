package vn.edu.ctu.unified_ooapi_gateway.dto.courses.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayCourseTimelineOverrideResponse {
    private List<LiferayCourseTimelineOverride> items;
    private Integer page;
    private Integer pageSize;
    private Integer lastPage;
    private Integer totalCount;
}
