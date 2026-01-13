package vn.edu.ctu.education_specification_gateway.dto.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayGeoLocation {
    private Long id;
    private String externalReferenceCode;
    private String geoLocationID;
    
    private Double latitude;
    
    @JsonProperty("longtituede") // Typo trong Liferay API
    private Double longtituede;
    
    // Getter để normalize tên field
    public Double getLongitude() {
        return longtituede;
    }
}
