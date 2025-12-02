package vn.edu.ctu.unified_ooapi_gateway.dto.offering.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayComponentOffering {
    private Long id;
    private String externalReferenceCode;
    private Integer resultWeigtht;
    
    @JsonProperty("r_componentOfferings_c_courseOfferingId")
    private Long courseOfferingId;
    
    @JsonProperty("r_componentOfferings_c_courseOfferingERC")
    private String courseOfferingERC; // CourseOffering ERC
    
    @JsonProperty("r_offerings_c_componentId")
    private Long componentId;
    
    @JsonProperty("r_offerings_c_componentERC")
    private String componentERC; // Component ERC thá»±c sá»±
    
    @JsonProperty("componentOfferingsERC")
    private String componentOfferingsERC;
    
    @JsonProperty("offeringsERC")
    private String offeringsERC;
}
