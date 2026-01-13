package vn.edu.ctu.unified_ooapi_gateway.dto.person.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayGroupResponse {
    
    @JsonProperty("items")
    private List<LiferayGroup> items;
    
    @JsonProperty("page")
    private Integer page;
    
    @JsonProperty("pageSize")
    private Integer pageSize;
    
    @JsonProperty("totalCount")
    private Integer totalCount;
    
    @JsonProperty("lastPage")
    private Integer lastPage;
}
