package vn.edu.ctu.unified_ooapi_gateway.dto.group.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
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
    private String dateOfBirth; // "yyyy-MM-dd"
    private String cityOfBirth;
    private String countryOfBirth;
    private String nationality;
    private String dateOfNationality; // "yyyy-MM-dd"
    private List<String> affiliations;
    private String mail;
    private String secondaryMail;
    private String telephoneNumber;
    private String mobileNumber;
    private String photoSocial;
    private String photoOfficial;
    private String gender; // "M", "F", "U", "X"
    private String titlePrefix;
    private String titleSuffix;
    private String office;
    private Address address;
    private String iCEName;
    private String iCEPhoneNumber;
    private String iCERelation;
    private List<String> languageOfChoice;
    private List<Code> otherCodes;
    private List<Consumer> consumers;
    private Map<String, Object> ext;
}
