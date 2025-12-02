package vn.edu.ctu.unified_ooapi_gateway.dto.offering.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayCost {
    private Long id;
    private String externalReferenceCode;
    
    @JsonProperty("displayAmount")
    private String displayAmount;
    
    @JsonProperty("amountWithoutVat")
    private String amountWithoutVat;
    
    @JsonProperty("amounts")
    private String amounts;
    
    @JsonProperty("costType")
    private Map<String, String> costType;
    
    @JsonProperty("currency")
    private String currency;
    
    @JsonProperty("vatAmount")
    private String vatAmount;
    
    @JsonProperty("r_priceInformation_c_offeringId")
    private Long offeringId;
    
    @JsonProperty("r_priceInformation_c_offeringERC")
    private String offeringERC;
}
