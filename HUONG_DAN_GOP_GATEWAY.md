# 🔄 HƯỚNG DẪN GỘP NHIỀU GATEWAY THÀNH MỘT UNIFIED GATEWAY

## 📋 **Tổng quan**

Chuyển đổi từ **13 gateway độc lập** chạy trên các port khác nhau thành **1 gateway thống nhất** (`unified-ooapi-gateway`) chạy trên port **8888**.

### **Trước khi gộp:**
```
academic-sessions-gateway/    → port 8081
association-gateway/          → port 8082
buildings-gateway/            → port 8083
component-gateway/            → port 8084
courses-gateway/              → port 8085
education-specification-gateway/ → port 8086
group-gateway/                → port 8087
news-gateway/                 → port 8088
offering-gateway/             → port 8089
organizations-gateway/        → port 8090
person-gateway/               → port 8091
program-gateway/              → port 8092
rooms-gateway/                → port 8093
```

### **Sau khi gộp:**
```
unified-ooapi-gateway/        → port 8888 (tất cả endpoints)
```

---

## 🛠️ **Các bước thực hiện**

### **Bước 1: Tạo Project Spring Boot mới**

#### **1.1. Tạo Maven Project**

```xml
<!-- pom.xml -->
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.5.7</version>
    </parent>
    
    <groupId>vn.edu.ctu</groupId>
    <artifactId>unified-ooapi-gateway</artifactId>
    <version>1.0.0</version>
    <name>Unified OOAPI Gateway</name>
    
    <properties>
        <java.version>21</java.version>
    </properties>
    
    <dependencies>
        <!-- Spring Boot WebFlux (Reactive) -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webflux</artifactId>
        </dependency>
        
        <!-- Lombok -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
        </dependency>
        
        <!-- Jackson for JSON -->
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
        </dependency>
        
        <!-- Actuator for monitoring -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
    </dependencies>
</project>
```

#### **1.2. Cấu trúc thư mục**

```
unified-ooapi-gateway/
├── src/
│   └── main/
│       ├── java/
│       │   └── vn/edu/ctu/unified_ooapi_gateway/
│       │       ├── controller/          ← Controllers từ các gateway
│       │       │   ├── academic_sessions/
│       │       │   ├── association/
│       │       │   ├── buildings/
│       │       │   ├── courses/
│       │       │   ├── ...
│       │       ├── service/             ← Services từ các gateway
│       │       │   ├── academic_sessions/
│       │       │   ├── courses/
│       │       │   ├── ...
│       │       ├── dto/                 ← DTOs từ các gateway
│       │       │   ├── academic_sessions/
│       │       │   ├── courses/
│       │       │   ├── ...
│       │       ├── config/              ← Configuration classes
│       │       ├── exception/           ← Exception handlers
│       │       └── UnifiedOoapiGatewayApplication.java
│       └── resources/
│           └── application.yml          ← Cấu hình chung
└── pom.xml
```

---

### **Bước 2: Copy code từ các gateway vào Unified Gateway**

#### **2.1. Copy Controllers**

Từ mỗi gateway, copy **Controller classes** vào thư mục tương ứng:

**Ví dụ: Academic Sessions Gateway**
```
academic-sessions-gateway/src/main/java/.../controller/
  └── AcademicSessionsController.java

→ Copy to →

unified-ooapi-gateway/src/main/java/.../controller/academic_sessions/
  └── AcademicSessionsController.java
```

**Controller giữ nguyên @RequestMapping:**
```java
@RestController
@RequestMapping("/api/ooapi/academic-sessions")  // Không đổi
public class AcademicSessionsController {
    // ... code
}
```

#### **2.2. Copy Services**

Copy tất cả **Service classes** vào thư mục tương ứng:

```
courses-gateway/src/main/java/.../service/
  ├── CourseTransformService.java
  ├── ComponentTransformService.java
  └── LiferayApiService.java

→ Copy to →

unified-ooapi-gateway/src/main/java/.../service/courses/
  ├── CourseTransformService.java
  ├── ComponentTransformService.java
  └── LiferayApiService.java
```

