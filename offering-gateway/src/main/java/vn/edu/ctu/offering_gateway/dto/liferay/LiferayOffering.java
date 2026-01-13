package vn.edu.ctu.offering_gateway.dto.liferay;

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
    private String name;
    private String description;
    private String abbreviation;
    private String link;
    private String offeringID;
    private String primaryCode;
    private String otherCodes;
    private String teachingLanguage;

    // Dates
    private String startDate;
    private String endDate;
    private String enrollStartDate;
    private String enrollEndDate;
    private String flexibleEntryPeriodStart;
    private String flexibleEntryPeriodEnd;

    // Numbers
    private Integer minNumberStudents;
    private Integer maxNumberStudents;
    private Integer enrolledNumberStudents;
    private Integer pendingNumberStudents;
    private Boolean resultExpected;

    // Picklists
    private Map<String, String> offeringType;
    private Map<String, String> modeOfDelivery;
    private List<Map<String, String>> resultValueType;

    // --- Liên kết ---
    @JsonProperty("r_offerings_c_organizationId")
    private Long organizationId; // ID (số) của Organization
    
    @JsonProperty("r_offerings_c_organizationERC")
    private String organizationERC; // ERC của Organization

    @JsonProperty("r_programOff_c_programOfferingERC")
    private String programERC; // ERC của Program

    @JsonProperty("r_offering_c_courseOfferingId")
    private Long courseOfferingId; // ID (số) của CourseOffering
    
    @JsonProperty("r_offering_c_courseOfferingERC")
    private String courseERC; // ERC của CourseOffering (không phải Course thực sự)

    @JsonProperty("r_componentOffering_c_componentOfferingId")
    private Long componentOfferingId; // ID (số) của ComponentOffering

    @JsonProperty("r_componentOffering_c_componentOfferingERC")
    private String componentERC; // ERC của Component
    
    @JsonProperty("r_academicSessionOffering_c_academicSessionERC")
    private String academicSessionERC; // ERC của AcademicSession
}