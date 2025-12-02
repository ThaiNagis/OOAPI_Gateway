package vn.edu.ctu.unified_ooapi_gateway.dto.program.liferay;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * DTO cho Response tá»« Liferay ProgramOffering API
 * Endpoint: /o/c/programs/{programId}/offerings
 */
@Data
public class LiferayProgramOfferingResponse {
    private List<LiferayProgramOffering> items;
    private Integer page;
    private Integer pageSize;
    private Integer lastPage;
    private Integer totalCount;
    private Map<String, Object> actions;
    private List<Object> facets;
}
