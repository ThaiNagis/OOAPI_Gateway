package vn.edu.ctu.unified_ooapi_gateway.dto.rooms.ooapi;

import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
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
    private Geolocation geolocation;
    private List<Code> otherCodes;
    private String building; // Chá»‰ cáº§n External Reference Code cá»§a Building
    private List<Consumer> consumers;
    private Map<String, Object> ext;
}
