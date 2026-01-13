package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayOffering {
    private Long id;
    
    @JsonProperty("externalReferenceCode")
    private String externalReferenceCode;
    
    @JsonProperty("offeringID")
    private String offeringID;
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("abbreviation")
    private String abbreviation;
    
    @JsonProperty("description")
    private String description;
    
    @JsonProperty("primaryCode")
    private String primaryCode;
    
    @JsonProperty("otherCodes")
    private String otherCodes;
    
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
    
    @JsonProperty("link")
    private String link;
    
    @JsonProperty("consumers")
    private String consumers;
    
    @JsonProperty("ext")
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
    
    @JsonProperty("r_offerings_c_organizationId")
    private Long r_offerings_c_organizationId;
    
    @JsonProperty("r_offerings_c_organizationERC")
    private String r_offerings_c_organizationERC;
    
    @JsonProperty("r_programOff_c_programOfferingId")
    private Long r_programOff_c_programOfferingId;
    
    @JsonProperty("r_programOff_c_programOfferingERC")
    private String r_programOff_c_programOfferingERC;
    
    @JsonProperty("r_offering_c_courseOfferingId")
    private Long r_offering_c_courseOfferingId;
    
    @JsonProperty("r_offering_c_courseOfferingERC")
    private String r_offering_c_courseOfferingERC;
    
    @JsonProperty("r_componentOffering_c_componentOfferingId")
    private Long r_componentOffering_c_componentOfferingId;
    
    @JsonProperty("r_componentOffering_c_componentOfferingERC")
    private String r_componentOffering_c_componentOfferingERC;
    
    @JsonProperty("r_academicSessionOffering_c_academicSessionId")
    private Long r_academicSessionOffering_c_academicSessionId;
    
    @JsonProperty("r_academicSessionOffering_c_academicSessionERC")
    private String r_academicSessionOffering_c_academicSessionERC;
    
    @JsonProperty("offeringsERC")
    private String offeringsERC;
}
