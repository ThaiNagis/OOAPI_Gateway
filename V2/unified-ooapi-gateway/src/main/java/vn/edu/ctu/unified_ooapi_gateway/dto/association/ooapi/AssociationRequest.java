package vn.edu.ctu.unified_ooapi_gateway.dto.association.ooapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Request DTO for creating an association via OOAPI
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AssociationRequest {
    private String associationId;
    private String associationType;
    private String role;
    private String state;
    private String remoteState;
    private Map<String, Object> ext;
    private Result result;
    private String person;
    private String offering;
}