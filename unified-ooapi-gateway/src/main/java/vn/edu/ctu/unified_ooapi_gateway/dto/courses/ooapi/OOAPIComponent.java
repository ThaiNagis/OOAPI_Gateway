package vn.edu.ctu.unified_ooapi_gateway.dto.courses.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIComponent {
    private String componentId;
    private PrimaryCode primaryCode;
    private List<Code> otherCodes;
    private String componentType;
    private LocalizedString name;
    private String abbreviation;
    private List<String> modeOfDelivery;
    private String duration;
    private LocalizedString description;
    private String teachingLanguage;
    private List<LocalizedString> learningOutcomes;
    private LocalizedString enrollment;
    private List<String> resources;
    private LocalizedString assessment;
    private List<OOAPIAddress> addresses;
    private String course;
    private String organization;
    private List<Consumer> consumers;
    private String validFrom;
    private String validTo;
    private Map<String, Object> ext;
}
