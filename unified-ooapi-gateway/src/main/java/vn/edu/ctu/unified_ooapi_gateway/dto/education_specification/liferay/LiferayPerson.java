package vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayPerson {
    private Long id;
    private String externalReferenceCode;
    
    private String personId;
    private String displayName;
    private String givenName;
    private String surname;
    private String mail;
    private String telephoneNumber;
    private String dateOfBirth;
    private String cityOfBirth;
    
    private Map<String, String> gender;
    private Map<String, String> affiliations;
    private Boolean activeEnrollment;
}
