package vn.edu.ctu.unified_ooapi_gateway.dto.program.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * OOAPI Response DTO cho danh sÃ¡ch Offerings
 * Theo chuáº©n OOAPI v5 specification vá»›i phÃ¢n trang
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIOfferingResponse {
    
    /**
     * Sá»‘ lÆ°á»£ng items trÃªn má»—i trang
     */
    private Integer pageSize;
    
    /**
     * Sá»‘ thá»© tá»± trang hiá»‡n táº¡i (báº¯t Ä‘áº§u tá»« 1)
     */
    private Integer pageNumber;
    
    /**
     * CÃ³ trang trÆ°á»›c khÃ´ng
     */
    private Boolean hasPreviousPage;
    
    /**
     * CÃ³ trang tiáº¿p theo khÃ´ng
     */
    private Boolean hasNextPage;
    
    /**
     * Tá»•ng sá»‘ trang
     */
    private Integer totalPages;
    
    /**
     * Danh sÃ¡ch offerings
     */
    private List<OOAPIOffering> items;
    
    /**
     * Extension object cho cÃ¡c thuá»™c tÃ­nh bá»• sung
     */
    private Map<String, Object> ext;
}
