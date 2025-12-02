package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

/**
 * Response wrapper cho danh sÃ¡ch Courses tá»« Liferay Headless API
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayCourseResponse {
    private Integer page;
    private Integer pageSize;
    private Integer lastPage;
    private Integer totalCount;
    private List<LiferayCourse> items;
}
