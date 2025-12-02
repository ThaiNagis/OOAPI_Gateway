package vn.edu.ctu.unified_ooapi_gateway.dto.association.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;

/**
 * DTO for Liferay Course Result API response
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayCourseResultDTO {
    private Long id;
    private String externalReferenceCode;
    
    @JsonProperty("resultID")
    private String resultID;
    
    private String score;
    private Map<String, String> pass;
    private String resultDate;
    private String comment;
    private Map<String, String> state;
    private Map<String, String> studyLoad;
    
    @JsonProperty("r_courseResult_c_associationERC")
    private String associationERC;
    
    @JsonProperty("r_courseResult_c_associationId")
    private Long associationId;
}
