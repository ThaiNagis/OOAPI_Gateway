package ctu.edu.vn.academic_sessions_gateway.dto.ooapi;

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