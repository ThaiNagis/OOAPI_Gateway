package vn.edu.ctu.education_specification_gateway.dto.auth;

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
