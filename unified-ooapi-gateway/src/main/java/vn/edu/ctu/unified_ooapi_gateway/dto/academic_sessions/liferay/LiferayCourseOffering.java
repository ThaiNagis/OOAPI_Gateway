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
public class LiferayCourseOffering {
    @JsonProperty("id")
    private Long id;

    @JsonProperty("externalReferenceCode")
    private String externalReferenceCode;

    // Course relationship
    @JsonProperty("r_courseOfferings_c_courseId")
    private Long courseId;
    
    @JsonProperty("r_courseOfferings_c_courseERC")
    private String courseERC;
    
    @JsonProperty("courseOfferingsERC")
    private String courseOfferingsERC;
    
    // ProgramOffering relationship
    @JsonProperty("r_programOfferings_c_programOfferingId")
    private Long programOfferingId;
    
    @JsonProperty("r_programOfferings_c_programOfferingERC")
    private String programOfferingERC;
    
    @JsonProperty("programOfferingsERC")
    private String programOfferingsERC;
    
    // Course offering name
    @JsonProperty("courseOffering")
    private String courseOffering;
}
