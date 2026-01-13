package vn.edu.ctu.unified_ooapi_gateway.dto.offering.liferay;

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

    // --- LiÃªn káº¿t ---
    @JsonProperty("r_offerings_c_organizationId")
    private Long organizationId; // ID (sá»‘) cá»§a Organization
    
    @JsonProperty("r_offerings_c_organizationERC")
    private String organizationERC; // ERC cá»§a Organization

    @JsonProperty("r_programOff_c_programOfferingERC")
    private String programERC; // ERC cá»§a Program

    @JsonProperty("r_offering_c_courseOfferingId")
    private Long courseOfferingId; // ID (sá»‘) cá»§a CourseOffering
    
    @JsonProperty("r_offering_c_courseOfferingERC")
    private String courseERC; // ERC cá»§a CourseOffering (khÃ´ng pháº£i Course thá»±c sá»±)

    @JsonProperty("r_componentOffering_c_componentOfferingId")
    private Long componentOfferingId; // ID (sá»‘) cá»§a ComponentOffering

    @JsonProperty("r_componentOffering_c_componentOfferingERC")
    private String componentERC; // ERC cá»§a Component
    
    @JsonProperty("r_academicSessionOffering_c_academicSessionERC")
    private String academicSessionERC; // ERC cá»§a AcademicSession
}