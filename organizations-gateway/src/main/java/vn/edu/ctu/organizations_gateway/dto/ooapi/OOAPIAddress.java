package vn.edu.ctu.organizations_gateway.dto.ooapi;

import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class OOAPIAddress {
    private String addressType; // Liferay type.key
    private String street;
    private String streetNumber;
    private List<LocalizedString> additional;
    private String postalCode;
    private String city;
    private String countryCode;
    private Geolocation geolocation; // Sẽ được gộp từ API con
    private Map<String, Object> ext;
}