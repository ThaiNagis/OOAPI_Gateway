package vn.edu.ctu.unified_ooapi_gateway.dto.offering.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Association {
    private String associationId;
    private String associationType;
    private String role;
    private String state;
    private String remoteState;
    private List<Consumer> consumers;
    private Map<String, Object> ext;
    private Result result;
    private Person person;
}
