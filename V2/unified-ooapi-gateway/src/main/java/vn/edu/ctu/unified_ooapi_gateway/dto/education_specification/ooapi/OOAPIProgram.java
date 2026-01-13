package vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIProgram {
    private String programId;
    private PrimaryCode primaryCode;
    private String programType;
    private List<LocalizedString> name;
    private String abbreviation;
    private List<LocalizedString> description;
    private String teachingLanguage;
    private OOAPIStudyLoad studyLoad;
    private String qualificationAwarded;
    private String modeOfStudy;
    private List<String> modeOfDelivery;
    private String duration;
    private String firstStartDate;
    private String levelOfQualification;
    private String level;
    private String sector;
    private String fieldsOfStudy;
    private List<LocalizedString> enrollment;
    private List<String> resources;
    private List<List<LocalizedString>> learningOutcomes;
    private List<LocalizedString> assessment;
    private List<LocalizedString> admissionRequirements;
    private List<LocalizedString> qualificationRequirements;
    private String link;
    private String educationSpecification;
    private List<Code> otherCodes;
    private List<OOAPIAddress> addresses;
    private String parent;
    private List<String> children;
    private List<String> coordinators;
    private String organization;
    private List<Consumer> consumers;
    private String validFrom;
    private String validTo;
}
