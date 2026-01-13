package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayProgram {
    private Long id;
    private String externalReferenceCode;
    private String description;
    private String programID;
    private String validFrom;
    private String validTo;
    private String khoaDaoTao;
    private String duration;
    private String teachingLanguage;
    private Map<String, String> programType; // {"key": "program", "name": "Toàn khoá"}
    private Map<String, String> qualificationAwarded; // {"key": "BEng", "name": "Kỹ sư"}
    private Map<String, String> studyLoad; // {"key": "156", "name": "156"}
    
    // Additional fields from Liferay if available
    private String frisrtStartDate; // Typo in Liferay API  
    private java.util.List<Map<String, String>> modeOfStudyType; // [{"key": "fulltime", "name": "Toàn thời gian"}]
    private java.util.List<Map<String, String>> modeOfDelivery; // [{"key": "situated", "name": "Địa điểm cụ thể"}]
    private Map<String, String> levelOfQualification; // {"key": "6", "name": "Bachelor"}
    private Map<String, String> level; // {"key": "bachelor", "name": "Bachelor"}
    private Map<String, String> sector; // {"key": "university education", "name": "University"}
    private String fieldsOfStudy; // ISCED code
    private String enrollment;
    private String resources;
    private String learningOutcomes;
    private String assessment;
    private String admissionRequirements;
    private String qualificationRequirements;
    private String link;
    private String parentProgramERC;
    private String childrenProgramERC;
    
    private String organizationHasProgramERC;
    private Long r_organizationHasProgram_c_organizationId;
    private String r_organizationHasProgram_c_organizationERC;
    private String r_programs_c_educationSpecificationERC;
    private Long r_programs_c_educationSpecificationId;
}
