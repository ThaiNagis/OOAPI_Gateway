package vn.edu.ctu.organizations_gateway.dto.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayOrganization {
    private Long id;
    private String externalReferenceCode;
    private String name;
    private String shortName;
    private String description;
    private String organizationID;
    private String primaryCode;
    private String otherCodes;
    private Map<String, String> organizationType; // Picklist
    
    // Đây là ID của *tổ chức cha*
    @JsonProperty("r_organizationChildren_c_organizationId")
    private Long parentOrganizationId; 
    
    // Đây là ERC của *tổ chức cha*
    @JsonProperty("r_organizationChildren_c_organizationERC")
    private String parentOrganizationERC;
}