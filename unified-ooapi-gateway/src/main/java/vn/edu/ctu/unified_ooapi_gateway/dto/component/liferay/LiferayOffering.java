package vn.edu.ctu.unified_ooapi_gateway.dto.component.liferay;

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
    private String abbreviation;
    private String description;
    private String link;
    private String teachingLanguage;
    private Integer minNumberStudents;
    private Integer maxNumberStudents;
    private Integer enrolledNumberStudents;
    private Integer pendingNumberStudents;
    private Boolean resultExpected;
    private String primaryCode;
    private String otherCodes;
    
    @JsonProperty("offeringID")
    private String offeringID;
    
    private Map<String, String> offeringType;
    private Map<String, String> modeOfDelivery;
    private List<Map<String, String>> resultValueType;
    
    private String startDate;
    private String endDate;
    private String enrollStartDate;
    private String enrollEndDate;
    private String flexibleEntryPeriodStart;
    private String flexibleEntryPeriodEnd;
    
    @JsonProperty("r_offerings_c_organizationERC")
    private String organizationERC;
    
    @JsonProperty("r_offerings_c_organizationId")
    private Long organizationId;
    
    @JsonProperty("r_offering_c_courseOfferingERC")
    private String courseOfferingERC;
    
    @JsonProperty("r_offering_c_courseOfferingId")
    private Long courseOfferingId;
    
    @JsonProperty("r_academicSessionOffering_c_academicSessionERC")
    private String academicSessionERC;
    
    @JsonProperty("r_academicSessionOffering_c_academicSessionId")
    private Long academicSessionId;
    
    @JsonProperty("r_componentOffering_c_componentOfferingERC")
    private String componentOfferingERC;
    
    @JsonProperty("r_componentOffering_c_componentOfferingId")
    private Long componentOfferingId;
}
