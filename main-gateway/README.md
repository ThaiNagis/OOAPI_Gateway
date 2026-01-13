# Main OOAPI Gateway

Gateway tổng hợp cho các OOAPI microservices, cung cấp điểm truy cập duy nhất cho tất cả các services.

## 📋 Tổng quan

Main Gateway hoạt động như một reverse proxy, điều hướng các requests đến các backend services phù hợp:

- **Component Gateway** (port 9097) - Quản lý Components
- **Courses Gateway** (port 9096) - Quản lý Courses  
- **Program Gateway** (port 9102) - Quản lý Programs
- **Academic Sessions Gateway** (port 9010) - Quản lý Academic Sessions
- **Buildings Gateway** (port 9090) - Quản lý Buildings
- **Education Specification Gateway** (port 9092) - Quản lý Education Specifications
- **Group Gateway** (port 9098) - Quản lý Groups
- **News Gateway** (port 9093) - Quản lý News Feeds và News Items
- **Offering Gateway** (port 9099) - Quản lý Offerings
- **Organization Gateway** (port 9100) - Quản lý Organizations
- **Person Gateway** (port 9103) - Quản lý Persons
- **Room Gateway** (port 9091) - Quản lý Rooms

## 🚀 Cấu hình

### Ports
- **Main Gateway**: 8888
- **Component Gateway**: 9097
- **Courses Gateway**: 9096
- **Program Gateway**: 9102
- **Academic Sessions Gateway**: 9010
- **Buildings Gateway**: 9090
- **Education Specification Gateway**: 9092
- **Group Gateway**: 9098
- **News Gateway**: 9093
- **Offering Gateway**: 9099
- **Organization Gateway**: 9100
- **Person Gateway**: 9103
- **Room Gateway**: 9091

### Yêu cầu
- Java 21
- Spring Boot 3.2.0
- Spring Cloud Gateway

## 📡 Endpoints

### Gateway Information Endpoints

```bash
# Thông tin tổng quan về gateway
GET http://localhost:8888/gateway/info

# Danh sách tất cả routes
GET http://localhost:8888/gateway/routes

# Health check
GET http://localhost:8888/gateway/health

# Danh sách endpoints OOAPI
GET http://localhost:8888/gateway/endpoints
```

### OOAPI Components Endpoints

```bash
# Lấy component theo ID hoặc ERC
GET http://localhost:8888/api/ooapi/components/{componentId}

# Lấy offerings của component
GET http://localhost:8888/api/ooapi/components/{componentId}/offerings
```

### OOAPI Courses Endpoints

```bash
# Lấy danh sách courses
GET http://localhost:8888/api/ooapi/courses

# Lấy course theo ID hoặc ERC
GET http://localhost:8888/api/ooapi/courses/{courseId}

# Lấy components của course
GET http://localhost:8888/api/ooapi/courses/{courseId}/components

# Lấy offerings của course
GET http://localhost:8888/api/ooapi/courses/{courseId}/offerings
```

### OOAPI Programs Endpoints

```bash
# Lấy danh sách programs
GET http://localhost:8888/api/ooapi/programs

# Lấy program theo ID hoặc ERC
GET http://localhost:8888/api/ooapi/programs/{programId}

# Lấy nested programs
GET http://localhost:8888/api/ooapi/programs/{programId}/programs

# Lấy courses của program
GET http://localhost:8888/api/ooapi/programs/{programId}/courses

# Lấy offerings của program
GET http://localhost:8888/api/ooapi/programs/{programId}/offerings
```

### OOAPI Academic Sessions Endpoints

```bash
# Lấy danh sách academic sessions
GET http://localhost:8888/api/ooapi/academic-sessions

# Lấy academic session theo ID hoặc ERC
GET http://localhost:8888/api/ooapi/academic-sessions/{academicSessionId}

# Lấy offerings của academic session
GET http://localhost:8888/api/ooapi/academic-sessions/{academicSessionId}/offerings
```

### OOAPI Buildings Endpoints

```bash
# Lấy danh sách buildings
GET http://localhost:8888/api/ooapi/buildings

# Lấy building theo ID hoặc ERC
GET http://localhost:8888/api/ooapi/buildings/{buildingId}

# Lấy rooms của building
GET http://localhost:8888/api/ooapi/buildings/{buildingId}/rooms
```

### OOAPI Education Specifications Endpoints

