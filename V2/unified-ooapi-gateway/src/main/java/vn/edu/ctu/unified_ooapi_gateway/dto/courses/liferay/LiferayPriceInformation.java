package vn.edu.ctu.unified_ooapi_gateway.dto.courses.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayPriceInformation {
    private Long id;
    private String externalReferenceCode;
    
    // Price fields
    private Map<String, String> costType;
    private String currency;
    private String amounts;
    private String vatAmount;
    private String amountWithoutVat;
    private String displayAmount;
    
    // Relationships
    @JsonProperty("r_priceInformation_c_offeringId")
    private Long offeringId;
    
    @JsonProperty("r_priceInformation_c_offeringERC")
    private String offeringERC;
    
    private String priceInformationERC;
}
