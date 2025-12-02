package vn.edu.ctu.unified_ooapi_gateway.dto.rooms.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayGeolocation {
    private Long id;
    private String externalReferenceCode;
    private String name;
    private Double latitude;

    @JsonProperty("longtituede") // Liferay field uses a typo for longitude
    private Double longitude;
    private String description;
}