#### **2.3. Copy DTOs**

Copy tất cả **DTO classes** (Request/Response models):

```
courses-gateway/src/main/java/.../dto/
  ├── ooapi/
  │   ├── OOAPICourse.java
  │   ├── OOAPICourseResponse.java
  │   └── ...
  └── liferay/
      ├── LiferayCourse.java
      └── ...

→ Copy to →

unified-ooapi-gateway/src/main/java/.../dto/courses/
  ├── ooapi/
  └── liferay/
```

#### **2.4. Copy Configuration**

Copy các **Config classes** vào folder `config/`:

```java
// WebClientConfig.java
@Configuration
public class WebClientConfig {
    @Bean
    public WebClient webClient() {
        return WebClient.builder()
            .baseUrl("http://localhost:8080")
            .defaultHeader("Authorization", "Basic " + 
                Base64.getEncoder().encodeToString("test@liferay.com:123".getBytes()))
            .build();
    }
}
```

---

### **Bước 3: Cấu hình application.yml**

Tạo file cấu hình chung cho tất cả modules:

```yaml
server:
  port: 8888  # Port chung cho unified gateway

spring:
  application:
    name: unified-ooapi-gateway

# Liferay Backend Configuration
liferay:
  base-url: http://localhost:8080
  auth:
    username: test@liferay.com
    password: 123
  
  # API Endpoints cho từng module
  api:
    academic-sessions: /o/c/academicsessions
    associations: /o/c/associations
    buildings: /o/c/buildings
    addresses: /o/c/addresses
    geolocations: /o/c/geoLocations
    components: /o/c/components
    courses: /o/c/courses
    education-specifications: /o/c/educationspecifications
    groups: /o/c/groups
    news-feeds: /o/c/newsfeeds
    news-items: /o/c/newsitems
    offerings: /o/c/offerings
    organizations: /o/c/organizations
    persons: /o/c/persons
    programs: /o/c/programs
    rooms: /o/c/rooms

# Logging
logging:
  level:
    root: INFO
    vn.edu.ctu.unified_ooapi_gateway: DEBUG

# Actuator
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,mappings
```

---

### **Bước 4: Điều chỉnh package names và imports**

#### **4.1. Thay đổi package declarations**

**Trước (trong gateway riêng):**
```java
package vn.edu.ctu.courses_gateway.controller;
```

**Sau (trong unified gateway):**
```java
package vn.edu.ctu.unified_ooapi_gateway.controller.courses;
```

#### **4.2. Update imports**

Sử dụng Find & Replace trong IDE:

```
Find:    vn.edu.ctu.courses_gateway
Replace: vn.edu.ctu.unified_ooapi_gateway
```

Làm tương tự cho tất cả các gateway modules.

---

### **Bước 5: Giải quyết xung đột tên class**

Nếu nhiều gateway có class trùng tên (ví dụ: `LiferayApiService`):

#### **Giải pháp 1: Rename classes**
```java
// courses/LiferayApiService.java → CourseLiferayApiService.java
public class CourseLiferayApiService { }

// buildings/LiferayApiService.java → BuildingLiferayApiService.java
public class BuildingLiferayApiService { }
```

#### **Giải pháp 2: Sử dụng package-specific imports**
```java
import vn.edu.ctu.unified_ooapi_gateway.service.courses.LiferayApiService;
// hoặc
import vn.edu.ctu.unified_ooapi_gateway.service.buildings.LiferayApiService;
```

#### **Giải pháp 3: Component naming (đã dùng)**
```java
@Service("courseLiferayApiService")
public class LiferayApiService { }

@Service("buildingLiferayApiService") 
public class LiferayApiService { }
```

---

### **Bước 6: Tạo Main Application Class**

```java
package vn.edu.ctu.unified_ooapi_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class UnifiedOoapiGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(UnifiedOoapiGatewayApplication.class, args);
    }
}
```

---

### **Bước 7: Build và Run**

#### **7.1. Build project**
```powershell
cd unified-ooapi-gateway
mvn clean package -DskipTests
```

