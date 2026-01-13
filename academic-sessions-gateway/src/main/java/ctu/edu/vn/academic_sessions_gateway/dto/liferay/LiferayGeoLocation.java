package ctu.edu.vn.academic_sessions_gateway.dto.liferay;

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
