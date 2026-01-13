package vn.edu.ctu.education_specification_gateway.dto.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayAddressResponse {
    private List<LiferayAddress> items;
}
