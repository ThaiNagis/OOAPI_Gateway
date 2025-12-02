package vn.edu.ctu.unified_ooapi_gateway.dto.offering.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Room {
    private String roomId;
    private PrimaryCode primaryCode;
    private String roomType;
    private String abbreviation;
    private List<LocalizedString> name;
    private List<LocalizedString> description;
    private Integer totalSeats;
    private Integer availableSeats;
    private String floor;
    private String wing;
    private GeoLocation geolocation;
    private List<Code> otherCodes;
    private String building;
    private List<Consumer> consumers;
    private Map<String, Object> ext;
}
