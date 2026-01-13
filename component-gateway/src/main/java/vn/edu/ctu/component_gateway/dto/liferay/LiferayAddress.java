package vn.edu.ctu.component_gateway.dto.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayAddress {
    private Long id; // ID của Address, dùng để lấy Geolocation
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