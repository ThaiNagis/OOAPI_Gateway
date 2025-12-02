package vn.edu.ctu.unified_ooapi_gateway.dto.buildings.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayCode {
    private Long id;
    private String code;
    private Map<String, Object> codeType;
    private String externalReferenceCode;
}
