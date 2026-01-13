package vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIEducationSpecification {
    private String educationSpecificationId;
    private PrimaryCode primaryCode;
    private List<Code> otherCodes;
    private String educationSpecificationType;
    private List<LocalizedString> name;
    private String abbreviation;
    private List<LocalizedString> description;
    private String formalDocument;
    private String level;
    private String sector;
    private String levelOfQualification;
    private String fieldsOfStudy;
    private OOAPIStudyLoad studyLoad;
    private List<List<LocalizedString>> learningOutcomes;
    private String link;
    private String parent;
    private List<String> children;
    private String organization; // ERC of the organization
    private List<Consumer> consumers;
    @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.ALWAYS)
    private LocalDate validFrom;

    @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.ALWAYS)
    private LocalDate validTo;
    private List<TimelineOverride> timelineOverrides;
    private Map<String, Object> ext;
}