```bash
# Lấy danh sách education specifications
GET http://localhost:8888/api/ooapi/educationspecifications

# Lấy education specification theo ID
GET http://localhost:8888/api/ooapi/educationspecifications/{id}

# Lấy education specification theo ERC
GET http://localhost:8888/api/ooapi/education-specifications/{educationSpecificationId}

# Lấy nested education specifications
GET http://localhost:8888/api/ooapi/education-specifications/{educationSpecificationId}/education-specifications

# Lấy courses của education specification
GET http://localhost:8888/api/ooapi/education-specifications/{educationSpecificationId}/courses

# Lấy programs của education specification
GET http://localhost:8888/api/ooapi/education-specifications/{educationSpecificationId}/programs
```

### OOAPI Groups Endpoints

```bash
# Lấy danh sách groups
GET http://localhost:8888/api/ooapi/groups

# Lấy group theo ID hoặc ERC
GET http://localhost:8888/api/ooapi/groups/{groupId}

# Lấy persons của group
GET http://localhost:8888/api/ooapi/groups/{groupId}/persons
```

### OOAPI News Feeds Endpoints

```bash
# Lấy danh sách news feeds
GET http://localhost:8888/api/ooapi/news-feeds

# Lấy news feed theo ID hoặc ERC
GET http://localhost:8888/api/ooapi/news-feeds/{newsFeedId}

# Lấy news items của news feed
GET http://localhost:8888/api/ooapi/news-feeds/{newsFeedId}/news-items

# Lấy news item theo ID hoặc ERC
GET http://localhost:8888/api/ooapi/news-items/{newsItemId}
```

### OOAPI Offerings Endpoints

```bash
# Lấy offering theo ID hoặc ERC
GET http://localhost:8888/api/ooapi/offerings/{offeringId}

# Lấy groups của offering
GET http://localhost:8888/api/ooapi/offerings/{offeringId}/groups

# Lấy associations của offering
GET http://localhost:8888/api/ooapi/offerings/{offeringId}/associations
```

### OOAPI Organizations Endpoints

```bash
# Lấy danh sách organizations
GET http://localhost:8888/api/ooapi/organizations

# Lấy organization theo ID hoặc ERC
GET http://localhost:8888/api/ooapi/organizations/{organizationId}

# Lấy programs của organization
GET http://localhost:8888/api/ooapi/organizations/{organizationId}/programs

# Lấy courses của organization
GET http://localhost:8888/api/ooapi/organizations/{organizationId}/courses

# Lấy components của organization
GET http://localhost:8888/api/ooapi/organizations/{organizationId}/components

# Lấy offerings của organization
GET http://localhost:8888/api/ooapi/organizations/{organizationId}/offerings

# Lấy groups của organization
GET http://localhost:8888/api/ooapi/organizations/{organizationId}/groups

# Lấy education specifications của organization
GET http://localhost:8888/api/ooapi/organizations/{organizationId}/education-specifications
```

### OOAPI Persons Endpoints

```bash
# Lấy danh sách persons
GET http://localhost:8888/api/ooapi/persons

# Tạo mới person
POST http://localhost:8888/api/ooapi/persons

# Lấy person theo ID hoặc ERC
GET http://localhost:8888/api/ooapi/persons/{personId}

# Lấy associations của person
GET http://localhost:8888/api/ooapi/persons/{personId}/associations

# Lấy groups của person
GET http://localhost:8888/api/ooapi/persons/{personId}/groups
```

### OOAPI Rooms Endpoints

```bash
# Lấy danh sách rooms
GET http://localhost:8888/api/ooapi/rooms

# Lấy room theo ID hoặc ERC
GET http://localhost:8888/api/ooapi/rooms/{roomId}
```

## 🔧 Cách chạy

### 1. Build project
```bash
mvn clean install
```

### 2. Chạy các backend services

Mở terminal riêng cho mỗi service:

