package vn.edu.ctu.unified_ooapi_gateway.dto.person.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayGeolocation {
    private Double latitude;
    private Double longtituede; // Giá»¯ nguyÃªn lá»—i chÃ­nh táº£ cá»§a Liferay
}