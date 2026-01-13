package vn.edu.ctu.unified_ooapi_gateway.dto.group.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayPerson {
    private Long id;
    private String externalReferenceCode;
    private String dateCreated;
    private String dateModified;
    
    // Basic info
    private String personId;
    private String primaryCode;
    private String givenName;
    private String surname;
    private String surnamePrefix;
    private String displayName;
    private String initials;
    
    // Birth info
    private String dateOfBirth;
    private String cityOfBirth;
    private String countryOfBirth;
    
    // Nationality
    private String nationality;
    private String dateOfNationality;
    
    @JsonProperty("nationality_i18n")
    private Map<String, String> nationalityI18n;
    
    // Contact
    private String mail;
    private String secondaryMail;
    private String telephoneNumber;
    private String mobileNumber;
    
    // Additional info
    private Boolean activeEnrollment;
    private PicklistValue gender;
    private String office;
    private String titlePrefix;
    private String titleSuffix;
    
    @JsonProperty("titlePrefix_i18n")
    private Map<String, String> titlePrefixI18n;
    
    @JsonProperty("titleSuffix_i18n")
    private Map<String, String> titleSuffixI18n;
    
    // Affiliation
    private PicklistValue affiliations;
    
    // Language
    private String languageOfChoice;
    
    // ICE Contact
    @JsonProperty("iCEName")
    private String iceName;
    
    @JsonProperty("iCEPhoneNumber")
    private String icePhoneNumber;
    
    @JsonProperty("iCERelation")
    private String iceRelation;
    
    @JsonProperty("iCEName_i18n")
    private Map<String, String> iceNameI18n;
    
    @JsonProperty("iCEPhoneNumber_i18n")
    private Map<String, String> icePhoneNumberI18n;
    
    @JsonProperty("iCERelation_i18n")
    private Map<String, String> iceRelationI18n;
    
    // Other codes
    private String otherCodes;
    
    @JsonProperty("otherCodes_i18n")
    private Map<String, String> otherCodesI18n;
    
    @Data
    public static class PicklistValue {
        private String key;
        private String name;
    }
}
