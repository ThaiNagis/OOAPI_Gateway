package vn.edu.ctu.education_specification_gateway.dto.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIAddress {
    private String addressType;
    private String street;
    private String streetNumber;
    private List<LocalizedString> additional;
    private String postalCode;
    private String city;
    private String countryCode;
    private OOAPIGeoLocation geolocation;
    private Map<String, Object> ext;
}
