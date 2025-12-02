package vn.edu.ctu.unified_ooapi_gateway.dto.program.liferay;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.Map;

/**
 * DTO cho Timeline Override tá»« Liferay
 * Response tá»«: /o/c/programs/{programId}/timelineOverride
 */
@Data
public class LiferayTimelineOverride {
    private Long id;
    
    @JsonProperty("externalReferenceCode")
    private String externalReferenceCode;
    
    @JsonProperty("r_timelineOverride_c_programId")
    private Long rTimelineOverrideCProgramId;
    
    @JsonProperty("r_timelineOverride_c_programERC")
    private String rTimelineOverrideCProgramERC;
    
    @JsonProperty("timelineOverrideERC")
    private String timelineOverrideERC;
    
    @JsonProperty("validFrom")
    private String validFrom;
    
    @JsonProperty("validTo")
    private String validTo;
    
    @JsonProperty("dateCreated")
    private String dateCreated;
    
    @JsonProperty("dateModified")
    private String dateModified;
    
    @JsonProperty("status")
    private Map<String, Object> status;
    
    @JsonProperty("creator")
    private Map<String, Object> creator;
    
    @JsonProperty("keywords")
    private Object keywords;
    
    @JsonProperty("taxonomyCategoryBriefs")
    private Object taxonomyCategoryBriefs;
    
    @JsonProperty("actions")
    private Map<String, Object> actions;
}
