package vn.edu.ctu.unified_ooapi_gateway.dto.group.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayAddress {
    private Long id;
    private String externalReferenceCode;
    private String dateCreated;
    private String dateModified;
    
    private String description;
    private PicklistValue type;
    private String street;
    private Integer streetNumber;
    private String additional;
    private String city;
    private String postalCode;
    private String countryCode;
    
    @JsonProperty("r_address_c_organizationId")
    private Long organizationId;
    
    @JsonProperty("r_address_c_organizationERC")
    private String organizationERC;
    
    private String addressERC;
    
    @Data
    public static class PicklistValue {
        private String key;
        private String name;
    }
}
