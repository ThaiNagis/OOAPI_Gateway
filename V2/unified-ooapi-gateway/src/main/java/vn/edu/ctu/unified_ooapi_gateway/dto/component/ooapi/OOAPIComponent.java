package vn.edu.ctu.unified_ooapi_gateway.dto.component.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL) // KhÃ´ng hiá»ƒn thá»‹ cÃ¡c trÆ°á»ng null trong JSON
public class OOAPIComponent {
    private String componentId;
    private PrimaryCode primaryCode;
    private String componentType;
    private List<LocalizedString> name;
    private String abbreviation;
    private List<String> modeOfDelivery;
    private String duration;
    private List<LocalizedString> description;
    private String teachingLanguage;
    private List<List<LocalizedString>> learningOutcomes;
    private List<LocalizedString> enrollment;
    private List<String> resources;
    private List<LocalizedString> assessment;
    private List<OOAPIAddress> addresses; // Gá»™p tá»« API con
    private List<Code> otherCodes;
    private String course; // ERC cá»§a Course
    private String organization; // ERC cá»§a Organization
    private List<Consumer> consumers;
    private Map<String, Object> ext;
}