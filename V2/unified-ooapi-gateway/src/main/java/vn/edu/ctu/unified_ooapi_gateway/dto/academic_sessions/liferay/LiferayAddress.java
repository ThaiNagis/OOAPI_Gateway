package vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayAddress {
    private Long id;
    private String externalReferenceCode;
    private String addressERC;
    private String street;
    private Integer streetNumber;
    private String additional;
    private String postalCode;
    private String city;
    private String countryCode;
    private String hamletArea;
    private String description;
    private AddressType type;
    
    @JsonProperty("r_address_c_organizationId")
    private Long rAddressCOrganizationId;
    
    @JsonProperty("r_address_c_organizationERC")
    private String rAddressCOrganizationERC;
    
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AddressType {
        private String key;
        private String name;
    }
}
