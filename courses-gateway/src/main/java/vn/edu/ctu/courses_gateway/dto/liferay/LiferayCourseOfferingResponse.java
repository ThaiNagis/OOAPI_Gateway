package vn.edu.ctu.courses_gateway.dto.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayCourseOfferingResponse {
    private Integer page;
    private Integer pageSize;
    private Integer lastPage;
    private Integer totalCount;
    private List<LiferayCourseOffering> items;
}
