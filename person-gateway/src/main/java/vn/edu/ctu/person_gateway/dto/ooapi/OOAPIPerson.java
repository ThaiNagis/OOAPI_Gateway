package vn.edu.ctu.person_gateway.dto.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIPerson {
    private String personId;
    private PrimaryCode primaryCode;
    private String givenName;
    private String surnamePrefix;
    private String surname;
    private String displayName;
    private String initials;
    private Boolean activeEnrollment;
    private String dateOfBirth;
    private String cityOfBirth;
    private String countryOfBirth;
    private String nationality;
    private String dateOfNationality;
    
    private List<String> affiliations; // OOAPI mẫu là List String
    
    private String mail;
    private String secondaryMail;
    private String telephoneNumber;
    private String mobileNumber;
    
    private String photoSocial;
    private String photoOfficial;
    private String gender;
    
    private String titlePrefix;
    private String titleSuffix;
    private String office;
    
    private OOAPIAddress address; // OOAPI Person chỉ chứa 1 address object (không phải list)
    
    @JsonProperty("ICEName")
    private String iceName;
    
    @JsonProperty("ICEPhoneNumber")
    private String icePhoneNumber;
    
    @JsonProperty("ICERelation")
    private String iceRelation;
    
    private List<String> languageOfChoice;
    private List<Code> otherCodes;
    private List<Consumer> consumers;
    private Map<String, Object> ext;
}