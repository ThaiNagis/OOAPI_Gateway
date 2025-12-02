package vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayRoom {
    @JsonProperty("id")
    private Long id;

    @JsonProperty("externalReferenceCode")
    private String externalReferenceCode;

    @JsonProperty("roomID")
    private String roomID;

    @JsonProperty("primaryCode")
    private String primaryCode;

    @JsonProperty("name")
    private String name;

    @JsonProperty("abbreviation")
    private String abbreviation;

    @JsonProperty("description")
    private String description;

    @JsonProperty("roomType")
    private Map<String, String> roomType;

    @JsonProperty("totalSeats")
    private Integer totalSeats;

    @JsonProperty("availableSeats")
    private Integer availableSeats;

    @JsonProperty("floor")
    private String floor;

    @JsonProperty("wing")
    private String wing;

    @JsonProperty("otherCodes")
    private String otherCodes;

    @JsonProperty("r_geolocationRoom_c_geoLocationId")
    private Long geoLocationId;

    @JsonProperty("r_geolocationRoom_c_geoLocationERC")
    private String geoLocationERC;

    @JsonProperty("r_rooms_c_buildingId")
    private Long buildingId;

    @JsonProperty("r_rooms_c_buildingERC")
    private String buildingERC;
}
