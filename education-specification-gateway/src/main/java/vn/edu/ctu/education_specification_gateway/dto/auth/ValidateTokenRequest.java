package vn.edu.ctu.education_specification_gateway.dto.auth;

import lombok.Data;

/**
 * Validate Token Request DTO
 */
@Data
public class ValidateTokenRequest {
    private String token;
}
