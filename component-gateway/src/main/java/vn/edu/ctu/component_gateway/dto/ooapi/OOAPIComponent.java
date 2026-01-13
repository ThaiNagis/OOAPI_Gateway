package vn.edu.ctu.component_gateway.dto.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL) // Không hiển thị các trường null trong JSON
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
    private List<OOAPIAddress> addresses; // Gộp từ API con
    private List<Code> otherCodes;
    private String course; // ERC của Course
    private String organization; // ERC của Organization
    private List<Consumer> consumers;
    private Map<String, Object> ext;
}