package vn.edu.ctu.unified_ooapi_gateway.dto.organizations.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * OOAPI Cost/PriceInformation DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPICost {
    @JsonProperty("costType")
    private String costType;
    
    @JsonProperty("amount")
    private String amount;
    
    @JsonProperty("vatAmount")
    private String vatAmount;
    
    @JsonProperty("amountWithoutVat")
    private String amountWithoutVat;
    
    @JsonProperty("currency")
    private String currency;
    
    @JsonProperty("displayAmount")
    private List<LocalizedString> displayAmount;
    
    @JsonProperty("ext")
    private Map<String, Object> ext;
}
