package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Liferay ComponentOffering DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayComponentOffering {
    private Long id;
    
    @JsonProperty("externalReferenceCode")
    private String externalReferenceCode;
    
    @JsonProperty("resultWeigtht")
    private Integer resultWeight;
    
    @JsonProperty("r_componentOfferings_c_courseOfferingId")
    private Long courseOfferingId;
    
    @JsonProperty("r_componentOfferings_c_courseOfferingERC")
    private String courseOfferingERC;
    
    @JsonProperty("r_offerings_c_componentId")
    private Long componentId;
    
    @JsonProperty("r_offerings_c_componentERC")
    private String componentERC;
}
