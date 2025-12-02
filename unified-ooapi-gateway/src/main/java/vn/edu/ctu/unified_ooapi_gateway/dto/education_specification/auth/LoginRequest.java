package vn.edu.ctu.unified_ooapi_gateway.dto.education_specification.auth;

import lombok.Data;

/**
 * Login Request DTO
 */
@Data
public class LoginRequest {
    private String username;
    private String password;
}
