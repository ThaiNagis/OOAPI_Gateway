package vn.edu.ctu.unified_ooapi_gateway.dto.buildings.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayBuilding {
    private Long id;
    private String name;
    private String abbreviation;
    private String externalReferenceCode;
    
    @JsonProperty("buildingID")
    private String buildingID;
    
    @JsonProperty("r_buildings_c_addressId")
    private Long addressId;
    
    @JsonProperty("r_buildings_c_addressERC")
    private String addressERC;
    
    @JsonProperty("r_buildings_c_codeId")
    private Long codeId;
    
    @JsonProperty("r_buildings_c_codeERC")
    private String codeERC;
    
    private String dateCreated;
    private String dateModified;
    private Map<String, Object> status;
    private Map<String, Object> creator;
}