package vn.edu.ctu.unified_ooapi_gateway.dto.courses.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayProgram {
    private Long id;
    private String externalReferenceCode;
    private String name;
    private String abbreviation;
    private String programID;
    
    private Map<String, String> level;
    private String link;
    private String validFrom;
    private String validTo;
    
    @JsonProperty("r_educationProgram_c_educationSpecificationId")
    private Long educationSpecificationId;
    @JsonProperty("r_educationProgram_c_educationSpecificationERC")
    private String educationSpecificationERC;
}
