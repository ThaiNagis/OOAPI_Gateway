package vn.edu.ctu.unified_ooapi_gateway.dto.offering.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PriceInformation {
    private String costType;
    private String amount;
    private String vatAmount;
    private String amountWithoutVat;
    private String currency;
    private List<LocalizedString> displayAmount;
    private Map<String, Object> ext;
}
