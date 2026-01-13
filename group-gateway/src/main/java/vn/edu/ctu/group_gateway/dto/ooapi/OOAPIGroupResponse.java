package vn.edu.ctu.group_gateway.dto.ooapi;

import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class OOAPIGroupResponse {
    private Integer pageSize;
    private Integer pageNumber;
    private Boolean hasPreviousPage;
    private Boolean hasNextPage;
    private Integer totalPages;
    private List<OOAPIGroup> items;
    private Map<String, Object> ext;
}