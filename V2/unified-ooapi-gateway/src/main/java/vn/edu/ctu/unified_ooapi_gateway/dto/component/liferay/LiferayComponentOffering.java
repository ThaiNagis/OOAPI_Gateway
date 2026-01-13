package vn.edu.ctu.unified_ooapi_gateway.dto.component.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayComponentOffering {
    private Long id;
    private String externalReferenceCode;
    
    @JsonProperty("r_componentOfferings_c_courseOfferingERC")
    private String courseOfferingERC;
    
    @JsonProperty("r_offerings_c_componentERC")
    private String componentERC;
    
    @JsonProperty("resultWeigtht")
    private Integer resultWeight;
    
    @JsonProperty("r_componentOfferings_c_courseOfferingId")
    private Long courseOfferingId;
    
    @JsonProperty("r_offerings_c_componentId")
    private Long componentId;
}
