package vn.edu.ctu.program_gateway.dto.ooapi;

import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class OOAPIProgramResponse {
    private Integer pageSize;
    private Integer pageNumber;
    private Boolean hasPreviousPage;
    private Boolean hasNextPage;
    private Integer totalPages;
    private List<OOAPIProgram> items;
    private Map<String, Object> ext;
}