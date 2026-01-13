package vn.edu.ctu.unified_ooapi_gateway.dto.association.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Consumer (Person) object for OOAPI
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Consumer {
    private String consumerId;
    private String givenName;
    private String surnamePrefix;
    private String surname;
    private String displayName;
    private String dateOfBirth;
    private String cityOfBirth;
    private String countryOfBirth;
    private String nationality;
    private String dateOfNationality;
    private String gender;
    private String affiliations;
    private String mail;
    private String telephoneNumber;
    private String mobileNumber;
    private String photoSocial;
    private String photoOfficial;
    private String languageOfChoice;
}