```bash
# Terminal 1 - Component Gateway (9097)
cd path/to/component-gateway && mvn spring-boot:run

# Terminal 2 - Courses Gateway (9096)
cd path/to/courses-gateway && mvn spring-boot:run

# Terminal 3 - Program Gateway (9102)
cd path/to/program-gateway && mvn spring-boot:run

# Terminal 4 - Academic Sessions Gateway (9010)
cd path/to/academic-sessions-gateway && mvn spring-boot:run

# Terminal 5 - Buildings Gateway (9090)
cd path/to/buildings-gateway && mvn spring-boot:run

# Terminal 6 - Education Specification Gateway (9092)
cd path/to/education-specification-gateway && mvn spring-boot:run

# Terminal 7 - Group Gateway (9098)
cd path/to/group-gateway && mvn spring-boot:run

# Terminal 8 - News Gateway (9093)
cd path/to/news-gateway && mvn spring-boot:run

# Terminal 9 - Offering Gateway (9099)
cd path/to/offering-gateway && mvn spring-boot:run

# Terminal 10 - Organization Gateway (9100)
cd path/to/organization-gateway && mvn spring-boot:run

# Terminal 11 - Person Gateway (9103)
cd path/to/person-gateway && mvn spring-boot:run

# Terminal 12 - Room Gateway (9091)
cd path/to/room-gateway && mvn spring-boot:run
```

### 3. Chạy Main Gateway
```bash
mvn spring-boot:run
```

### 4. Kiểm tra gateway đang chạy
```bash
curl http://localhost:8888/gateway/health
```

## 🎯 Tính năng

### ✅ Routing
- Tự động route requests đến các backend services phù hợp
- Hỗ trợ path variables và query parameters
- Order-based routing để xử lý conflicts

### ✅ Logging
- Global logging filter cho tất cả requests
- Log duration và status code của mỗi request
- Debug logs cho Spring Cloud Gateway

### ✅ CORS
- Cấu hình CORS toàn cục
- Cho phép tất cả origins (có thể customize)

### ✅ Monitoring
- Spring Boot Actuator endpoints
- Gateway-specific actuator endpoints
- Health checks cho gateway và upstream services

### ✅ Response Headers
- Thêm `X-Gateway-Name: Main-OOAPI-Gateway` vào tất cả responses
- Thêm `X-Gateway-Service` để identify backend service

## 📊 Actuator Endpoints

```bash
# Tất cả actuator endpoints
GET http://localhost:8888/actuator

# Gateway routes
GET http://localhost:8888/actuator/gateway/routes

# Health check
GET http://localhost:8888/actuator/health

# Gateway filters
GET http://localhost:8888/actuator/gateway/globalfilters
```

## 🔍 Testing

### Test Components
```bash
# Test component endpoint
curl "http://localhost:8888/api/ooapi/components/38983"

# Test component offerings
curl "http://localhost:8888/api/ooapi/components/38983/offerings?pageSize=20"
```

### Test Courses
```bash
# Test courses list
curl "http://localhost:8888/api/ooapi/courses?pageSize=10"

# Test course by ID
curl "http://localhost:8888/api/ooapi/courses/123"

# Test course components
curl "http://localhost:8888/api/ooapi/courses/123/components"
```

### Test Programs
```bash
# Test programs list
curl "http://localhost:8888/api/ooapi/programs?pageSize=10"

# Test program by ID
curl "http://localhost:8888/api/ooapi/programs/abc-123"

# Test program courses
curl "http://localhost:8888/api/ooapi/programs/abc-123/courses"
```

### Test Academic Sessions
```bash
# Test academic sessions list
curl "http://localhost:8888/api/ooapi/academic-sessions?pageSize=10"

# Test academic session by ID
curl "http://localhost:8888/api/ooapi/academic-sessions/2024-2025"

# Test academic session offerings
curl "http://localhost:8888/api/ooapi/academic-sessions/2024-2025/offerings"
```

### Test Buildings
```bash
# Test buildings list
curl "http://localhost:8888/api/ooapi/buildings?pageSize=10"

# Test building by ID
curl "http://localhost:8888/api/ooapi/buildings/B1"

# Test building rooms
curl "http://localhost:8888/api/ooapi/buildings/B1/rooms"
```

### Test Education Specifications
```bash
# Test education specifications list
curl "http://localhost:8888/api/ooapi/educationspecifications?pageSize=10"

# Test education specification by ID
curl "http://localhost:8888/api/ooapi/educationspecifications/ES001"

# Test education specification courses
curl "http://localhost:8888/api/ooapi/education-specifications/ES001/courses"
```

### Test Groups
```bash
# Test groups list
curl "http://localhost:8888/api/ooapi/groups?pageSize=10"

# Test group by ID
curl "http://localhost:8888/api/ooapi/groups/12345"

# Test group persons
curl "http://localhost:8888/api/ooapi/groups/12345/persons?pageSize=10"
```

