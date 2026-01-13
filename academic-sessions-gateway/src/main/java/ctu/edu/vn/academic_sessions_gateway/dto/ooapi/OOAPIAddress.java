package ctu.edu.vn.academic_sessions_gateway.dto.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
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
