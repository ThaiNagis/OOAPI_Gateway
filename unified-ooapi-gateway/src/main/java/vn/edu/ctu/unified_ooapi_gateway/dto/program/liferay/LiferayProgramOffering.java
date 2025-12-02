package vn.edu.ctu.unified_ooapi_gateway.dto.program.liferay;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * DTO cho ProgramOffering tá»« Liferay
 * Response tá»«: /o/c/programs/{programId}/offerings
 */
@Data
public class LiferayProgramOffering {
    private Long id;
    
    @JsonProperty("externalReferenceCode")
    private String externalReferenceCode;
    
    @JsonProperty("programOffering")
    private String programOffering;
    
    @JsonProperty("r_offerings_c_programId")
    private Long rOfferingsCProgramId;
    
    @JsonProperty("r_offerings_c_programERC")
    private String rOfferingsCProgramERC;
    
    @JsonProperty("offeringsERC")
    private String offeringsERC;
    
    @JsonProperty("dateCreated")
    private String dateCreated;
    
    @JsonProperty("dateModified")
    private String dateModified;
    
    @JsonProperty("status")
    private Map<String, Object> status;
    
    @JsonProperty("creator")
    private Map<String, Object> creator;
    
    private List<Object> keywords;
    
    @JsonProperty("taxonomyCategoryBriefs")
    private List<Object> taxonomyCategoryBriefs;
    
    @JsonProperty("actions")
    private Map<String, Object> actions;
}
