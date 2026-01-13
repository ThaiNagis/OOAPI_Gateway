package vn.edu.ctu.unified_ooapi_gateway.dto.offering.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayResult {
    private Long id;
    private String externalReferenceCode;
    private String dateCreated;
    private String dateModified;
    private Map<String, Object> status;
    
    // Result fields
    private String state;
    private String pass;
    private String score;
    private String comment;
    private String resultDate;
    private Map<String, String> studyLoad;
    private Object ext; // Can be either String or Map depending on Liferay response
}
