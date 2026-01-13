package vn.edu.ctu.unified_ooapi_gateway.dto.person.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import java.util.Map;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LiferayPerson {
    private Long id;
    private String externalReferenceCode;
    private String personId; // B2110941
    private String primaryCode;
    private String otherCodes;
    
    private String givenName;
    private String surname;
    private String surnamePrefix; // "Khoa Nguyen"
    private String displayName;
    private String initials;
    
    private String dateOfBirth;
    private String cityOfBirth;
    private String countryOfBirth;
    private String nationality; // "VN"
    private String dateOfNationality;
    
    private String mail;
    private String secondaryMail;
    private String telephoneNumber;
    private String mobileNumber;
    
    private String office;
    private String titlePrefix;
    private String titleSuffix;
    
    private Boolean activeEnrollment;
    
    // CÃ¡c trÆ°á»ng picklist (Map key/name)
    private Map<String, String> gender;
    private Map<String, String> affiliations;
    
    // ICE (In Case of Emergency) - Liferay field names with exact casing
    @JsonProperty("iCEName")
    private String iCEName;
    
    @JsonProperty("iCEPhoneNumber")
    private String iCEPhoneNumber;
    
    @JsonProperty("iCERelation")
    private String iCERelation;
    
    // Language preference
    private String languageOfChoice;
    
    // Nested relationships
    private java.util.List<LiferayAddress> addresses;
}