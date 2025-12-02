package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayCost {
    private Long id;
    
    @JsonProperty("externalReferenceCode")
    private String externalReferenceCode;
    
    @JsonProperty("costType")
    private Map<String, String> costType;
    
    @JsonProperty("amounts")
    private String amounts;
    
    @JsonProperty("vatAmount")
    private String vatAmount;
    
    @JsonProperty("amountWithoutVat")
    private String amountWithoutVat;
    
    @JsonProperty("currency")
    private String currency;
    
    @JsonProperty("displayAmount")
    private String displayAmount;
    
    @JsonProperty("r_priceInformation_c_offeringId")
    private Long r_priceInformation_c_offeringId;
    
    @JsonProperty("r_priceInformation_c_offeringERC")
    private String r_priceInformation_c_offeringERC;
    
    @JsonProperty("priceInformationERC")
    private String priceInformationERC;
}
