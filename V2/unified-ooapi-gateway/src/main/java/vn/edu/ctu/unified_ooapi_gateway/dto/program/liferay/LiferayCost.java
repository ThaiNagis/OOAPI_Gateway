package vn.edu.ctu.unified_ooapi_gateway.dto.program.liferay;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * DTO cho Cost (Price Information) tá»« Liferay
 * Response tá»«: /o/c/offerings/{offeringId}/priceInformation
 */
@Data
public class LiferayCost {
    private Long id;
    
    @JsonProperty("externalReferenceCode")
    private String externalReferenceCode;
    
    @JsonProperty("costType")
    private Map<String, String> costType;
    
    private String amounts;
    
    @JsonProperty("vatAmount")
    private String vatAmount;
    
    @JsonProperty("amountWithoutVat")
    private String amountWithoutVat;
    
    private String currency;
    
    @JsonProperty("displayAmount")
    private String displayAmount;
    
    @JsonProperty("r_priceInformation_c_offeringId")
    private Long rPriceInformationCOfferingId;
    
    @JsonProperty("r_priceInformation_c_offeringERC")
    private String rPriceInformationCOfferingERC;
    
    @JsonProperty("priceInformationERC")
    private String priceInformationERC;
    
    @JsonProperty("dateCreated")
    private String dateCreated;
    
    @JsonProperty("dateModified")
    private String dateModified;
    
    @JsonProperty("status")
    private Map<String, Object> status;
    
    @JsonProperty("creator")
    private Map<String, Object> creator;
    
    private List<Object> keywords;
    
    @JsonProperty("taxonomyCategoryBriefs")
    private List<Object> taxonomyCategoryBriefs;
    
    @JsonProperty("actions")
    private Map<String, Object> actions;
}
