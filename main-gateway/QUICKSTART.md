# Quick Start Guide - Main OOAPI Gateway

## 🚀 Khởi động hệ thống

### Bước 1: Start các Backend Services

Mở 12 terminal riêng biệt và khởi động các services:

#### Terminal 1 - Component Gateway (Port 9097)
```bash
cd path/to/component-gateway
mvn spring-boot:run
```

#### Terminal 2 - Courses Gateway (Port 9096)
```bash
cd path/to/courses-gateway
mvn spring-boot:run
```

#### Terminal 3 - Program Gateway (Port 9102)
```bash
cd path/to/program-gateway
mvn spring-boot:run
```

#### Terminal 4 - Academic Sessions Gateway (Port 9010)
```bash
cd path/to/academic-sessions-gateway
mvn spring-boot:run
```

#### Terminal 5 - Buildings Gateway (Port 9090)
```bash
cd path/to/buildings-gateway
mvn spring-boot:run
```

#### Terminal 6 - Education Specification Gateway (Port 9092)
```bash
cd path/to/education-specification-gateway
mvn spring-boot:run
```

#### Terminal 7 - Group Gateway (Port 9098)
```bash
cd path/to/group-gateway
mvn spring-boot:run
```

#### Terminal 8 - News Gateway (Port 9093)
```bash
cd path/to/news-gateway
mvn spring-boot:run
```

#### Terminal 9 - Offering Gateway (Port 9099)
```bash
cd path/to/offering-gateway
mvn spring-boot:run
```

#### Terminal 10 - Organization Gateway (Port 9100)
```bash
cd path/to/organization-gateway
mvn spring-boot:run
```

#### Terminal 11 - Person Gateway (Port 9103)
```bash
cd path/to/person-gateway
mvn spring-boot:run
```

#### Terminal 12 - Room Gateway (Port 9091)
```bash
cd path/to/room-gateway
mvn spring-boot:run
```

### Bước 2: Start Main Gateway

Mở terminal thứ 13:

```bash
cd path/to/main-gateway
mvn clean install
mvn spring-boot:run
```

### Bước 3: Verify Gateway đang chạy

```bash
# Check gateway health
curl http://localhost:8888/gateway/health

# Get gateway info
curl http://localhost:8888/gateway/info

# Get all routes
curl http://localhost:8888/gateway/routes
```

## 🧪 Test Endpoints

### Test Gateway Information

```bash
# Gateway info
curl http://localhost:8888/gateway/info | jq

# Gateway health
curl http://localhost:8888/gateway/health | jq

# All OOAPI endpoints
curl http://localhost:8888/gateway/endpoints | jq

# All configured routes
curl http://localhost:8888/gateway/routes | jq
```

### Test Components Endpoints

```bash
# Get component by ID
curl http://localhost:8888/api/ooapi/components/38983 | jq

# Get component by ERC
curl http://localhost:8888/api/ooapi/components/27cf0627-23b8-648a-d489-639d4dc9dc77 | jq

# Get component offerings
curl "http://localhost:8888/api/ooapi/components/38983/offerings?pageSize=20&pageNumber=1" | jq
```

### Test Courses Endpoints

```bash
# Get all courses
curl "http://localhost:8888/api/ooapi/courses?pageSize=10&pageNumber=1" | jq

# Get course by ID
curl http://localhost:8888/api/ooapi/courses/123 | jq

# Get course by ERC
curl http://localhost:8888/api/ooapi/courses/abc-def-123 | jq

# Get course components
curl "http://localhost:8888/api/ooapi/courses/123/components?pageSize=10" | jq

# Get course offerings
curl "http://localhost:8888/api/ooapi/courses/123/offerings?pageSize=10" | jq

# Search courses
curl "http://localhost:8888/api/ooapi/courses?q=math&teachingLanguage=eng" | jq
```

### Test Programs Endpoints

```bash
# Get all programs
curl "http://localhost:8888/api/ooapi/programs?pageSize=10&pageNumber=1" | jq

# Get program by ID
curl http://localhost:8888/api/ooapi/programs/abc-123 | jq

# Get program with timeline overrides
curl "http://localhost:8888/api/ooapi/programs/abc-123?returnTimelineOverrides=true" | jq

# Get program with expand parameter
curl "http://localhost:8888/api/ooapi/programs/abc-123?expand=timelineOverrides" | jq

# Get nested programs
curl "http://localhost:8888/api/ooapi/programs/abc-123/programs?pageSize=10" | jq

# Get program courses
curl "http://localhost:8888/api/ooapi/programs/abc-123/courses?pageSize=10" | jq

# Get program offerings
curl "http://localhost:8888/api/ooapi/programs/abc-123/offerings?pageSize=10" | jq

# Search programs
curl "http://localhost:8888/api/ooapi/programs?q=engineering&programType=bachelor" | jq
```

