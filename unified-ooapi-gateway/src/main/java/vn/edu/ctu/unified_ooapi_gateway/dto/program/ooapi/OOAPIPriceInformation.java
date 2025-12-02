package vn.edu.ctu.unified_ooapi_gateway.dto.program.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * OOAPI DTO cho Price Information (Cost)
 * Theo chuẩn OOAPI v5 specification
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIPriceInformation {
    
    /**
     * Type of costs (e.g., "total costs", "tuition fee", "material fee")
     */
    private String costType;
    
    /**
     * The amount as number (without currency symbol)
     */
    private String amount;
    
    /**
     * The VAT amount as number
     */
    private String vatAmount;
    
    /**
     * The amount without VAT as number
     */
    private String amountWithoutVat;
    
    /**
     * The currency code (ISO 4217)
     */
    private String currency;
    
    /**
     * The amount formatted for display in different languages
     */
    private List<LocalizedString> displayAmount;
    
    /**
     * Extension object for additional properties
     */
    private Object ext;
}
