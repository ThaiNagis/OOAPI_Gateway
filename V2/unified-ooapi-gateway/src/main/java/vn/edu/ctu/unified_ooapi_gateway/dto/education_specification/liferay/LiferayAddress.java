package vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayAddress {
    private Long id;
    private String externalReferenceCode;
    
    private Map<String, String> type;
    private String street;
    private Integer streetNumber;
    private String additional;
    private String postalCode;
    private String city;
    private String countryCode;
    private String communeWard;
    private String hamletArea;
    private String description;
    
    @JsonProperty("r_address_c_organizationId")
    private Long organizationId;
    @JsonProperty("r_address_c_organizationERC")
    private String organizationERC;
}
