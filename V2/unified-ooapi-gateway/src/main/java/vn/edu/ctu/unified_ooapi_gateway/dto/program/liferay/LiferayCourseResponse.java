package vn.edu.ctu.unified_ooapi_gateway.dto.program.liferay;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * DTO cho Response tá»« Liferay Course API
 * Endpoint: /o/c/programs/{programId}/program
 */
@Data
public class LiferayCourseResponse {
    private List<LiferayCourse> items;
    private Integer page;
    private Integer pageSize;
    private Integer lastPage;
    private Integer totalCount;
    private Map<String, Object> actions;
    private List<Object> facets;
}
