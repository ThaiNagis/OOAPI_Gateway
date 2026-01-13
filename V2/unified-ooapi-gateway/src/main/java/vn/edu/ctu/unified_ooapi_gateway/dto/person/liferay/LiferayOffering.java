package vn.edu.ctu.unified_ooapi_gateway.dto.person.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayOffering {
    private Long id;
    private String externalReferenceCode;
    private String offeringID;
    private String primaryCode;
    private String name;
    private String description;
    private String abbreviation;
    private String teachingLanguage;
    private String link;
    private String otherCodes;
    
    private Map<String, String> offeringType;
    private Map<String, String> modeOfDelivery;
    private List<Map<String, String>> resultValueType;
    
    private Integer maxNumberStudents;
    private Integer minNumberStudents;
    private Integer enrolledNumberStudents;
    private Integer pendingNumberStudents;
    private Boolean resultExpected;
    
    private String startDate;
    private String endDate;
    private String enrollStartDate;
    private String enrollEndDate;
    private String flexibleEntryPeriodStart;
    private String flexibleEntryPeriodEnd;
    
    // Relationships
    private Long r_offerings_c_organizationId;
    private String r_offerings_c_organizationERC;
    private Long r_academicSessionOffering_c_academicSessionId;
    private String r_academicSessionOffering_c_academicSessionERC;
    private Long r_programOff_c_programOfferingId;
    private String r_programOff_c_programOfferingERC;
}
