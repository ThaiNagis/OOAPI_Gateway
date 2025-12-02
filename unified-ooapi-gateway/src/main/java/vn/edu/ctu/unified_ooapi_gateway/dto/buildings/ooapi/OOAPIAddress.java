package vn.edu.ctu.unified_ooapi_gateway.dto.buildings.ooapi;


import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class OOAPIAddress {
    private String addressType;
    private String street;
    private String streetNumber;
    private List<LocalizedString> additional;
    private String postalCode;
    private String city;
    private String countryCode;
    private Geolocation geolocation;
    private Map<String, Object> ext;
}