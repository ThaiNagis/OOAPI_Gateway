package vn.edu.ctu.unified_ooapi_gateway.dto.person.liferay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayCost {
    private Long id;
    private String externalReferenceCode;
    private Map<String, String> costType;
    private String amounts;
    private String vatAmount;
    private String amountWithoutVat;
    private String currency;
    private String displayAmount;
}
