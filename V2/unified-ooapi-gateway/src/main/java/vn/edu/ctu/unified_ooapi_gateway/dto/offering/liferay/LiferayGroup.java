package vn.edu.ctu.unified_ooapi_gateway.dto.offering.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayGroup {
    private Long id;
    private String externalReferenceCode;
    private String groupsID;
    private String primaryCode;
    private String otherCodes;
    private String name;
    private String description;
    private String startDate;
    private String endDate;
    private Integer personCount;
    
    // Picklist
    private Map<String, String> groupType;
    
    // Relationships
    @JsonProperty("r_organizationHasGroup_c_organizationId")
    private Long organizationId;
    
    @JsonProperty("r_organizationHasGroup_c_organizationERC")
    private String organizationERC;
}
