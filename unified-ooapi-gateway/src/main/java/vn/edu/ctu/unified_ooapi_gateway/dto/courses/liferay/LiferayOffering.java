package vn.edu.ctu.unified_ooapi_gateway.dto.courses.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayOffering {
    private Long id;
    private String externalReferenceCode;
    
    // Basic info
    private String name;
    private String abbreviation;
    private String description;
    private String link;
    private String offeringID;
    private String offeringsERC;
    
    // Type and delivery
    private Map<String, String> offeringType;
    private Map<String, String> modeOfDelivery;
    private String teachingLanguage;
    
    // Students
    private Integer maxNumberStudents;
    private Integer minNumberStudents;
    private Integer enrolledNumberStudents;
    private Integer pendingNumberStudents;
    
    // Result
    private Boolean resultExpected;
    private List<Map<String, String>> resultValueType;
    
    // Dates
    private String startDate;
    private String endDate;
    private String enrollStartDate;
    private String enrollEndDate;
    private String flexibleEntryPeriodStart;
    private String flexibleEntryPeriodEnd;
    
    // Other
    private String consumers;
    private String otherCodes;
    private String ext;
    
    // Relationships
    @JsonProperty("r_offering_c_courseOfferingId")
    private Long courseOfferingId;
    
    @JsonProperty("r_offering_c_courseOfferingERC")
    private String courseOfferingERC;
    
    @JsonProperty("r_academicSessionOffering_c_academicSessionId")
    private Long academicSessionId;
    
    @JsonProperty("r_academicSessionOffering_c_academicSessionERC")
    private String academicSessionERC;
    
    @JsonProperty("r_offerings_c_organizationId")
    private Long organizationId;
    
    @JsonProperty("r_offerings_c_organizationERC")
    private String organizationERC;
    
    @JsonProperty("r_programOff_c_programOfferingId")
    private Long programOfferingId;
    
    @JsonProperty("r_programOff_c_programOfferingERC")
    private String programOfferingERC;
    
    @JsonProperty("r_componentOffering_c_componentOfferingId")
    private Long componentOfferingId;
    
    @JsonProperty("r_componentOffering_c_componentOfferingERC")
    private String componentOfferingERC;
}
