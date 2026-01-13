package vn.edu.ctu.unified_ooapi_gateway.dto.buildings.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayRoom {
    private Long id;
    private String name;
    private String abbreviation;
    private String externalReferenceCode;
    
    @JsonProperty("roomID")
    private String roomID;
    
    @JsonProperty("r_rooms_c_buildingId")
    private Long buildingId;
    
    @JsonProperty("r_rooms_c_buildingERC")
    private String buildingERC;
    
    private String description;
    private Integer totalSeats;
    private Integer availableSeats;
    private String floor;
    private String wing;
    private Map<String, String> roomType;
    
    @JsonProperty("r_rooms_c_geolocationId")
    private Long geolocationId;
    
    @JsonProperty("r_rooms_c_geolocationERC")
    private String geolocationERC;
    
    private String dateCreated;
    private String dateModified;
    private Map<String, Object> status;
    private Map<String, Object> creator;
}
