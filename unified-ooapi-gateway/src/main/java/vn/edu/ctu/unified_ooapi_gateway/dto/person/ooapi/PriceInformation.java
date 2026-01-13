package vn.edu.ctu.unified_ooapi_gateway.dto.person.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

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
}
