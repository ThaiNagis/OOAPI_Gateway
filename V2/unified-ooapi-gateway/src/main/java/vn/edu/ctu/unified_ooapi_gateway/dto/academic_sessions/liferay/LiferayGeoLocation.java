package vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayGeoLocation {
    private Long id;
    private String externalReferenceCode;
    private String geoLocationID;
    private Double latitude;
    private Double longtituede; // Typo in Liferay API
}
