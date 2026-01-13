package vn.edu.ctu.unified_ooapi_gateway.dto.association.liferay;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * DTO for creating Association in Liferay
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LiferayAssociationCreateRequest {
    private String externalReferenceCode;
    private List<String> keywords;
    private List<Permission> permissions;
    private List<Long> taxonomyCategoryIds;

    @JsonProperty("associationID")
    private String associationID;

    private KeyName associationType;
    private KeyName role;
    private KeyName state;
    private KeyName remoteState;

    @JsonProperty("r_associationes_c_offeringId")
    private Long offeringId;

    @JsonProperty("r_associationes_c_offeringERC")
    private String offeringERC;

    @JsonProperty("r_associations_c_personsId")
    private Long personsId;

    @JsonProperty("r_associations_c_personsERC")
    private String personsERC;

    // Result arrays
    private List<LiferayProgramResultCreateRequest> programResult;
    private List<LiferayComponentResultCreateRequest> componentResult;
    private List<LiferayCourseResultCreateRequest> courseResult;

    // Ext field
    private Map<String, Object> ext;
}