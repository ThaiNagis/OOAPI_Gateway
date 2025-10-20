package vn.edu.ctu.education_specification_gateway.dto.ooapi;

import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class OOAPIEducationSpecification {
    private String educationSpecificationId;
    private PrimaryCode primaryCode;
    private List<Code> otherCodes;
    private String educationSpecificationType;
    private List<LocalizedString> name;
    private String abbreviation;
    private List<LocalizedString> description;
    private String formalDocument;
    private String levelOfQualification;
    private String sector;
    private OOAPIStudyLoad studyLoad;
    private String organization; // ERC of the organization
    private List<Consumer> consumers;
    private Map<String, Object> ext;
}