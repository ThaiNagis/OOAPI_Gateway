package vn.edu.ctu.education_specification_gateway.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.edu.ctu.education_specification_gateway.dto.auth.LoginRequest;
import vn.edu.ctu.education_specification_gateway.dto.auth.LoginResponse;
import vn.edu.ctu.education_specification_gateway.security.JwtService;

import java.util.HashMap;
import java.util.Map;

/**
 * Authentication Controller - Xử lý login và authentication
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final JwtService jwtService;

    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    // Demo users - Trong thực tế nên dùng database
    private static final Map<String, UserCredentials> DEMO_USERS = new HashMap<>();

    static {
        // Admin user
        DEMO_USERS.put("admin", new UserCredentials(
                "admin",
                "$2a$10$8ZqN0Z7J5K5Z5Z5Z5Z5Z5O8ZqN0Z7J5K5Z5Z5Z5Z5O8ZqN0Z7J5K5", // password: admin123
                "ADMIN"
        ));
        
        // Regular user
        DEMO_USERS.put("user", new UserCredentials(
                "user",
                "$2a$10$8ZqN0Z7J5K5Z5Z5Z5Z5Z5O8ZqN0Z7J5K5Z5Z5Z5Z5O8ZqN0Z7J5K5", // password: user123
                "USER"
        ));
    }

    /**
     * Login endpoint - Trả về JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        log.info("Login attempt for user: {}", request.getUsername());

        // Validate username
        if (!DEMO_USERS.containsKey(request.getUsername())) {
            log.warn("User not found: {}", request.getUsername());
            return ResponseEntity.status(401).body(Map.of("error", "Invalid username or password"));
        }

        UserCredentials user = DEMO_USERS.get(request.getUsername());

        // Validate password (trong demo này chấp nhận mọi password)
        // Trong thực tế: passwordEncoder.matches(request.getPassword(), user.password)
        if (!isValidPassword(request.getPassword(), request.getUsername())) {
            log.warn("Invalid password for user: {}", request.getUsername());
            return ResponseEntity.status(401).body(Map.of("error", "Invalid username or password"));
        }

        // Generate JWT token
        String token = jwtService.generateToken(user.username, user.role);

        log.info("Login successful for user: {} with role: {}", user.username, user.role);

        return ResponseEntity.ok(LoginResponse.builder()
                .success(true)
                .message("Login successful")
                .token(token)
                .username(user.username)
                .role(user.role)
                .expiresIn(jwtExpiration)
                .build());
    }

    /**
     * Validate token endpoint
     */
    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body(Map.of("valid", false, "error", "Missing or invalid token"));
            }

            String token = authHeader.substring(7);
            boolean isValid = jwtService.validateToken(token);

            if (isValid) {
                String username = jwtService.extractUsername(token);
                String role = jwtService.extractRole(token);
                
                return ResponseEntity.ok(Map.of(
                        "valid", true,
                        "username", username,
                        "role", role
                ));
            } else {
                return ResponseEntity.status(401).body(Map.of("valid", false, "error", "Invalid or expired token"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("valid", false, "error", e.getMessage()));
        }
    }

    /**
     * Get current user info
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String username = jwtService.extractUsername(token);
            String role = jwtService.extractRole(token);

            return ResponseEntity.ok(Map.of(
                    "username", username,
                    "role", role
            ));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid token"));
        }
    }

    /**
     * Demo password validation (đơn giản hóa)
     */
    private boolean isValidPassword(String password, String username) {
        // Demo: admin/admin123 hoặc user/user123
        if (username.equals("admin") && password.equals("admin123")) return true;
        if (username.equals("user") && password.equals("user123")) return true;
        return false;
    }

    /**
     * Inner class để lưu user credentials
     */
    private static class UserCredentials {
        String username;
        String password;
        String role;

        UserCredentials(String username, String password, String role) {
            this.username = username;
            this.password = password;
            this.role = role;
        }
    }
}
