package vn.edu.ctu.unified_ooapi_gateway.dto.buildings.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayGeolocation {
    private Long id;
    private String externalReferenceCode;
    private Double latitude;
    private Double longtituede; // Lưu ý: Liferay dùng "longtituede" (typo)
    private String geoLocationID;
    private String dateCreated;
    private String dateModified;
}
