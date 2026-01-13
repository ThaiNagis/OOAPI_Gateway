package vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.ooapi;

import java.util.Map;
import lombok.Builder;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonInclude;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.ALWAYS)    
public class OOAPISingleAccademicSessionResponse {
    private OOAPIAccademicSession accademicSession;
    private Map<String, Object> ext;
}