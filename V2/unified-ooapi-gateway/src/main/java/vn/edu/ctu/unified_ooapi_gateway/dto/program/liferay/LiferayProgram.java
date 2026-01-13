package vn.edu.ctu.unified_ooapi_gateway.dto.program.liferay;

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

    @JsonProperty("frisrtStartDate") // Sá»­a lá»—i chÃ­nh táº£ náº¿u Liferay thá»±c sá»± lÃ  'frisrt'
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

    // --- LiÃªn káº¿t ---
    @JsonProperty("r_programs_c_educationSpecificationERC")
    private String educationSpecificationERC; // LiÃªn káº¿t Ä‘áº¿n EducationSpecification
    
    @JsonProperty("r_organizationHasProgram_c_organizationId")
    private Long organizationId; // ID (sá»‘) cá»§a Organization
    
    @JsonProperty("r_organizationHasProgram_c_organizationERC")
    private String organizationERC; // ERC cá»§a Organization

    @JsonProperty("programChildrenERC")
    private String programChildrenERC; // CÃ³ thá»ƒ lÃ  list cÃ¡c ERC con, dáº¡ng String
}