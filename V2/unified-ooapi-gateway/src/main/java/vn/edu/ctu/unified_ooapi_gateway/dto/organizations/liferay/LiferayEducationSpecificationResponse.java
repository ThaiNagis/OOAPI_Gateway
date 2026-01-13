package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayEducationSpecificationResponse {
    @JsonProperty("items")
    private List<LiferayEducationSpecification> items;
    
    @JsonProperty("page")
    private Integer page;
    
    @JsonProperty("pageSize")
    private Integer pageSize;
    
    @JsonProperty("lastPage")
    private Integer lastPage;
    
    @JsonProperty("totalCount")
    private Integer totalCount;
}
