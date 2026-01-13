package vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.auth;

import lombok.Builder;
import lombok.Data;

/**
 * Validate Token Response DTO
 */
@Data
@Builder
public class ValidateTokenResponse {
    private Boolean valid;
    private String username;
    private String role;
}
