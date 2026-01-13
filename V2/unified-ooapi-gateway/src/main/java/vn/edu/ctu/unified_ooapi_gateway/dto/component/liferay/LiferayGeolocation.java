package vn.edu.ctu.unified_ooapi_gateway.dto.component.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayGeolocation {
    private Long id;
    private Double latitude;
    private Double longtituede; // Lá»—i chÃ­nh táº£ tá»« Liferay
}