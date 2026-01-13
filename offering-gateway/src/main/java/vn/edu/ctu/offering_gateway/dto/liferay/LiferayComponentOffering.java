package vn.edu.ctu.offering_gateway.dto.liferay;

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
    private String componentERC; // Component ERC thực sự
    
    @JsonProperty("componentOfferingsERC")
    private String componentOfferingsERC;
    
    @JsonProperty("offeringsERC")
    private String offeringsERC;
}
