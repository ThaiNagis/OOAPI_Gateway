package vn.edu.ctu.unified_ooapi_gateway.dto.component.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIPriceInformation {
    private String costType;
    private String amount;
    private String vatAmount;
    private String amountWithoutVat;
    private String currency;
    private List<LocalizedString> displayAmount;
    private Map<String, Object> ext;
}
