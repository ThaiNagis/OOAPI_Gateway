package vn.edu.ctu.organizations_gateway.dto.liferay;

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
    private String additional; // Thêm từ JSON mẫu
    private String hamletArea; // Thêm từ JSON mẫu
    private Map<String, String> type; // Picklist
}