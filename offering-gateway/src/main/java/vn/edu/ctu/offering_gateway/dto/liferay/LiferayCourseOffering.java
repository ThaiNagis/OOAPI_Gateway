package vn.edu.ctu.offering_gateway.dto.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayCourseOffering {
    private Long id;
    private String externalReferenceCode;
    private String courseOffering;
    
    @JsonProperty("r_courseOfferings_c_courseId")
    private Long courseId;
    
    @JsonProperty("r_courseOfferings_c_courseERC")
    private String courseERC; // Course ERC thực sự
    
    @JsonProperty("r_programOfferings_c_programOfferingId")
    private Long programOfferingId;
    
    @JsonProperty("r_programOfferings_c_programOfferingERC")
    private String programOfferingERC; // Program Offering ERC
    
    @JsonProperty("courseOfferingsERC")
    private String courseOfferingsERC;
    
    @JsonProperty("programOfferingsERC")
    private String programOfferingsERC;
}
