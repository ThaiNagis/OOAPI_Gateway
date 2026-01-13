# Unified OOAPI Gateway 🚀

**Version:** 1.0.0  
**Author:** CTU Team  
**Description:** Gateway thống nhất tất cả 13 OOAPI microservices thành một service duy nhất

---

## 📋 Tổng Quan

Unified OOAPI Gateway hợp nhất tất cả các gateway OOAPI riêng lẻ thành một ứng dụng duy nhất, chạy trên **một cổng duy nhất (8080)**.

### Các Gateway Đã Được Tích Hợp

✅ **13 Gateways đã được hợp nhất:**

1. **Academic Sessions Gateway** - Quản lý kỳ học
2. **Association Gateway** - Quản lý mối quan hệ
3. **Buildings Gateway** - Quản lý tòa nhà
4. **Component Gateway** - Quản lý component
5. **Courses Gateway** - Quản lý khóa học
6. **Education Specification Gateway** - Quản lý chương trình đào tạo
7. **Group Gateway** - Quản lý nhóm
8. **News Gateway** - Quản lý tin tức
9. **Offering Gateway** - Quản lý lớp học phần
10. **Organizations Gateway** - Quản lý tổ chức
11. **Person Gateway** - Quản lý người dùng
12. **Program Gateway** - Quản lý ngành học
13. **Rooms Gateway** - Quản lý phòng học

---

## 🎯 Tính Năng Chính

### 🔐 Security & Authentication
- ✅ **JWT Authentication** - Xác thực bằng JSON Web Token
- ✅ **Role-based Access Control** - Phân quyền USER/ADMIN
- ✅ **Rate Limiting** - Giới hạn requests (100 req/phút mỗi IP)
- ✅ **CORS Support** - Hỗ trợ cross-origin requests

### 🌐 API Features
- ✅ **RESTful API** - Tuân thủ OOAPI specification
- ✅ **Pagination** - Hỗ trợ phân trang với `pageNumber` và `pageSize`
- ✅ **Query Parameters** - Lọc, tìm kiếm, sắp xếp
- ✅ **Response Transformation** - Chuyển đổi Liferay API → OOAPI format
- ✅ **Error Handling** - Xử lý lỗi thống nhất

### 📊 Monitoring & Management
- ✅ **Spring Actuator** - Health checks, metrics, info
- ✅ **Detailed Logging** - Debug và trace logs
- ✅ **Debug Endpoints** - Kiểm tra Liferay raw data

---

## 🚀 Bắt Đầu Nhanh

### Yêu Cầu Hệ Thống

- **Java:** 21+
- **Maven:** 3.8+
- **Liferay Server:** Đang chạy tại `http://172.16.40.186:8080`

### 1. Clone & Build

```bash
cd unified-ooapi-gateway
mvn clean install
```

### 2. Cấu Hình (application.yml)

```yaml
server:
  port: 8080

liferay:
  base-url: http://172.16.40.186:8080
  auth:
    username: test@liferay.com
    password: admin

jwt:
  secret: YourSuperSecretKeyForJWTTokenGenerationMustBeLongEnough12345678901234567890
  expiration: 86400000  # 24 hours
```

### 3. Chạy Ứng Dụng

```bash
mvn spring-boot:run
```

Hoặc:

```bash
java -jar target/unified-ooapi-gateway-1.0.0.jar
```

### 4. Kiểm Tra

```bash
# Health check
curl http://localhost:8080/actuator/health

# Application info
curl http://localhost:8080/actuator/info
```

---

## 🔑 Authentication

### 1. Login để lấy JWT Token

```bash
POST http://localhost:8080/auth/login
Content-Type: application/json

{
  "username": "test@liferay.com",
  "password": "admin"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "test@liferay.com",
  "role": "USER",
  "expiresIn": 86400000
}
```

### 2. Sử Dụng Token

Thêm token vào header của mọi request:

