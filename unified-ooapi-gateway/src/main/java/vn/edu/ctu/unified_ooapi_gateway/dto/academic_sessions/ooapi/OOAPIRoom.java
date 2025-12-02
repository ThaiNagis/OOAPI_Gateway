package vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.ooapi;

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
public class OOAPIRoom {
    private String roomId;
    private OOAPICode primaryCode;
    private String abbreviation;
    private List<LocalizedString> name;
    private List<LocalizedString> description;
    private String roomType;
    private Integer totalSeats;
    private Integer availableSeats;
    private String floor;
    private String wing;
    private OOAPIGeoLocation geolocation;
    private List<OOAPICode> otherCodes;
    private String building;
    private List<Consumer> consumers;
    private Map<String, Object> ext;
}
