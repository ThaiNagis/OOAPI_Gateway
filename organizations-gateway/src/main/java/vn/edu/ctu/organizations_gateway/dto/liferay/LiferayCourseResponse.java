package vn.edu.ctu.organizations_gateway.dto.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

/**
 * Response wrapper cho danh sách Courses từ Liferay Headless API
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
