package vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayOffering {
    private Long id;
    private String externalReferenceCode;
    private String offeringID;
    private String primaryCode;
    private String name;
    private String abbreviation;
    private String description;
    private String teachingLanguage;
    private String startDate;
    private String endDate;
    private String enrollStartDate;
    private String enrollEndDate;
    private String flexibleEntryPeriodStart;
    private String flexibleEntryPeriodEnd;
    private Integer maxNumberStudents;
    private Integer minNumberStudents;
    private Integer enrolledNumberStudents;
    private Integer pendingNumberStudents;
    private Boolean resultExpected;
    private String link;
    private String otherCodes;
    private String consumers;
    private String ext;
    
    private OfferingType offeringType;
    private ModeOfDelivery modeOfDelivery;
    private ResultValueType[] resultValueType;
    
    @JsonProperty("r_academicSessionOffering_c_academicSessionId")
    private Long rAcademicSessionOfferingCAcademicSessionId;
    
    @JsonProperty("r_academicSessionOffering_c_academicSessionERC")
    private String rAcademicSessionOfferingCAcademicSessionERC;
    
    @JsonProperty("r_offerings_c_organizationId")
    private Long rOfferingsCOrganizationId;
    
    @JsonProperty("r_offerings_c_organizationERC")
    private String rOfferingsCOrganizationERC;
    
    @JsonProperty("r_programOff_c_programOfferingId")
    private Long rProgramOffCProgramOfferingId;
    
    @JsonProperty("r_programOff_c_programOfferingERC")
    private String rProgramOffCProgramOfferingERC;
    
    // For component offerings
    @JsonProperty("r_componentOffering_c_componentOfferingId")
    private Long rComponentOfferingCComponentOfferingId;
    
    @JsonProperty("r_componentOffering_c_componentOfferingERC")
    private String rComponentOfferingCComponentOfferingERC;
    
    // For course offerings
    @JsonProperty("r_offering_c_courseOfferingId")
    private Long rOfferingCCourseOfferingId;
    
    @JsonProperty("r_offering_c_courseOfferingERC")
    private String rOfferingCCourseOfferingERC;
    
    // CourseOffering ERC (relationship field - for component/course offerings)
    @JsonProperty("96e1382c-6ff1-923e-fb42-977ae74322b2ERC")
    private String courseOfferingERC;
    
    // Component ERC (relationship field)
    @JsonProperty("0bd4eaed-0f1a-8fcc-c1ae-2544f818416cERC")
    private String componentERC;
    
    // Course ERC (relationship field - for course offerings)
    @JsonProperty("91c3e447-33d1-3012-67ef-9212e2923ae0ERC")
    private String courseERC;
    
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class OfferingType {
        private String key;
        private String name;
    }
    
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ModeOfDelivery {
        private String key;
        private String name;
    }
    
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ResultValueType {
        private String key;
        private String name;
    }
}