```bash
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

---

## 📡 API Endpoints

### Base URL
```
http://localhost:8080
```

### 1️⃣ Academic Sessions

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/ooapi/academic-sessions` | Danh sách kỳ học | No |
| GET | `/api/ooapi/academic-sessions/{id}` | Chi tiết kỳ học | No |
| GET | `/api/ooapi/academic-sessions/{id}/offerings` | Offerings của kỳ học | No |

**Query Parameters:**
- `pageNumber` (int) - Số trang (default: 1)
- `pageSize` (int) - Kích thước trang (default: 10)

**Example:**
```bash
GET /api/ooapi/academic-sessions?pageNumber=1&pageSize=20
```

---

### 2️⃣ Associations

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/association` | Danh sách associations | No |
| GET | `/association/{id}` | Chi tiết association | No |
| POST | `/association` | Tạo association mới | No |

**POST Body Example:**
```json
{
  "associationType": "componentOffering",
  "result": "passed",
  "state": "associated"
}
```

---

### 3️⃣ Buildings

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/ooapi/buildings` | Danh sách tòa nhà | No |
| GET | `/api/ooapi/buildings/{id}` | Chi tiết tòa nhà | No |
| GET | `/api/ooapi/buildings/{id}/rooms` | Phòng trong tòa nhà | No |

**Query Parameters:**
- `pageNumber`, `pageSize`
- `name` (string) - Lọc theo tên
- `abbreviation` (string) - Lọc theo mã

---

### 4️⃣ Components

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/ooapi/components/{id}` | Chi tiết component | No |
| GET | `/api/ooapi/components/{id}/offerings` | Offerings của component | No |

**Query Parameters:** `pageNumber`, `pageSize`

---

### 5️⃣ Courses

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/ooapi/courses` | Danh sách khóa học | No |
| GET | `/api/ooapi/courses/{id}` | Chi tiết khóa học | No |
| GET | `/api/ooapi/courses/{id}/components` | Components của khóa học | No |
| GET | `/api/ooapi/courses/{id}/offerings` | Offerings của khóa học | No |

**Query Parameters:**
- `pageNumber`, `pageSize`
- `type` (string) - Lọc theo loại
- `level` (string) - Lọc theo cấp độ

---

### 6️⃣ Education Specifications

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/ooapi/educationspecifications` | Danh sách (legacy) | No |
| GET | `/api/ooapi/educationspecifications/{id}` | Chi tiết (legacy) | No |
| GET | `/api/ooapi/education-specifications/{id}` | Chi tiết | No |
| GET | `/api/ooapi/education-specifications/{id}/education-specifications` | Sub-specs | No |
| GET | `/api/ooapi/education-specifications/{id}/courses` | Courses | No |
| GET | `/api/ooapi/education-specifications/{id}/programs` | Programs | No |

---

### 7️⃣ Groups

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/ooapi/groups` | Danh sách nhóm | No |
| GET | `/api/ooapi/groups/{id}` | Chi tiết nhóm | No |
| GET | `/api/ooapi/groups/{id}/persons` | Thành viên nhóm | No |

**Query Parameters:**
- `pageNumber`, `pageSize`
- `type` (string) - Lọc theo loại nhóm

---

### 8️⃣ News Feeds & Items

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/ooapi/news-feeds` | Danh sách news feeds | No |
| GET | `/api/ooapi/news-feeds/{id}` | Chi tiết feed | No |
| GET | `/api/ooapi/news-feeds/{id}/news-items` | Items của feed | No |
| GET | `/api/ooapi/news-items/{id}` | Chi tiết news item | No |

---

### 9️⃣ Offerings

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/ooapi/offerings/{id}` | Chi tiết offering | No |
| GET | `/api/ooapi/offerings/{id}/groups` | Groups của offering | No |
| GET | `/api/ooapi/offerings/{id}/associations` | Associations của offering | No |

**Query Parameters:**
- `pageNumber`, `pageSize`
- `type` (string)
- `teachingLanguage` (string)

---

