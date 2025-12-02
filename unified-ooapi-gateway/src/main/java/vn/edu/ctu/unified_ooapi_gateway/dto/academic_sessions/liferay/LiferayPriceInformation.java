package vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayPriceInformation {
    private Long id;
    private String externalReferenceCode;
    private String priceInformationERC;
    private String amounts;
    private String vatAmount;
    private String amountWithoutVat;
    private String currency;
    private String displayAmount;
    private CostType costType;
    
    @JsonProperty("r_priceInformation_c_offeringId")
    private Long rPriceInformationCOfferingId;
    
    @JsonProperty("r_priceInformation_c_offeringERC")
    private String rPriceInformationCOfferingERC;
    
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CostType {
        private String key;
        private String name;
    }
}
