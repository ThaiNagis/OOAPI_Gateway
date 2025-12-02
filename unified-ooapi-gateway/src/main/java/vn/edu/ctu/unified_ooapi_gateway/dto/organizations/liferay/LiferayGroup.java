package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayGroup {
    private Long id;
    
    @JsonProperty("externalReferenceCode")
    private String externalReferenceCode;
    
    @JsonProperty("groupsID")
    private String groupsID;
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("description")
    private String description;
    
    @JsonProperty("primaryCode")
    private String primaryCode;
    
    @JsonProperty("otherCodes")
    private String otherCodes;
    
    @JsonProperty("groupType")
    private Map<String, String> groupType;
    
    @JsonProperty("startDate")
    private String startDate;
    
    @JsonProperty("endDate")
    private String endDate;
    
    @JsonProperty("personCount")
    private Integer personCount;
    
    @JsonProperty("r_organizationHasGroup_c_organizationId")
    private Long r_organizationHasGroup_c_organizationId;
    
    @JsonProperty("r_organizationHasGroup_c_organizationERC")
    private String r_organizationHasGroup_c_organizationERC;
    
    @JsonProperty("dateCreated")
    private String dateCreated;
    
    @JsonProperty("dateModified")
    private String dateModified;
}
