package vn.edu.ctu.unified_ooapi_gateway.dto.rooms.liferay;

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

    @JsonProperty("roomID")
    private String roomID;

    private Integer totalSeats;
    private Integer availableSeats;
    private String floor;
    private String wing;

    // Sá»­ dá»¥ng Map Ä‘á»ƒ láº¥y dá»¯ liá»‡u tá»« Ä‘á»‘i tÆ°á»£ng Picklist 'roomType'
    private Map<String, String> roomType;

    @JsonProperty("r_rooms_c_buildingId")
    private Long buildingId;

    @JsonProperty("r_rooms_c_buildingERC")
    private String buildingERC;

    // Geolocation relationship
    @JsonProperty("r_room_c_geoLocationId")
    private Long geolocationId;

    @JsonProperty("r_room_c_geoLocationERC")
    private String geolocationERC;
}