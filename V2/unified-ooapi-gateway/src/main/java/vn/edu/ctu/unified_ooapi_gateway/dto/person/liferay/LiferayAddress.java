package vn.edu.ctu.unified_ooapi_gateway.dto.person.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayAddress {
    private Long id;
    private String street;
    private Integer streetNumber;
    private String city;
    private String postalCode;
    private String countryCode;
    private String additional;
    private Map<String, String> type;
    
    // Nested relationships
    private java.util.List<LiferayGeolocation> geolocations;
}