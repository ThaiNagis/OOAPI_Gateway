package vn.edu.ctu.unified_ooapi_gateway.dto.program.liferay;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * DTO cho Offering tá»« Liferay
 * Response tá»«: /o/c/programofferings/{programOfferingId}/96e1382c-6ff1-923e-fb42-977ae74322b2
 */
@Data
public class LiferayOffering {
    private Long id;
    
    @JsonProperty("externalReferenceCode")
    private String externalReferenceCode;
    
    private String name;
    private String abbreviation;
    private String description;
    
    @JsonProperty("offeringID")
    private String offeringID;
    
    @JsonProperty("primaryCode")
    private String primaryCode;
    
    @JsonProperty("offeringType")
    private Map<String, String> offeringType;
    
    @JsonProperty("teachingLanguage")
    private String teachingLanguage;
    
    @JsonProperty("modeOfDelivery")
    private Map<String, String> modeOfDelivery;
    
    @JsonProperty("maxNumberStudents")
    private Integer maxNumberStudents;
    
    @JsonProperty("enrolledNumberStudents")
    private Integer enrolledNumberStudents;
    
    @JsonProperty("pendingNumberStudents")
    private Integer pendingNumberStudents;
    
    @JsonProperty("minNumberStudents")
    private Integer minNumberStudents;
    
    @JsonProperty("resultExpected")
    private Boolean resultExpected;
    
    @JsonProperty("resultValueType")
    private List<Map<String, String>> resultValueType;
    
    private String link;
    
    @JsonProperty("otherCodes")
    private String otherCodes;
    
    private String consumers;
    private String ext;
    
    @JsonProperty("startDate")
    private String startDate;
    
    @JsonProperty("endDate")
    private String endDate;
    
    @JsonProperty("enrollStartDate")
    private String enrollStartDate;
    
    @JsonProperty("enrollEndDate")
    private String enrollEndDate;
    
    @JsonProperty("flexibleEntryPeriodStart")
    private String flexibleEntryPeriodStart;
    
    @JsonProperty("flexibleEntryPeriodEnd")
    private String flexibleEntryPeriodEnd;
    
    @JsonProperty("r_programOff_c_programOfferingId")
    private Long rProgramOffCProgramOfferingId;
    
    @JsonProperty("r_programOff_c_programOfferingERC")
    private String rProgramOffCProgramOfferingERC;
    
    @JsonProperty("r_academicSessionOffering_c_academicSessionId")
    private Long rAcademicSessionOfferingCAcademicSessionId;
    
    @JsonProperty("r_academicSessionOffering_c_academicSessionERC")
    private String rAcademicSessionOfferingCAcademicSessionERC;
    
    @JsonProperty("r_offerings_c_organizationId")
    private Long rOfferingsCOrganizationId;
    
    @JsonProperty("r_offerings_c_organizationERC")
    private String rOfferingsCOrganizationERC;
    
    @JsonProperty("r_offering_c_courseOfferingId")
    private Long rOfferingCCourseOfferingId;
    
    @JsonProperty("r_offering_c_courseOfferingERC")
    private String rOfferingCCourseOfferingERC;
    
    @JsonProperty("r_componentOffering_c_componentOfferingId")
    private Long rComponentOfferingCComponentOfferingId;
    
    @JsonProperty("r_componentOffering_c_componentOfferingERC")
    private String rComponentOfferingCComponentOfferingERC;
    
    @JsonProperty("96e1382c-6ff1-923e-fb42-977ae74322b2ERC")
    private String programOfferingRelationERC;
    
    @JsonProperty("offeringsERC")
    private String offeringsERC;
    
    @JsonProperty("1b7f5b39-06e0-ec5b-0486-8148aac31c8aERC")
    private String academicSessionRelationERC;
    
    @JsonProperty("91c3e447-33d1-3012-67ef-9212e2923ae0ERC")
    private String courseOfferingRelationERC;
    
    @JsonProperty("0bd4eaed-0f1a-8fcc-c1ae-2544f818416cERC")
    private String componentOfferingRelationERC;
    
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
