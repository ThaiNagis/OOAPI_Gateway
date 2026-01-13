package vn.edu.ctu.unified_ooapi_gateway.dto.courses.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayCourse {
    private Long id;
    private String externalReferenceCode;
    
    // Basic info
    private String name;
    private String abbreviation;
    private String description;
    private String link;
    
    // Codes
    private String courseID;
    @JsonProperty("educationCoursesERC")
    private String educationCoursesERC;
    private String coursesERC; // Field má»›i tá»« server má»›i
    
    // Study details
    private Map<String, String> studyLoad;
    private List<Map<String, String>> modesOfDelivery;
    private String duration;
    private String firstStartDate;
    private String validFrom;
    private String validTo;
    
    // Content
    private String learningOutcomes;
    private String admissionRequiments; // typo in Liferay
    private String qualificationRequirements;
    private String teachingLanguage;
    private String fieldsOfStudy;
    private String enrollment;
    private String resources;
    private String assessment; // Fixed field name to match Liferay API
    
    // Level
    private Map<String, String> level;
    
    // Relationships
    @JsonProperty("r_courses_c_organizationId")
    private Long organizationId;
    @JsonProperty("r_courses_c_organizationERC")
    private String organizationERC;
    
    @JsonProperty("r_educationCourses_c_educationSpecificationId")
    private Long educationSpecificationId;
    @JsonProperty("r_educationCourses_c_educationSpecificationERC")
    private String educationSpecificationERC;
}
