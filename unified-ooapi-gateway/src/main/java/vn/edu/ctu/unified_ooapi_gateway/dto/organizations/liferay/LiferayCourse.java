package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * DTO Ä‘áº¡i diá»‡n cho Course tá»« Liferay Headless API
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayCourse {
    private Long id;
    private String externalReferenceCode;
    private String courseID;
    private String name;
    private String abbreviation;
    private String description;
    private Map<String, String> primaryCode;
    private Map<String, String> studyLoad;
    private List<Map<String, String>> modesOfDelivery;
    private String duration;
    private String firstStartDate;
    private String validFrom;
    private String validTo;
    private String teachingLanguage;
    private String fieldsOfStudy;
    private String learningOutcomes;
    private String admissionRequiments;  // Typo in Liferay API
    private String qualificationRequirements;
    private Map<String, String> level;
    private String enrollment;
    private String resources;
    private String assessment;
    private String link;
    private String otherCodes;
    private String consumers;
    private Long r_courses_c_organizationId;
    private String r_courses_c_organizationERC;
    private String coursesERC;
    private Long r_course_c_educationSpecificationId;
    private String r_course_c_educationSpecificationERC;
    private String e9b44345_28f0_b921_2996_4a1a4d367f05ERC;
}
