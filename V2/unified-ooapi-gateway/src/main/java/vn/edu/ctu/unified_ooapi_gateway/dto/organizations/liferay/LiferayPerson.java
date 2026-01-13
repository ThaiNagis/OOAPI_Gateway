package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayPerson {
    private Long id;
    
    @JsonProperty("externalReferenceCode")
    private String externalReferenceCode;
    
    @JsonProperty("personId")
    private String personId;
    
    @JsonProperty("displayName")
    private String displayName;
    
    @JsonProperty("givenName")
    private String givenName;
    
    @JsonProperty("surname")
    private String surname;
    
    @JsonProperty("mail")
    private String mail;
    
    @JsonProperty("telephoneNumber")
    private String telephoneNumber;
    
    @JsonProperty("gender")
    private Map<String, String> gender;
    
    @JsonProperty("dateOfBirth")
    private String dateOfBirth;
    
    @JsonProperty("cityOfBirth")
    private String cityOfBirth;
    
    @JsonProperty("affiliations")
    private Map<String, String> affiliations;
    
    @JsonProperty("activeEnrollment")
    private Boolean activeEnrollment;
}
