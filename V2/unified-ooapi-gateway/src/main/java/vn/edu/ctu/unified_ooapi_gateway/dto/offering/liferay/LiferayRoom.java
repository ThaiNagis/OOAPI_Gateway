package vn.edu.ctu.unified_ooapi_gateway.dto.offering.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayRoom {
    private Long id;
    private String externalReferenceCode;
    private String roomID;
    private String primaryCode;
    private String abbreviation;
    private String name;
    private String description;
    private Integer totalSeats;
    private Integer availableSeats;
    private String floor;
    private String wing;
    private String otherCodes;
    
    @JsonProperty("roomType")
    private Map<String, String> roomType;
    
    @JsonProperty("r_geolocationRoom_c_geoLocationId")
    private Long geoLocationId;
    
    @JsonProperty("r_geolocationRoom_c_geoLocationERC")
    private String geoLocationERC;
    
    @JsonProperty("r_rooms_c_buildingId")
    private Long buildingId;
    
    @JsonProperty("r_rooms_c_buildingERC")
    private String buildingERC;
    
    @JsonProperty("roomsERC")
    private String roomsERC;
    
    @JsonProperty("geolocationRoomERC")
    private String geolocationRoomERC;
}
