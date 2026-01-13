package vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayPersonResponse {
    private List<LiferayPerson> items;
}
