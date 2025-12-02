package vn.edu.ctu.unified_ooapi_gateway.dto.offering.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayGeolocationResponse {
    private List<LiferayGeolocation> items;
}