### Test Academic Sessions Endpoints

```bash
# Get all academic sessions
curl "http://localhost:8888/api/ooapi/academic-sessions?pageSize=10&pageNumber=1" | jq

# Get academic session by ID
curl http://localhost:8888/api/ooapi/academic-sessions/2024-2025 | jq

# Get academic session by ERC
curl http://localhost:8888/api/ooapi/academic-sessions/abc-def-456 | jq

# Get academic session offerings
curl "http://localhost:8888/api/ooapi/academic-sessions/2024-2025/offerings?pageSize=10" | jq

# Search academic sessions
curl "http://localhost:8888/api/ooapi/academic-sessions?q=spring&academicSessionType=semester" | jq
```

### Test Buildings Endpoints

```bash
# Get all buildings
curl "http://localhost:8888/api/ooapi/buildings?pageSize=10&pageNumber=1" | jq

# Get building by ID
curl http://localhost:8888/api/ooapi/buildings/B1 | jq

# Get building by ERC
curl http://localhost:8888/api/ooapi/buildings/xyz-789 | jq

# Get building rooms
curl "http://localhost:8888/api/ooapi/buildings/B1/rooms?pageSize=10" | jq

# Search buildings
curl "http://localhost:8888/api/ooapi/buildings?q=science&buildingType=academic" | jq
```

### Test Education Specification Endpoints

```bash
# Get all education specifications
curl "http://localhost:8888/api/ooapi/educationspecifications?pageSize=10&pageNumber=1" | jq

# Get education specification by ID
curl http://localhost:8888/api/ooapi/educationspecifications/ES001 | jq

# Get education specification by ERC (with path param)
curl http://localhost:8888/api/ooapi/education-specifications/ES001 | jq

# Get nested education specifications
curl "http://localhost:8888/api/ooapi/education-specifications/ES001/education-specifications?pageSize=10" | jq

# Get education specification courses
curl "http://localhost:8888/api/ooapi/education-specifications/ES001/courses?pageSize=10" | jq

# Get education specification programs
curl "http://localhost:8888/api/ooapi/education-specifications/ES001/programs?pageSize=10" | jq

# Search education specifications
curl "http://localhost:8888/api/ooapi/educationspecifications?q=computer&level=bachelor" | jq
```

### Test Groups Endpoints

```bash
# Get all groups
curl "http://localhost:8888/api/ooapi/groups?pageSize=10&pageNumber=1" | jq

# Get group by ID
curl http://localhost:8888/api/ooapi/groups/12345 | jq

# Get group by ERC
curl http://localhost:8888/api/ooapi/groups/abc-def-123 | jq

# Get group persons
curl "http://localhost:8888/api/ooapi/groups/12345/persons?pageSize=20" | jq

# Search groups
curl "http://localhost:8888/api/ooapi/groups?q=engineering&groupType=learning%20group" | jq

# Get group persons with filters
curl "http://localhost:8888/api/ooapi/groups/12345/persons?q=john&affiliations=student" | jq
```

### Test News Feeds Endpoints

```bash
# Get all news feeds
curl "http://localhost:8888/api/ooapi/news-feeds?pageSize=10&pageNumber=1" | jq

# Get news feed by ID
curl http://localhost:8888/api/ooapi/news-feeds/123 | jq

# Get news feed by ERC
curl http://localhost:8888/api/ooapi/news-feeds/news-feed-erc-123 | jq

# Get news items for news feed
curl "http://localhost:8888/api/ooapi/news-feeds/123/news-items?pageSize=10" | jq

# Get news item by ID
curl http://localhost:8888/api/ooapi/news-items/456 | jq

# Search news feeds
curl "http://localhost:8888/api/ooapi/news-feeds?q=announcement&newsFeedType=organization" | jq

# Get news items with filters
curl "http://localhost:8888/api/ooapi/news-feeds/123/news-items?q=exam&author=admin&sort=-publishDate" | jq
```

### Test Offerings Endpoints

```bash
# Get offering by ID
curl http://localhost:8888/api/ooapi/offerings/789 | jq

# Get offering by ERC
curl http://localhost:8888/api/ooapi/offerings/offering-erc-123 | jq

# Get offering groups
curl "http://localhost:8888/api/ooapi/offerings/789/groups?pageSize=10" | jq

# Get offering groups with filters
curl "http://localhost:8888/api/ooapi/offerings/789/groups?q=lab&groupType=class" | jq

# Get offering associations
curl "http://localhost:8888/api/ooapi/offerings/789/associations?pageSize=20" | jq

# Get offering associations with filters
curl "http://localhost:8888/api/ooapi/offerings/789/associations?associationType=enrollment&state=active&role=student" | jq
```

