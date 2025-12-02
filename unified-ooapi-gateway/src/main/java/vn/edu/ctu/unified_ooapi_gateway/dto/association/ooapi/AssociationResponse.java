package vn.edu.ctu.unified_ooapi_gateway.dto.association.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * OOAPI Association Response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AssociationResponse {
    private String associationId;
    private String associationType;
    private String role;
    private String state;
    private String remoteState;
    private List<Consumer> consumers;
    private Map<String, Object> ext;
    private Result result;
    private String person;
    private String offering;
}
