package vn.edu.ctu.unified_ooapi_gateway.dto.person.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIGroupResponse {
    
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
    private List<OOAPIGroup> items;
    
    @JsonProperty("ext")
    private Object ext;
}