### 🔟 Organizations

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/ooapi/organizations` | Danh sách tổ chức | No |
| GET | `/api/ooapi/organizations/{id}` | Chi tiết tổ chức | No |
| GET | `/api/ooapi/organizations/{id}/programs` | Programs | No |
| GET | `/api/ooapi/organizations/{id}/courses` | Courses | No |
| GET | `/api/ooapi/organizations/{id}/components` | Components | No |
| GET | `/api/ooapi/organizations/{id}/offerings` | Offerings | No |
| GET | `/api/ooapi/organizations/{id}/groups` | Groups | No |
| GET | `/api/ooapi/organizations/{id}/education-specifications` | Education Specs | No |

---

### 1️⃣1️⃣ Persons

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/ooapi/persons` | Danh sách người dùng | No |
| GET | `/api/ooapi/persons/{id}` | Chi tiết người dùng | No |
| GET | `/api/ooapi/persons/{id}/associations` | Associations | No |
| GET | `/api/ooapi/persons/{id}/groups` | Groups | No |
| POST | `/api/ooapi/persons` | Tạo người dùng mới | No |

**POST Body Example:**
```json
{
  "givenName": "John",
  "surname": "Doe",
  "displayName": "John Doe",
  "activeEnrollment": true,
  "dateOfBirth": "1990-01-01",
  "cityOfBirth": "Can Tho",
  "countryOfBirth": "VN",
  "nationality": "VN",
  "mail": "john.doe@example.com",
  "telephoneNumber": "+84123456789",
  "mobileNumber": "+84987654321",
  "photoSocial": "https://example.com/photo.jpg",
  "gender": "M"
}
```

**Query Parameters:**
- `pageNumber`, `pageSize`
- `givenName` (string)
- `surname` (string)
- `mail` (string)

---

### 1️⃣2️⃣ Programs

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/ooapi/programs` | Danh sách ngành học | No |
| GET | `/api/ooapi/programs/{id}` | Chi tiết ngành học | No |
| GET | `/api/ooapi/programs/{id}/programs` | Sub-programs | No |
| GET | `/api/ooapi/programs/{id}/courses` | Courses | No |
| GET | `/api/ooapi/programs/{id}/offerings` | Offerings | No |

**Query Parameters:**
- `pageNumber`, `pageSize`
- `type` (string) - Lọc theo loại
- `level` (string) - Lọc theo cấp độ

---

### 1️⃣3️⃣ Rooms

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/ooapi/rooms` | Danh sách phòng | No |
| GET | `/api/ooapi/rooms/{id}` | Chi tiết phòng | No |

**Query Parameters:**
- `pageNumber`, `pageSize`
- `name` (string) - Lọc theo tên
- `abbreviation` (string) - Lọc theo mã
- `totalSeats` (int) - Lọc theo sức chứa

---

## 🐛 Debug Endpoints

Các endpoint để kiểm tra raw data từ Liferay (không transform):

```bash
GET /debug/liferay
GET /debug/liferay/rooms
GET /debug/liferay/rooms/{id}
GET /debug/liferay-academic-sessions
GET /debug/liferay-offerings/{academicSessionId}/{relationshipKey}
GET /debug/liferay-newsfeeds
GET /debug/liferay-groups
GET /debug/liferay-organizations
GET /debug/liferay-persons
GET /debug/liferay-offerings/{offeringId}
```

---

## 📊 Actuator Endpoints

### Health Check
```bash
GET /actuator/health
```

**Response:**
```json
{
  "status": "UP"
}
```

### Application Info
```bash
GET /actuator/info
```

**Response:**
```json
{
  "app": {
    "name": "Unified OOAPI Gateway",
    "version": "1.0.0",
    "description": "Consolidated API Gateway for all OOAPI endpoints"
  },
  "gateway": {
    "consolidated-gateways": [
      "academic-sessions",
      "associations",
      "buildings",
      ...
    ],
    "total-endpoints": "70+",
    "features": [...]
  }
}
```

### Other Actuator Endpoints (Requires ADMIN role)
```bash
GET /actuator/metrics
GET /actuator/env
GET /actuator/loggers
GET /actuator/mappings
GET /actuator/beans
GET /actuator/conditions
```

---

## 🛡️ Security Configuration

### Rate Limiting

Mặc định: **100 requests/phút** cho mỗi IP hoặc User.

Cấu hình trong `application.yml`:

```yaml
security:
  rate-limit:
    capacity: 100
    refill-tokens: 100
    refill-duration: 60  # seconds
```

### CORS

Allowed origins mặc định:
- http://localhost:3000
- http://localhost:8080
- http://localhost:9090
- http://172.16.40.186:8080

Cấu hình thêm trong `SecurityConfig.java`.

---

## 📁 Cấu Trúc Project

```
unified-ooapi-gateway/
├── src/main/java/vn/edu/ctu/unified_ooapi_gateway/
│   ├── controller/              # REST Controllers
│   │   ├── academic_sessions/
│   │   ├── association/
│   │   ├── buildings/
│   │   ├── component/
│   │   ├── education_specification/
│   │   ├── group/
│   │   ├── news/
│   │   ├── offering/
│   │   ├── organizations/
│   │   ├── person/
│   │   ├── program/
│   │   └── rooms/
│   │
│   ├── service/                 # Business Logic
│   │   ├── academic_sessions/
│   │   ├── association/
│   │   ├── buildings/
│   │   └── ...
│   │
│   ├── dto/                     # Data Transfer Objects
│   │   ├── ooapi/              # OOAPI format DTOs
│   │   └── liferay/            # Liferay format DTOs
│   │
│   ├── config/                  # Configuration Classes
│   │   └── (WebClientConfig per module)
│   │
│   ├── security/                # Security & Auth
│   │   ├── SecurityConfig.java
│   │   ├── JwtService.java
│   │   ├── JwtAuthenticationFilter.java
│   │   └── RateLimitingFilter.java
│   │
│   ├── exception/               # Exception Handling
│   ├── filter/                  # Custom Filters
│   └── util/                    # Utilities
│
├── src/main/resources/
│   └── application.yml          # Main Configuration
│
├── pom.xml                      # Maven Dependencies
└── README.md                    # This file
```

---

## 🔧 Troubleshooting

### 1. Không connect được tới Liferay

**Lỗi:** `Connection refused`

**Giải pháp:**
- Kiểm tra Liferay server đang chạy
- Kiểm tra URL trong `application.yml`
- Kiểm tra firewall/network

### 2. JWT Token Invalid

**Lỗi:** `401 Unauthorized`

**Giải pháp:**
- Token đã hết hạn → Login lại để lấy token mới
- Token sai format → Kiểm tra header `Authorization: Bearer <token>`
- Secret key sai → Kiểm tra `jwt.secret` trong config

### 3. Rate Limit Exceeded

**Lỗi:** `429 Too Many Requests`

**Giải pháp:**
- Đợi 1 phút để token bucket refill
- Giảm tần suất gọi API
- Tăng `capacity` trong config (nếu cần)

### 4. CORS Error

**Lỗi:** `CORS policy blocked`

**Giải pháp:**
- Thêm origin vào `allowed-origins` trong `application.yml`
- Hoặc update `SecurityConfig.corsConfigurationSource()`

---

## 📝 Changelog

### Version 1.0.0 (2024-12-01)
- ✅ Initial release
- ✅ Consolidated all 13 OOAPI gateways
- ✅ Implemented JWT authentication
- ✅ Added rate limiting
- ✅ Added CORS support
- ✅ Added Spring Actuator monitoring
- ✅ Added comprehensive logging
- ✅ Added debug endpoints

---

## 👥 Contributors

- **CTU Team** - Initial development

---

## 📄 License

Proprietary - CTU Internal Use Only

---

## 📞 Support

For support, please contact CTU Development Team.

**Email:** support@ctu.edu.vn

---

## 🎉 Tổng Kết

Unified OOAPI Gateway giúp:
- ✅ **Đơn giản hóa deployment** - Chỉ cần deploy 1 service thay vì 13
- ✅ **Dễ quản lý** - Một cấu hình, một cổng, một codebase
- ✅ **Hiệu suất tốt** - Giảm overhead network giữa các services
- ✅ **Bảo mật tốt hơn** - Unified security configuration
- ✅ **Monitoring tập trung** - Một nơi theo dõi tất cả

**Happy Coding! 🚀**
