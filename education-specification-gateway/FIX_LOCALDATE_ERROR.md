# Fix LocalDate Serialization Error

## Vấn đề
Khi sử dụng `LocalDate` trong DTOs với Spring WebFlux, Jackson không thể deserialize/serialize Java 8 date/time types vì thiếu module `jackson-datatype-jsr310`.

## Lỗi gặp phải
```
Java 8 date/time type `java.time.LocalDate` not supported by default: 
add Module "com.fasterxml.jackson.datatype:jackson-datatype-jsr310" 
to enable handling
```

## Giải pháp

### 1. Thêm Dependency vào pom.xml

```xml
<dependency>
    <groupId>com.fasterxml.jackson.datatype</groupId>
    <artifactId>jackson-datatype-jsr310</artifactId>
</dependency>
```

### 2. Cấu hình Jackson trong application.yml

```yaml
spring:
  jackson:
    serialization:
      write-dates-as-timestamps: false
    deserialization:
      adjust-dates-to-context-time-zone: false
    default-property-inclusion: non_null
```

### 3. Tạo JacksonConfig.java

Tạo file `config/JacksonConfig.java` để cấu hình ObjectMapper:

```java
package vn.edu.ctu.education_specification_gateway.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.codec.ServerCodecConfigurer;
import org.springframework.http.codec.json.Jackson2JsonDecoder;
import org.springframework.http.codec.json.Jackson2JsonEncoder;
import org.springframework.web.reactive.config.WebFluxConfigurer;

@Configuration
public class JacksonConfig implements WebFluxConfigurer {

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        
        // Register JavaTimeModule for Java 8 date/time types
        mapper.registerModule(new JavaTimeModule());
        
        // Disable writing dates as timestamps
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        
        // Ignore unknown properties
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        
        return mapper;
    }

    @Override
    public void configureHttpMessageCodecs(ServerCodecConfigurer configurer) {
        ObjectMapper mapper = objectMapper();
        
        configurer.defaultCodecs().jackson2JsonEncoder(
            new Jackson2JsonEncoder(mapper)
        );
        
        configurer.defaultCodecs().jackson2JsonDecoder(
            new Jackson2JsonDecoder(mapper)
        );
    }
}
```

### 4. Cập nhật WebClientConfig.java

Cập nhật `config/WebClientConfig.java` để WebClient cũng sử dụng ObjectMapper:

```java
package vn.edu.ctu.education_specification_gateway.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.codec.json.Jackson2JsonDecoder;
import org.springframework.http.codec.json.Jackson2JsonEncoder;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    private final ObjectMapper objectMapper;

    public WebClientConfig(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Bean
    public WebClient.Builder webClientBuilder() {
        ExchangeStrategies strategies = ExchangeStrategies.builder()
            .codecs(configurer -> {
                configurer.defaultCodecs().jackson2JsonEncoder(new Jackson2JsonEncoder(objectMapper));
                configurer.defaultCodecs().jackson2JsonDecoder(new Jackson2JsonDecoder(objectMapper));
            })
            .build();

        return WebClient.builder()
            .exchangeStrategies(strategies);
    }
}
```

## Kiểm tra

### 1. Rebuild project
```bash
./mvnw clean install
```

### 2. Restart application
```bash
./mvnw spring-boot:run
```

### 3. Test API
```bash
curl http://localhost:9092/api/education-specifications
```

## Format Date trong OOAPI

Với cấu hình trên, LocalDate sẽ được serialize theo format ISO-8601:
- **LocalDate**: `"2024-01-01"` (yyyy-MM-dd)
- **LocalDateTime**: `"2024-01-01T10:30:00"` (yyyy-MM-dd'T'HH:mm:ss)

Ví dụ output:
```json
{
  "educationSpecificationId": "123e4567",
  "name": "Program Name",
  "validFrom": "2024-01-01",
  "validTo": "2028-12-31"
}
```

## Lưu ý

1. **Không sử dụng timestamps**: `write-dates-as-timestamps: false` đảm bảo dates được format thành string thay vì timestamp number
2. **Timezone**: `adjust-dates-to-context-time-zone: false` giữ nguyên timezone của date
3. **Non-null**: `default-property-inclusion: non_null` loại bỏ các field null khỏi JSON response

## Common Issues

### Issue: Port already in use
```
Web server failed to start. Port 9092 was already in use.
```

**Solution:**
```bash
# Windows
netstat -ano | findstr :9092
taskkill /F /PID <PID>

# Linux/Mac
lsof -i :9092
kill -9 <PID>
```

### Issue: Cannot determine local hostname
```
Cannot determine local hostname
```

**Solution:** Đây chỉ là warning, không ảnh hưởng đến hoạt động của application. Có thể ignore.

## Testing với cURL

### Get all education specifications
```bash
curl http://localhost:9092/api/education-specifications
```

### Get single education specification
```bash
curl http://localhost:9092/api/education-specifications/12345
```

### Expected Response
```json
{
  "pageSize": 10,
  "pageNumber": 1,
  "hasPreviousPage": false,
  "hasNextPage": true,
  "totalPages": 5,
  "items": [
    {
      "educationSpecificationId": "123e4567-e89b-12d3-a456-426614174000",
      "primaryCode": {
        "codeType": "identifier",
        "code": "1001"
      },
      "name": [
        {
          "language": "vi-VN",
          "value": "Công nghệ Hóa học"
        }
      ],
      "validFrom": "2024-01-01",
      "validTo": "2028-12-31"
    }
  ]
}
```

## Tài liệu tham khảo

- [Jackson JSR310 Module](https://github.com/FasterXML/jackson-modules-java8)
- [Spring Boot Jackson Configuration](https://docs.spring.io/spring-boot/docs/current/reference/html/howto.html#howto.spring-mvc.customize-jackson-objectmapper)
- [Spring WebFlux Codecs](https://docs.spring.io/spring-framework/reference/web/webflux/reactive-spring.html#webflux-codecs)
