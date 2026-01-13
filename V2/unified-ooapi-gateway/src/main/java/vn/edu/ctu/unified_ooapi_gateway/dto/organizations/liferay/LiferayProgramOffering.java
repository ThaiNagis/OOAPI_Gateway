package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayProgramOffering {
    private Long id;
    
    @JsonProperty("externalReferenceCode")
    private String externalReferenceCode;
    
    @JsonProperty("programOffering")
    private String programOffering;
    
    @JsonProperty("r_offerings_c_programId")
    private Long r_offerings_c_programId;
    
    @JsonProperty("r_offerings_c_programERC")
    private String r_offerings_c_programERC;
    
    @JsonProperty("offeringsERC")
    private String offeringsERC;
}
