package vn.edu.ctu.unified_ooapi_gateway.dto.program.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * DTO cho Response cá»§a OOAPI Course (vá»›i phÃ¢n trang)
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPICourseResponse {
    private Integer pageSize;
    private Integer pageNumber;
    private Boolean hasPreviousPage;
    private Boolean hasNextPage;
    private Integer totalPages;
    private List<OOAPICourse> items;
    private Map<String, Object> ext;
}
