package vn.edu.ctu.unified_ooapi_gateway.dto.program.liferay;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * DTO cho Course tá»« Liferay
 * Response tá»«: /o/c/programs/{programId}/program
 */
@Data
public class LiferayCourse {
    private Long id;
    
    @JsonProperty("externalReferenceCode")
    private String externalReferenceCode;
    
    @JsonProperty("courseID")
    private String courseID;
    
    private String name;
    private String abbreviation;
    private String description;
    
    @JsonProperty("primaryCode")
    private Map<String, String> primaryCode;
    
    @JsonProperty("studyLoad")
    private Map<String, String> studyLoad;
    
    @JsonProperty("modesOfDelivery")
    private List<Map<String, String>> modesOfDelivery;
    
    private String duration;
    
    @JsonProperty("firstStartDate")
    private String firstStartDate;
    
    @JsonProperty("teachingLanguage")
    private String teachingLanguage;
    
    @JsonProperty("fieldsOfStudy")
    private String fieldsOfStudy;
    
    @JsonProperty("learningOutcomes")
    private String learningOutcomes;
    
    @JsonProperty("admissionRequiments")
    private String admissionRequiments;
    
    @JsonProperty("qualificationRequirements")
    private String qualificationRequirements;
    
    @JsonProperty("level")
    private Map<String, String> level;
    
    @JsonProperty("enrollment")
    private String enrollment;
    
    private String resources;
    private String assessment;
    private String link;
    
    @JsonProperty("r_course_c_educationSpecificationERC")
    private String rCourseCEducationSpecificationERC;
    
    @JsonProperty("r_course_c_educationSpecificationId")
    private Long rCourseCEducationSpecificationId;
    
    @JsonProperty("r_courses_c_organizationId")
    private Long rCoursesCOrganizationId;
    
    @JsonProperty("r_courses_c_organizationERC")
    private String rCoursesCOrganizationERC;
    
    @JsonProperty("e9b44345-28f0-b921-2996-4a1a4d367f05ERC")
    private String educationSpecificationERC;
    
    @JsonProperty("coursesERC")
    private String coursesERC;
    
    @JsonProperty("otherCodes")
    private String otherCodes;
    
    private String consumers;
    
    @JsonProperty("validFrom")
    private String validFrom;
    
    @JsonProperty("validTo")
    private String validTo;
    
    @JsonProperty("dateCreated")
    private String dateCreated;
    
    @JsonProperty("dateModified")
    private String dateModified;
    
    @JsonProperty("status")
    private Map<String, Object> status;
    
    @JsonProperty("creator")
    private Map<String, Object> creator;
    
    private List<Object> keywords;
    
    @JsonProperty("taxonomyCategoryBriefs")
    private List<Object> taxonomyCategoryBriefs;
    
    @JsonProperty("actions")
    private Map<String, Object> actions;
}
