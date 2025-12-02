package vn.edu.ctu.unified_ooapi_gateway.dto.association.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;

/**
 * DTO for Liferay Component Result API response
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayComponentResultDTO {
    private Long id;
    private String externalReferenceCode;
    
    @JsonProperty("resultID")
    private String resultID;
    
    private String score;
    private Map<String, String> pass;
    private String resultDate;
    private String comment;
    private Map<String, String> state;
    private Integer weight;
    
    @JsonProperty("r_componentResult_c_associationERC")
    private String associationERC;
    
    @JsonProperty("r_componentResult_c_associationId")
    private Long associationId;
}
