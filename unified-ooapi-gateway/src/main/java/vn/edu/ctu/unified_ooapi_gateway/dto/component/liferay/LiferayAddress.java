package vn.edu.ctu.unified_ooapi_gateway.dto.component.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayAddress {
    private Long id; // ID cá»§a Address, dÃ¹ng Ä‘á»ƒ láº¥y Geolocation
    private String externalReferenceCode;
    private String street;
    private Integer streetNumber;
    private String city;
    private String postalCode;
    private String countryCode;
    private String additional;
    private String hamletArea;
    private Map<String, String> type; // Picklist
}