### Test Organizations Endpoints

```bash
# Get all organizations
curl "http://localhost:8888/api/ooapi/organizations?pageSize=10" | jq

# Get organization by ID
curl http://localhost:8888/api/ooapi/organizations/12345 | jq

# Get organization programs
curl "http://localhost:8888/api/ooapi/organizations/12345/programs?pageSize=10" | jq

# Get organization courses
curl "http://localhost:8888/api/ooapi/organizations/12345/courses?pageSize=10" | jq

# Get organization components
curl "http://localhost:8888/api/ooapi/organizations/12345/components?pageSize=10" | jq

# Get organization offerings
curl "http://localhost:8888/api/ooapi/organizations/12345/offerings?pageSize=10" | jq

# Get organization groups
curl "http://localhost:8888/api/ooapi/organizations/12345/groups?pageSize=10" | jq

# Get organization education specifications
curl "http://localhost:8888/api/ooapi/organizations/12345/education-specifications?pageSize=10" | jq
```

### Test Persons Endpoints

```bash
# Get all persons
curl "http://localhost:8888/api/ooapi/persons?pageSize=10" | jq

# Get person by numeric ID
curl http://localhost:8888/api/ooapi/persons/44265 | jq

# Get person by string ID
curl http://localhost:8888/api/ooapi/persons/B2014603 | jq

# Get person by ERC
curl http://localhost:8888/api/ooapi/persons/650801df-f4dd-43da-4efa-c954050b8c07 | jq

# Get person associations
curl "http://localhost:8888/api/ooapi/persons/650801df-f4dd-43da-4efa-c954050b8c07/associations?pageSize=20" | jq

# Get person associations with filters
curl "http://localhost:8888/api/ooapi/persons/650801df-f4dd-43da-4efa-c954050b8c07/associations?role=student&state=associated" | jq

# Get person groups
curl "http://localhost:8888/api/ooapi/persons/650801df-f4dd-43da-4efa-c954050b8c07/groups?pageSize=10" | jq

# Get person groups with filters
curl "http://localhost:8888/api/ooapi/persons/650801df-f4dd-43da-4efa-c954050b8c07/groups?groupType=learning%20group" | jq
```

### Test Rooms Endpoints

```bash
# Get all rooms
curl "http://localhost:8888/api/ooapi/rooms?pageSize=10" | jq

# Get room by numeric ID
curl http://localhost:8888/api/ooapi/rooms/41779 | jq

# Get room by ERC (UUID)
curl http://localhost:8888/api/ooapi/rooms/622a44a4-94b5-ab2c-32b2-a39fdc789e4d | jq

# Search rooms
curl "http://localhost:8888/api/ooapi/rooms?q=lab&roomType=classroom" | jq
```

## 📊 Monitoring

### Actuator Endpoints

```bash
# All actuator endpoints
curl http://localhost:8888/actuator | jq

# Health check (detailed)
curl http://localhost:8888/actuator/health | jq

# Gateway routes
curl http://localhost:8888/actuator/gateway/routes | jq

# Gateway global filters
curl http://localhost:8888/actuator/gateway/globalfilters | jq

# Gateway route filters
curl http://localhost:8888/actuator/gateway/routefilters | jq

# Metrics
curl http://localhost:8888/actuator/metrics | jq

# Info
curl http://localhost:8888/actuator/info | jq
```

## 🔍 Debug & Troubleshooting

### Check Gateway Logs

Gateway sẽ log mọi request với format:
```
🌐 Incoming request: GET /api/ooapi/courses/123 ?pageSize=10
✅ Response: GET /api/ooapi/courses/123 - Status: 200 - Duration: 245ms
```

### Common Issues

#### 1. Port đã được sử dụng
```bash
# Check port 8888
netstat -ano | findstr :8888

# Kill process nếu cần (Windows)
taskkill /PID <PID> /F
```

#### 2. Backend services không chạy
```bash
# Test từng service trực tiếp
curl http://localhost:9097/api/ooapi/components/38983
curl http://localhost:9096/api/ooapi/courses
curl http://localhost:9102/api/ooapi/programs
curl http://localhost:9010/api/ooapi/academic-sessions
curl http://localhost:9090/api/ooapi/buildings
curl http://localhost:9092/api/ooapi/educationspecifications
curl http://localhost:9098/api/ooapi/groups
curl http://localhost:9093/api/ooapi/news-feeds
curl http://localhost:9099/api/ooapi/offerings/789
curl http://localhost:9100/api/ooapi/organizations
curl http://localhost:9103/api/ooapi/persons
curl http://localhost:9091/api/ooapi/rooms
```

