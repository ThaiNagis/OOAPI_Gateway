package main_gateway.main_gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Gateway Configuration
 * Cấu hình bổ sung cho Spring Cloud Gateway
 */
@Configuration
public class GatewayConfig {

    /**
     * Custom Route Locator (nếu cần thêm routes programmatically)
     * Hiện tại sử dụng configuration từ application.yml
     */
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // Có thể thêm custom routes tại đây nếu cần
                .build();
    }
}
