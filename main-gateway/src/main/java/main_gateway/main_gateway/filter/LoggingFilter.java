package main_gateway.main_gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Instant;

/**
 * Global Logging Filter
 * Log tất cả các requests đi qua gateway
 */
@Component
public class LoggingFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(LoggingFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        String method = exchange.getRequest().getMethod().toString();
        String queryParams = exchange.getRequest().getURI().getQuery();
        
        long startTime = Instant.now().toEpochMilli();
        
        log.info("🌐 Incoming request: {} {} {}", 
                method, 
                path, 
                queryParams != null ? "?" + queryParams : "");
        
        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            long endTime = Instant.now().toEpochMilli();
            long duration = endTime - startTime;
            int statusCode = exchange.getResponse().getStatusCode() != null 
                    ? exchange.getResponse().getStatusCode().value() 
                    : 0;
            
            log.info("✅ Response: {} {} - Status: {} - Duration: {}ms", 
                    method, 
                    path, 
                    statusCode, 
                    duration);
        }));
    }

    @Override
    public int getOrder() {
        return -1; // Highest priority
    }
}
