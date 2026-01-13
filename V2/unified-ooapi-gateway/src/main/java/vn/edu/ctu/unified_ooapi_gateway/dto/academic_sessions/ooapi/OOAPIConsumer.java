package vn.edu.ctu.unified_ooapi_gateway.dto.academic_sessions.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OOAPIConsumer {
    private String consumerKey;
    private String additional;
    private String attributes;
}
