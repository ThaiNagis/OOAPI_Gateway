package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi;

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
    private Geolocation geolocation; // Sáº½ Ä‘Æ°á»£c gá»™p tá»« API con
    private Map<String, Object> ext;
}