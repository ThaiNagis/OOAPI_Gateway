package vn.edu.ctu.unified_ooapi_gateway.dto.person.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayResult {
    private Long id;
    private String externalReferenceCode;
    private String state;
    private String pass;
    private String comment;
    private String score;
    private String resultDate;
    private String ext;
    private Map<String, String> studyLoad;
}