### Test News Feeds
```bash
# Test news feeds list
curl "http://localhost:8888/api/ooapi/news-feeds?pageSize=10"

# Test news feed by ID
curl "http://localhost:8888/api/ooapi/news-feeds/123"

# Test news feed items
curl "http://localhost:8888/api/ooapi/news-feeds/123/news-items?pageSize=10"

# Test news item by ID
curl "http://localhost:8888/api/ooapi/news-items/456"
```

### Test Offerings
```bash
# Test offering by ID
curl "http://localhost:8888/api/ooapi/offerings/789"

# Test offering groups
curl "http://localhost:8888/api/ooapi/offerings/789/groups?pageSize=10"

# Test offering associations
curl "http://localhost:8888/api/ooapi/offerings/789/associations?pageSize=10"
```

### Test Organizations
```bash
# Test organizations list
curl "http://localhost:8888/api/ooapi/organizations?pageSize=10"

# Test organization by ID
curl "http://localhost:8888/api/ooapi/organizations/12345"

# Test organization programs
curl "http://localhost:8888/api/ooapi/organizations/12345/programs?pageSize=10"

# Test organization courses
curl "http://localhost:8888/api/ooapi/organizations/12345/courses?pageSize=10"
```

### Test Persons
```bash
# Test persons list
curl "http://localhost:8888/api/ooapi/persons?pageSize=10"

# Test person by ID
curl "http://localhost:8888/api/ooapi/persons/B2014603"

# Test person associations
curl "http://localhost:8888/api/ooapi/persons/650801df-f4dd-43da-4efa-c954050b8c07/associations?pageSize=10"

# Test person groups
curl "http://localhost:8888/api/ooapi/persons/650801df-f4dd-43da-4efa-c954050b8c07/groups?pageSize=10"
```

### Test Rooms
```bash
# Test rooms list
curl "http://localhost:8888/api/ooapi/rooms?pageSize=10"

# Test room by ID
curl "http://localhost:8888/api/ooapi/rooms/41779"

# Test room by ERC
curl "http://localhost:8888/api/ooapi/rooms/622a44a4-94b5-ab2c-32b2-a39fdc789e4d"
```

## 🏗️ Kiến trúc

```
┌─────────────────────────────────────────────┐
│   Main OOAPI Gateway (8888)                 │
│   Spring Cloud Gateway                      │
└──────────────┬──────────────────────────────┘
               │
       ┌───────┴───────┬──────────┬──────────┐
       │               │          │          │
   ┌───▼────┐    ┌────▼────┐    ┌▼─────┐   ┌▼────────┐
   │Component│    │ Courses │    │Program│  │ Academic│
   │Gateway  │    │ Gateway │    │Gateway│  │ Sessions│
   │ (9097)  │    │ (9096)  │    │(9102) │  │ (9010)  │
   └─────────┘    └─────────┘    └───────┘  └─────────┘
       
       ┌──────────┐    ┌────────────────┐
       │Buildings │    │   Education    │
       │ Gateway  │    │ Specification  │
       │  (9090)  │    │   Gateway      │
       └──────────┘    │   (9092)       │
                       └────────────────┘
```

## ⚙️ Configuration

Xem file `application.yml` để cấu hình chi tiết:
- Routes configuration
- CORS settings
- Logging levels
- Actuator settings

## 📝 Logs

Gateway sẽ log:
- Incoming requests với path và query params
- Response status và duration
- Backend service được sử dụng
- Errors và exceptions

Example log:
```
🌐 Incoming request: GET /api/ooapi/courses/123 
✅ Response: GET /api/ooapi/courses/123 - Status: 200 - Duration: 245ms
```

## 🛠️ Troubleshooting

### Gateway không start
- Kiểm tra port 8888 có bị chiếm chưa
- Kiểm tra dependencies trong pom.xml

### Không route được tới backend
- Kiểm tra backend services đã chạy chưa
- Kiểm tra ports của các services
- Xem logs để debug routing

### CORS errors
- Kiểm tra CORS configuration trong application.yml
- Customize allowedOrigins nếu cần

## 📚 Dependencies

- Spring Boot 3.2.0
- Spring Cloud Gateway 2023.0.0
- Spring Boot Actuator
- Spring Boot DevTools

## 👥 Contact

Nếu có vấn đề, vui lòng tạo issue hoặc liên hệ team phát triển.
