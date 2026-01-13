package vn.edu.ctu.education_specification_gateway.security;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Security Configuration - Cấu hình bảo mật cho Gateway
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final RateLimitingFilter rateLimitingFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF (vì dùng JWT)
                .csrf(AbstractHttpConfigurer::disable)
                
                // Cấu hình authorization
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints - không cần authentication
                        .requestMatchers(
                                "/auth/**",                          // Login, register, validate
                                "/api/ooapi/**",                     // OOAPI endpoints (public)
                                "/error",                            // Error page
                                "/actuator/health",                  // Health check
                                "/actuator/info"                     // Info
                        ).permitAll()
                        
                        // Actuator endpoints - chỉ ADMIN
                        .requestMatchers("/actuator/**").hasRole("ADMIN")
                        
                        // Admin API endpoints - chỉ ADMIN
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        
                        // Gateway API endpoints - cần authentication (USER hoặc ADMIN)
                        .requestMatchers("/api/**").hasAnyRole("USER", "ADMIN")
                        
                        // Tất cả requests khác - authenticated
                        .anyRequest().authenticated()
                )
                
                // Stateless session (không dùng session)
                .sessionManagement(session -> 
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                
                // Thêm JWT filter trước UsernamePasswordAuthenticationFilter
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    /**
     * Register Rate Limiting Filter - Chạy SAU security filters
     */
    @Bean
    public FilterRegistrationBean<RateLimitingFilter> rateLimitingFilterRegistration() {
        FilterRegistrationBean<RateLimitingFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(rateLimitingFilter);
        registration.addUrlPatterns("/*");
        registration.setOrder(Integer.MAX_VALUE); // Lowest priority - chạy sau tất cả filters khác
        return registration;
    }
}
