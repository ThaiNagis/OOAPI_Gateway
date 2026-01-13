package vn.edu.ctu.education_specification_gateway.dto.auth;

import lombok.Data;

/**
 * Login Request DTO
 */
@Data
public class LoginRequest {
    private String username;
    private String password;
}
