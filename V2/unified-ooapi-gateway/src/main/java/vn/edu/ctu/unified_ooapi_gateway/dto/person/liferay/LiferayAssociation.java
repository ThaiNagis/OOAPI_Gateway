package vn.edu.ctu.unified_ooapi_gateway.dto.person.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayAssociation {
    private Long id;
    private String externalReferenceCode;
    private String associationID;
    
    private Map<String, String> associationType;
    private Map<String, String> role;
    private Map<String, String> state;
    private Map<String, String> remoteState;
    
    // Relationship IDs
    private Long r_associations_c_personsId;
    private String r_associations_c_personsERC;
    private Long r_associationes_c_offeringId;
    private String r_associationes_c_offeringERC;
    private Long r_resultAssociation_c_resultId;
    private String r_resultAssociation_c_resultERC;
}
