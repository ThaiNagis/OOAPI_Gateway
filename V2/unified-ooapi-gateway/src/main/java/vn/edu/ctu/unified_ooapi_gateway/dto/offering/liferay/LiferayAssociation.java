package vn.edu.ctu.unified_ooapi_gateway.dto.offering.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayAssociation {
    private Long id;
    private String externalReferenceCode;
    private String dateCreated;
    private String dateModified;
    private Map<String, Object> status;
    
    // Relationship fields
    @JsonProperty("r_associationes_c_offeringId")
    private Long r_associationes_c_offeringId;
    
    @JsonProperty("r_associationes_c_offeringERC")
    private String r_associationes_c_offeringERC;
    
    @JsonProperty("r_resultAssociation_c_resultId")
    private Long r_resultAssociation_c_resultId;
    
    @JsonProperty("r_resultAssociation_c_resultERC")
    private String r_resultAssociation_c_resultERC;
    
    @JsonProperty("r_associations_c_personsId")
    private Long r_associations_c_personsId;
    
    @JsonProperty("r_associations_c_personsERC")
    private String r_associations_c_personsERC;
    
    // Business fields
    private String associationID;
    private Map<String, String> associationType;
    private Map<String, String> role;
    private Map<String, String> state;
    private Map<String, String> remoteState;
    private List<Map<String, Object>> consumers;
    private Map<String, Object> ext;
}
