package vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.auth;

import lombok.Data;

/**
 * Validate Token Request DTO
 */
@Data
public class ValidateTokenRequest {
    private String token;
}
