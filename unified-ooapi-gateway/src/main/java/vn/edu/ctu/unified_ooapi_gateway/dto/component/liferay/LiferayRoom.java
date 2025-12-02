package vn.edu.ctu.unified_ooapi_gateway.dto.component.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayRoom {
    private Long id;
    private String externalReferenceCode;
    private String name;
    private String abbreviation;
    private String description;
    private String otherCodes;
    private String primaryCode;
    private Integer availableSeats;
    private Integer totalSeats;
    private String floor;
    private String wing;
    
    @JsonProperty("roomID")
    private String roomID;
    
    private Map<String, String> roomType;
    
    @JsonProperty("r_rooms_c_buildingId")
    private Long buildingId;
    
    @JsonProperty("r_rooms_c_buildingERC")
    private String buildingERC;
    
    @JsonProperty("r_geolocationRoom_c_geoLocationId")
    private Long geolocationId;
    
    @JsonProperty("r_geolocationRoom_c_geoLocationERC")
    private String geolocationERC;
}
