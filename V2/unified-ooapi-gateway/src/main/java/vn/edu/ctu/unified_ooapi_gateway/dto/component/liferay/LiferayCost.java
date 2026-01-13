package vn.edu.ctu.unified_ooapi_gateway.dto.component.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayCost {
    private Long id;
    private String externalReferenceCode;
    private String displayAmount;
    private String amountWithoutVat;
    private String amounts;
    private String currency;
    private String vatAmount;
    private Map<String, String> costType;
    
    @JsonProperty("r_priceInformation_c_offeringERC")
    private String offeringERC;
    
    @JsonProperty("r_priceInformation_c_offeringId")
    private Long offeringId;
}
