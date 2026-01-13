package vn.edu.ctu.program_gateway.dto.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * OOAPI Response DTO cho danh sách Offerings
 * Theo chuẩn OOAPI v5 specification với phân trang
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIOfferingResponse {
    
    /**
     * Số lượng items trên mỗi trang
     */
    private Integer pageSize;
    
    /**
     * Số thứ tự trang hiện tại (bắt đầu từ 1)
     */
    private Integer pageNumber;
    
    /**
     * Có trang trước không
     */
    private Boolean hasPreviousPage;
    
    /**
     * Có trang tiếp theo không
     */
    private Boolean hasNextPage;
    
    /**
     * Tổng số trang
     */
    private Integer totalPages;
    
    /**
     * Danh sách offerings
     */
    private List<OOAPIOffering> items;
    
    /**
     * Extension object cho các thuộc tính bổ sung
     */
    private Map<String, Object> ext;
}