#### **7.2. Run application**
```powershell
java -jar target/unified-ooapi-gateway-1.0.0.jar
```

#### **7.3. Verify endpoints**
```powershell
# Academic Sessions
curl http://localhost:8888/api/ooapi/academic-sessions

# Courses
curl http://localhost:8888/api/ooapi/courses

# Buildings
curl http://localhost:8888/api/ooapi/buildings

# Programs
curl http://localhost:8888/api/ooapi/programs
```

---

## 🎯 **Kết quả**

### **URL Mapping**

| Module | Old URL | New URL (Unified) |
|--------|---------|-------------------|
| Academic Sessions | `http://localhost:8081/api/ooapi/academic-sessions` | `http://localhost:8888/api/ooapi/academic-sessions` |
| Courses | `http://localhost:8085/api/ooapi/courses` | `http://localhost:8888/api/ooapi/courses` |
| Buildings | `http://localhost:8083/api/ooapi/buildings` | `http://localhost:8888/api/ooapi/buildings` |
| Programs | `http://localhost:8092/api/ooapi/programs` | `http://localhost:8888/api/ooapi/programs` |

### **Lợi ích**

✅ **Single Port** - Chỉ cần mở 1 port thay vì 13 ports  
✅ **Centralized Configuration** - Cấu hình tập trung trong 1 file  
✅ **Easy Deployment** - Deploy 1 JAR thay vì 13 JARs  
✅ **Unified Monitoring** - Actuator endpoints ở 1 nơi  
✅ **Simplified Client** - Client chỉ cần gọi 1 server  
✅ **Less Memory** - 1 JVM thay vì 13 JVMs  

---

## 📊 **Endpoints trong Unified Gateway**

```
GET /api/ooapi/academic-sessions
GET /api/ooapi/academic-sessions/{id}

GET /api/ooapi/associations
POST /api/ooapi/associations

GET /api/ooapi/buildings
GET /api/ooapi/buildings/{id}
GET /api/ooapi/buildings/{id}/rooms

GET /api/ooapi/courses
GET /api/ooapi/courses/{id}
GET /api/ooapi/courses/{id}/components
GET /api/ooapi/courses/{id}/offerings

GET /api/ooapi/programs
GET /api/ooapi/programs/{id}
GET /api/ooapi/programs/{id}/courses

... (70+ endpoints total)
```

---

## 🔧 **Troubleshooting**

### **Lỗi: Port already in use**
```powershell
# Tìm và kill process đang dùng port 8888
Get-Process -Name java | Stop-Process -Force
```

### **Lỗi: Cannot find symbol**
- Kiểm tra lại imports
- Verify package names đã được update

### **Lỗi: Bean conflicts**
- Sử dụng `@Qualifier` hoặc rename beans
- Hoặc dùng component naming: `@Service("specificName")`

### **Lỗi: 404 Not Found**
- Kiểm tra `@RequestMapping` paths
- Verify controller có `@RestController` annotation

---

## 📝 **Checklist**

- [ ] Tạo project Spring Boot mới
- [ ] Copy tất cả Controllers vào thư mục tương ứng
- [ ] Copy tất cả Services
- [ ] Copy tất cả DTOs
- [ ] Copy Configuration classes
- [ ] Update package declarations
- [ ] Update imports
- [ ] Giải quyết xung đột tên class
- [ ] Tạo application.yml với cấu hình chung
- [ ] Tạo Main Application class
- [ ] Build project (mvn clean package)
- [ ] Test từng endpoint
- [ ] Verify tất cả modules hoạt động

---

## 🚀 **Next Steps**

1. **Add Docker support** - Containerize unified gateway
2. **Add API Gateway features** - Rate limiting, authentication
3. **Add monitoring** - Prometheus, Grafana
4. **Add documentation** - Swagger/OpenAPI specs
5. **Add CI/CD** - Automated build and deployment

---

**Tác giả:** CTU Team  
**Phiên bản:** 1.0.0  
**Ngày cập nhật:** 02/12/2025
