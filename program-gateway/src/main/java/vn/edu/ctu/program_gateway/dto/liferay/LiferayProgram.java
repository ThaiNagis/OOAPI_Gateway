package vn.edu.ctu.program_gateway.dto.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayProgram {
    private Long id;
    private String externalReferenceCode;
    private String name;
    private String description;
    private String abbreviation;
    private String link;
    private String validFrom;
    private String validTo;
    private String programID;
    private String primaryCode;
    private String otherCodes;
    private String teachingLanguage;
    private String duration;
    private String fieldsOfStudy;
    private String learningOutcomes;
    private String assessment;
    private String admissionRequirements;
    private String qualificationRequirements;
    private String resources;
    private String enrollment;

    @JsonProperty("frisrtStartDate") // Sửa lỗi chính tả nếu Liferay thực sự là 'frisrt'
    private String firstStartDate; 

    private Map<String, String> programType;
    private Map<String, String> studyLoad;
    private Map<String, String> qualificationAwarded;
    private List<Map<String, String>> modeOfStudyType;
    private List<Map<String, String>> modeOfDelivery;
    private Map<String, String> levelOfQualification;
    private Map<String, String> level;
    private Map<String, String> sector;
    
    // Consumer field (string trong Liferay)
    private String consumers;

    // --- Liên kết ---
    @JsonProperty("r_programs_c_educationSpecificationERC")
    private String educationSpecificationERC; // Liên kết đến EducationSpecification
    
    @JsonProperty("r_organizationHasProgram_c_organizationId")
    private Long organizationId; // ID (số) của Organization
    
    @JsonProperty("r_organizationHasProgram_c_organizationERC")
    private String organizationERC; // ERC của Organization

    @JsonProperty("programChildrenERC")
    private String programChildrenERC; // Có thể là list các ERC con, dạng String
}