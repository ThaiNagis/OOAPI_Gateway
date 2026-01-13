package vn.edu.ctu.unified_ooapi_gateway.dto.program.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * DTO cho Course theo chuẩn OOAPI
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPICourse {
    private String courseId;
    private PrimaryCode primaryCode;
    private List<LocalizedString> name;
    private String abbreviation;
    private OOAPIStudyLoad studyLoad;
    private List<String> modeOfDelivery;
    private String duration;
    private String firstStartDate;
    private List<LocalizedString> description;
    private String teachingLanguage;
    private String fieldsOfStudy;
    private List<List<LocalizedString>> learningOutcomes;
    private List<LocalizedString> admissionRequirements;
    private List<LocalizedString> qualificationRequirements;
    private String level;
    private List<LocalizedString> enrollment;
    private List<String> resources;
    private List<LocalizedString> assessment;
    private String link;
    private String educationSpecification;
    private List<OOAPIAddress> addresses;
    private List<Code> otherCodes;
    private List<Consumer> consumers;
    private Map<String, Object> ext;
    private List<String> programs; // List of program IDs
    private List<String> coordinators;
    private String organization;
    private String validFrom;
    private String validTo;
}
