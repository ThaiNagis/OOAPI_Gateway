package vn.edu.ctu.organizations_gateway.dto.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayComponentResponse {
    @JsonProperty("items")
    private List<LiferayComponent> items;
    
    @JsonProperty("page")
    private Integer page;
    
    @JsonProperty("pageSize")
    private Integer pageSize;
    
    @JsonProperty("lastPage")
    private Integer lastPage;
    
    @JsonProperty("totalCount")
    private Integer totalCount;
}
