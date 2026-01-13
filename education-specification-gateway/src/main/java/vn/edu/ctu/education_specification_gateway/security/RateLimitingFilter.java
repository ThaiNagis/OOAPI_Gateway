package vn.edu.ctu.education_specification_gateway.security;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Rate Limiting Filter - Giới hạn số lượng requests theo IP/User
 */
@Slf4j
@Component
public class RateLimitingFilter implements Filter {

    private final Map<String, Bucket> cache = new ConcurrentHashMap<>();

    // Cấu hình: 100 requests/phút mỗi IP
    private static final int CAPACITY = 100;
    private static final int REFILL_TOKENS = 100;
    private static final Duration REFILL_DURATION = Duration.ofMinutes(1);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Lấy key để rate limit (IP hoặc username)
        String key = resolveKey(httpRequest);

        // Lấy hoặc tạo bucket cho key này
        Bucket bucket = cache.computeIfAbsent(key, k -> createNewBucket());

        // Thử consume 1 token
        if (bucket.tryConsume(1)) {
            // Cho phép request đi tiếp
            chain.doFilter(request, response);
        } else {
            // Rate limit exceeded
            log.warn("Rate limit exceeded for key: {}", key);
            httpResponse.setStatus(429); // Too Many Requests
            httpResponse.setContentType("application/json");
            httpResponse.getWriter().write("{\"error\":\"Too many requests. Please try again later.\"}");
        }
    }

    /**
     * Tạo bucket mới với cấu hình rate limit
     */
    private Bucket createNewBucket() {
        Bandwidth limit = Bandwidth.builder()
                .capacity(CAPACITY)
                .refillIntervally(REFILL_TOKENS, REFILL_DURATION)
                .build();
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    /**
     * Resolve key để rate limit (ưu tiên username, fallback về IP)
     */
    private String resolveKey(HttpServletRequest request) {
        // Nếu đã authenticated, dùng username
        if (request.getUserPrincipal() != null) {
            return request.getUserPrincipal().getName();
        }
        
        // Nếu chưa authenticated, dùng IP
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
