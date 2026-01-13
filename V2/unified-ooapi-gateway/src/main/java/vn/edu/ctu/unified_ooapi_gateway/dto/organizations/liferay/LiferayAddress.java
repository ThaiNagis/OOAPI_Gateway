package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayAddress {
    private Long id;
    private String externalReferenceCode;
    private String street;
    private Integer streetNumber;
    private String city;
    private String postalCode;
    private String countryCode;
    private String additional; // ThÃªm tá»« JSON máº«u
    private String hamletArea; // ThÃªm tá»« JSON máº«u
    private Map<String, String> type; // Picklist
}