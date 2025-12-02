package vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.ooapi;

import java.util.List;
import java.util.Map;
 
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OOAPIAccademicSessionResponse {
    private int pageSize;
    private int pageNumber;
    private boolean hasPreviousPage;
    private boolean hasNextPage;
    private int totalPages;
    private List<OOAPIAccademicSession> items;
    private Map<String, Object> ext;

    // public Mono<OOAPIAccademicSessionResponse> academicSessionId(String ooapiId) {
    //     throw new UnsupportedOperationException("Unimplemented method 'academicSessionId'");
    // }
    
}
