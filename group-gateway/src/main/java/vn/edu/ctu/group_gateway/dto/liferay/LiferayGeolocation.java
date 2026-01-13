package vn.edu.ctu.group_gateway.dto.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayGeolocation {
    private Long id;
    private String externalReferenceCode;
    private String dateCreated;
    private String dateModified;
    
    private String geoLocationID;
    private Double latitude;
    private Double longtituede; // Liferay has typo: "longtituede"
}
