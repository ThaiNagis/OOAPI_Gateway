package vn.edu.ctu.organizations_gateway.dto.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * OOAPI EducationSpecification Response với pagination
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIEducationSpecificationResponse {
    @JsonProperty("pageSize")
    private Integer pageSize;
    
    @JsonProperty("pageNumber")
    private Integer pageNumber;
    
    @JsonProperty("hasPreviousPage")
    private Boolean hasPreviousPage;
    
    @JsonProperty("hasNextPage")
    private Boolean hasNextPage;
    
    @JsonProperty("totalPages")
    private Integer totalPages;
    
    @JsonProperty("items")
    private List<OOAPIEducationSpecification> items;
    
    @JsonProperty("ext")
    private Map<String, Object> ext;
}
