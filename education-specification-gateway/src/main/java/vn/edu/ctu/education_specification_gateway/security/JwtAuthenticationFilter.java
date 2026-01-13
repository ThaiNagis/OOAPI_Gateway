package vn.edu.ctu.education_specification_gateway.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * JWT Authentication Filter - Xác thực JWT token cho mỗi request
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(@org.springframework.lang.NonNull HttpServletRequest request,
                                    @org.springframework.lang.NonNull HttpServletResponse response,
                                    @org.springframework.lang.NonNull FilterChain filterChain) throws ServletException, IOException {
        
        String requestPath = request.getRequestURI();
        log.debug("Processing request: {} {}", request.getMethod(), requestPath);
        
        // Lấy JWT token từ header
        final String authHeader = request.getHeader("Authorization");
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.debug("No Bearer token found for: {}", requestPath);
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // Extract token
            final String jwt = authHeader.substring(7);
            log.debug("Token extracted, length: {}", jwt.length());
            
            final String username = jwtService.extractUsername(jwt);
            final String role = jwtService.extractRole(jwt);
            log.debug("Extracted username: {}, role: {}", username, role);

            // Nếu username tồn tại và chưa được authenticate
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                
                // Validate token
                if (jwtService.validateToken(jwt)) {
                    // Tạo authentication token
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            username,
                            null,
                            Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role))
                    );
                    
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    
                    // Set vào SecurityContext
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    
                    log.info("✓ JWT authenticated: user={}, role=ROLE_{}, path={}", username, role, requestPath);
                } else {
                    log.warn("✗ JWT validation failed for user: {}", username);
                }
            } else {
                log.debug("Username is null or already authenticated");
            }
        } catch (Exception e) {
            log.error("✗ JWT validation error: {} for path: {}", e.getMessage(), requestPath, e);
        }

        filterChain.doFilter(request, response);
    }
}
