package vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIEducationSpecificationResponse {
    private Integer pageSize;
    private Integer pageNumber;
    private Boolean hasPreviousPage;
    private Boolean hasNextPage;
    private Integer totalPages;
    private List<OOAPIEducationSpecification> items;
    private Map<String, Object> ext;
}
