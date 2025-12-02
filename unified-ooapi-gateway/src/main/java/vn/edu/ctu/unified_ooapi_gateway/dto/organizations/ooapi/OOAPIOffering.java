package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * OOAPI Offering DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIOffering {
    @JsonProperty("offeringId")
    private String offeringId;
    
    @JsonProperty("primaryCode")
    private PrimaryCode primaryCode;
    
    @JsonProperty("offeringType")
    private String offeringType;
    
    @JsonProperty("academicSession")
    private String academicSession;
    
    @JsonProperty("name")
    private List<LocalizedString> name;
    
    @JsonProperty("abbreviation")
    private String abbreviation;
    
    @JsonProperty("description")
    private List<LocalizedString> description;
    
    @JsonProperty("teachingLanguage")
    private String teachingLanguage;
    
    @JsonProperty("modeOfDelivery")
    private List<String> modeOfDelivery;
    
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
    private String resultValueType;
    
    @JsonProperty("link")
    private String link;
    
    @JsonProperty("otherCodes")
    private List<Code> otherCodes;
    
    @JsonProperty("consumers")
    private List<Consumer> consumers;
    
    @JsonProperty("ext")
    private Map<String, Object> ext;
    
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
    
    @JsonProperty("addresses")
    private List<OOAPIAddress> addresses;
    
    @JsonProperty("priceInformation")
    private List<OOAPICost> priceInformation;
    
    @JsonProperty("program")
    private String program;
    
    @JsonProperty("course")
    private String course;
    
    @JsonProperty("programOffering")
    private String programOffering;
    
    @JsonProperty("courseOffering")
    private String courseOffering;
    
    @JsonProperty("component")
    private String component;
    
    @JsonProperty("room")
    private OOAPIRoom room;
    
    @JsonProperty("organization")
    private String organization;
}
