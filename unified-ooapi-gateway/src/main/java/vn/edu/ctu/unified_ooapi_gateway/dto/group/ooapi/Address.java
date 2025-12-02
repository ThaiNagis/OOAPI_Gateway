package vn.edu.ctu.unified_ooapi_gateway.dto.group.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Address {
    private String addressType; // "postal", "visit", "deliveries"
    private String street;
    private String streetNumber;
    private List<LocalizedString> additional;
    private String postalCode;
    private String city;
    private String countryCode;
    private GeoLocation geolocation;
    private Map<String, Object> ext;
}
