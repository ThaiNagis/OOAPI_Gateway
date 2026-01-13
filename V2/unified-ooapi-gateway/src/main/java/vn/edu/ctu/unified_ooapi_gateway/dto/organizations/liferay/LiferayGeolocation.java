package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayGeolocation {
    private Long id;
    private Double latitude;
    
    @JsonProperty("longtituede") // Map tá»« field typo cá»§a Liferay
    private Double longitude;
}