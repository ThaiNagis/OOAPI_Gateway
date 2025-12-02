package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * OOAPI Offering Response DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIOfferingResponse {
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
    private List<OOAPIOffering> items;
    
    @JsonProperty("ext")
    private Map<String, Object> ext;
}
