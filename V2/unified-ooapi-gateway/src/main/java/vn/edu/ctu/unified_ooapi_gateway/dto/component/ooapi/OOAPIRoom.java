package vn.edu.ctu.unified_ooapi_gateway.dto.component.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIRoom {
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
