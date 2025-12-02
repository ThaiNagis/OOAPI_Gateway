package vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayComponentOffering {
    @JsonProperty("id")
    private Long id;

    @JsonProperty("externalReferenceCode")
    private String externalReferenceCode;

    // Component relationship
    @JsonProperty("r_offerings_c_componentId")
    private Long componentId;
    
    @JsonProperty("r_offerings_c_componentERC")
    private String componentERC;
    
    @JsonProperty("offeringsERC")
    private String offeringsERC;

    // CourseOffering relationship
    @JsonProperty("r_componentOfferings_c_courseOfferingId")
    private Long courseOfferingId;
    
    @JsonProperty("r_componentOfferings_c_courseOfferingERC")
    private String courseOfferingERC;
    
    @JsonProperty("componentOfferingsERC")
    private String componentOfferingsERC;
    
    // Result weight
    @JsonProperty("resultWeigtht")
    private Integer resultWeight;
}