#### 3. Routing không hoạt động
- Check logs của gateway
- Verify route configuration trong application.yml
- Test actuator endpoint: `http://localhost:8888/actuator/gateway/routes`

## 📝 Response Headers

Tất cả responses sẽ có headers:
- `X-Gateway-Name: Main-OOAPI-Gateway` - Xác định main gateway
- `X-Gateway-Service: <service-name>` - Xác định backend service xử lý request

Example:
```bash
curl -I http://localhost:8888/api/ooapi/courses/123

HTTP/1.1 200 OK
X-Gateway-Name: Main-OOAPI-Gateway
X-Gateway-Service: courses-gateway
Content-Type: application/json
...
```

## 🎯 Testing Workflow

### Full Integration Test

```bash
# 1. Test gateway info
curl http://localhost:8888/gateway/info

# 2. Test each service through gateway
curl http://localhost:8888/api/ooapi/components/38983
curl http://localhost:8888/api/ooapi/courses
curl http://localhost:8888/api/ooapi/programs
curl http://localhost:8888/api/ooapi/academic-sessions
curl http://localhost:8888/api/ooapi/buildings
curl http://localhost:8888/api/ooapi/educationspecifications
curl http://localhost:8888/api/ooapi/groups
curl http://localhost:8888/api/ooapi/news-feeds
curl http://localhost:8888/api/ooapi/offerings/789
curl http://localhost:8888/api/ooapi/organizations
curl http://localhost:8888/api/ooapi/persons
curl http://localhost:8888/api/ooapi/rooms

# 3. Test with query parameters
curl "http://localhost:8888/api/ooapi/courses?pageSize=20&q=test"

# 4. Test nested resources
curl http://localhost:8888/api/ooapi/programs/123/courses
curl http://localhost:8888/api/ooapi/programs/123/offerings

# 5. Check logs for proper routing
# Look for log messages in gateway console
```

## 🛠️ Development Tips

### Hot Reload

Spring DevTools được bật, nên code changes sẽ tự động reload:
```bash
# Just save your changes in IDE
# Gateway will auto-restart
```

### Custom Configuration

Edit `application.yml` để:
- Thay đổi ports của backend services
- Thêm/xóa routes
- Cấu hình CORS
- Điều chỉnh logging levels

### Adding New Routes

Thêm route mới trong `application.yml`:
```yaml
- id: my-new-route
  uri: http://localhost:9999
  predicates:
    - Path=/api/ooapi/myresource/**
    - Method=GET
  filters:
    - name: AddResponseHeader
      args:
        name: X-Gateway-Service
        value: my-service
  order: 100
  metadata:
    service: my-service
    description: My new service
```

## 📦 Build & Deploy

### Build JAR

```bash
mvn clean package
```

### Run JAR

```bash
java -jar target/main-gateway-0.0.1-SNAPSHOT.jar
```

### Run with custom profile

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## ✅ Health Checks

### Check All Services

```bash
# Gateway health
curl http://localhost:8888/actuator/health

# Component Gateway  
curl http://localhost:9097/actuator/health

# Courses Gateway
curl http://localhost:9096/actuator/health

# Program Gateway
curl http://localhost:9102/actuator/health

# Academic Sessions Gateway
curl http://localhost:9010/actuator/health

# Buildings Gateway
curl http://localhost:9090/actuator/health

# Education Specification Gateway
curl http://localhost:9092/actuator/health

# Group Gateway
curl http://localhost:9098/actuator/health

# News Gateway
curl http://localhost:9093/actuator/health

# Offering Gateway
curl http://localhost:9099/actuator/health

# Organization Gateway
curl http://localhost:9100/actuator/health

# Person Gateway
curl http://localhost:9103/actuator/health

# Room Gateway
curl http://localhost:9091/actuator/health
```

## 🔐 Security Notes

- CORS hiện tại cho phép tất cả origins (`*`)
- Trong production, nên restrict CORS origins
- Cân nhắc thêm authentication/authorization filter
- Xem xét rate limiting cho API

## 📚 Next Steps

1. Thêm authentication/authorization
2. Implement rate limiting
3. Add circuit breaker (Resilience4j)
4. Setup load balancing
5. Add request/response logging
6. Implement API versioning
7. Add OpenAPI/Swagger documentation
