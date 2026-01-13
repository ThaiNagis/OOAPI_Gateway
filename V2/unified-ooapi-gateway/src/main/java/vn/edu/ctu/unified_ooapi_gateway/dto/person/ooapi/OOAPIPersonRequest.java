package vn.edu.ctu.unified_ooapi_gateway.dto.person.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * Request body for POST /persons endpoint
 * Based on OOAPI v5 specification
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIPersonRequest {
    private PrimaryCode primaryCode; // required
    private String givenName; // required
    private String surnamePrefix;
    private String surname; // required
    private String displayName; // required
    private String initials;
    private Boolean activeEnrollment; // required
    private String dateOfBirth; // <date> RFC3339
    private String cityOfBirth;
    private String countryOfBirth;
    private String nationality;
    private String dateOfNationality; // <date>
    
    private List<String> affiliations; // required - ["student", "employee", "guest"]
    
    private String mail; // required
    private String secondaryMail;
    private String telephoneNumber;
    private String mobileNumber;
    
    private String photoSocial; // <uri>
    private String photoOfficial; // <uri>
    private String gender; // "M", "F", "U", "X"
    
    private String titlePrefix;
    private String titleSuffix;
    private String office;
    
    private OOAPIAddress address;
    
    @JsonProperty("ICEName")
    private String iceName;
    
    @JsonProperty("ICEPhoneNumber")
    private String icePhoneNumber;
    
    @JsonProperty("ICERelation")
    private String iceRelation; // "partner", "parent", "other"
    
    private List<String> languageOfChoice; // RFC3066
    private List<Code> otherCodes;
    private List<Consumer> consumers;
    private Map<String, Object> ext;
}
