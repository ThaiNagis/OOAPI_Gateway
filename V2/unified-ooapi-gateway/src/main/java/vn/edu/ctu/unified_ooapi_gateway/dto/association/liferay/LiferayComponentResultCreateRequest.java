package vn.edu.ctu.unified_ooapi_gateway.dto.association.liferay;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for creating Component Result in Liferay
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LiferayComponentResultCreateRequest {
    private String externalReferenceCode;
    private List<String> keywords;
    private List<Permission> permissions;
    private List<Long> taxonomyCategoryIds;

    private String comment;
    private KeyName pass;

    @JsonProperty("r_componentResult_c_associationId")
    private Long associationId;

    @JsonProperty("r_componentResult_c_associationERC")
    private String associationERC;

    private String resultDate;
    
    @JsonProperty("resultID")
    private String resultID;
    
    private String score;
    private KeyName state;
    private Integer weight;
}