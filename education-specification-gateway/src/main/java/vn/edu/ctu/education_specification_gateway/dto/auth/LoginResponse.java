package vn.edu.ctu.education_specification_gateway.dto.auth;

import lombok.Builder;
import lombok.Data;

/**
 * Login Response DTO
 */
@Data
@Builder
public class LoginResponse {
    private Boolean success;
    private String message;
    private String token;
    private String username;
    private String role;
    private Long expiresIn; // milliseconds
}
