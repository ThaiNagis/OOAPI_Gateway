package vn.edu.ctu.unified_ooapi_gateway.dto.association.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;

/**
 * DTO for Liferay Association API response
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayAssociationDTO {
    private Long id;
    private String externalReferenceCode;
    private String dateCreated;
    private String dateModified;
    
    @JsonProperty("associationID")
    private String associationID;
    
    private Map<String, String> associationType;
    private Map<String, String> role;
    private Map<String, String> state;
    private Map<String, String> remoteState;
    
    // Person references - both variants supported
    @JsonProperty("r_associations_c_personsERC")
    private String personsERC;
    
    @JsonProperty("r_associations_c_personsId")
    private Long personsId;
    
    // Offering references - both variants supported  
    @JsonProperty("r_associationes_c_offeringERC")
    private String offeringERC;
    
    @JsonProperty("r_associationes_c_offeringId")
    private Long offeringId;
    
    // Alternative field name for persons ERC (7104a957-71f3-8c24-51c5-214f6f0f36d9ERC)
    @JsonProperty("7104a957-71f3-8c24-51c5-214f6f0f36d9ERC")
    private String alternativePersonsERC;
    
    // Additional ERC fields
    @JsonProperty("associationesERC")
    private String associationesERC;
    
    /**
     * Get persons ERC, trying multiple field names
     */
    public String getPersonsERC() {
        if (personsERC != null) return personsERC;
        if (alternativePersonsERC != null) return alternativePersonsERC;
        return null;
    }
    
    /**
     * Get offering ERC, trying multiple field names
     */
    public String getOfferingERC() {
        if (offeringERC != null) return offeringERC;
        if (associationesERC != null) return associationesERC;
        return null;
    }
}
