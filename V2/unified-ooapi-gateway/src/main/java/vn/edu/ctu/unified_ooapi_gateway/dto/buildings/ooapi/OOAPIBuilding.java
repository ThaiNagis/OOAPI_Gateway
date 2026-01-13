package vn.edu.ctu.unified_ooapi_gateway.dto.buildings.ooapi;


import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class OOAPIBuilding {
    private String buildingId;
    private PrimaryCode primaryCode;
    private String abbreviation;
    private List<LocalizedString> name;
    private List<LocalizedString> description;
    private OOAPIAddress address;
    private List<Code> otherCodes;
    private List<Consumer> consumers;
    private Map<String, Object> ext;
}