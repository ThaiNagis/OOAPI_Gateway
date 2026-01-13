package vn.edu.ctu.unified_ooapi_gateway.dto.group.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true) // Bá» qua cÃ¡c trÆ°á»ng khÃ´ng cáº§n thiáº¿t
public class LiferayGroup {
    private Long id;
    private String externalReferenceCode;
    private String name;
    private String description;
    private String groupsID;
    private String primaryCode;
    private String otherCodes;
    private Map<String, String> groupType; // Picklist
    private String startDate; // "2023-01-01T00:00:00.000Z"
    private String endDate;   // "2023-05-05T00:00:00.000Z"
    private Integer personCount;
    
    @JsonProperty("r_organizationHasGroup_c_organizationId")
    private Long organizationId;
    
    @JsonProperty("r_organizationHasGroup_c_organizationERC")
    private String organizationERC;
}