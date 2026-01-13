package vn.edu.ctu.unified_ooapi_gateway.dto.courses.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayCourseOffering {
    private Long id;
    private String externalReferenceCode;
    
    // Basic info
    private String courseOffering;
    private String courseOfferingsERC;
    
    // Relationships
    @JsonProperty("r_courseOfferings_c_courseId")
    private Long courseId;
    
    @JsonProperty("r_courseOfferings_c_courseERC")
    private String courseERC;
    
    @JsonProperty("r_programOfferings_c_programOfferingId")
    private Long programOfferingId;
    
    @JsonProperty("r_programOfferings_c_programOfferingERC")
    private String programOfferingERC;
    
    private String programOfferingsERC;
}
