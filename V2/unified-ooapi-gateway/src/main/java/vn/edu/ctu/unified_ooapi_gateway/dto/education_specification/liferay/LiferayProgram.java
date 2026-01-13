package vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayProgram {
    private Long id;
    private String externalReferenceCode;
    private String abbreviation;
    private String name;
    private String tnChngTrnh; // Tên chương trình
    private String programID;
    private String link;
    private String fieldsOfStudy;
    private String consumers;
    private String firstStartDate;
    private String validFrom;
    private String validTo;
    private String duration;
    private String teachingLanguage;
    private String learningOutcomes;
    private String assessment;
    private String admissionRequirements;
    private String enrollment;
    private String qualificationRequirements;
    private String resources;
    private String khaoDaoTao;
    
    // Picklists
    private Map<String, String> level;
    private Map<String, String> levelOfQualification;
    private Map<String, String> levelOfQualificationType;
    private Map<String, String> qualifiactionAwarded;
    private Map<String, String> studyLoad;
    private Map<String, String> programType;
    private Map<String, String> sector;
    private List<Map<String, String>> modeOfDelivery;
    private List<Map<String, String>> modeOfStudy;
    private List<Map<String, String>> modeOfStudyType;
    
    // Relationships
    private Long r_organizationHasProgram_c_organizationId;
    private String r_organizationHasProgram_c_organizationERC;
    private String organizationHasProgramERC;
    
    private Long r_educationProgram_c_educationSpecificationId;
    private String r_educationProgram_c_educationSpecificationERC;
    private String educationProgramERC;
    
    private Long r_programParent_c_programId;
    private String r_programParent_c_programERC;
    private String programParentERC;
}
