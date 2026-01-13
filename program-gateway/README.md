# Program Gateway - OOAPI Chuẩn Hóa

## 📝 Tổng Quan

Program Gateway là một microservice chuẩn hóa dữ liệu từ **Liferay Headless API** sang định dạng **OOAPI (Open Education API)** chuẩn quốc tế.

### 🎯 Mục Đích
- Chuyển đổi dữ liệu Program từ Liferay sang chuẩn OOAPI
- Tích hợp thông tin Address và Geolocation từ các API liên quan
- Hỗ trợ phân trang và truy vấn linh hoạt
- Cung cấp API RESTful chuẩn cho hệ thống downstream

## 🏗️ Kiến Trúc

```
┌─────────────────┐
│   Client/Apps   │
└────────┬────────┘
         │ HTTP Request
         ↓
┌─────────────────┐
│ Program Gateway │ (Port 9102)
│   Controller    │
└────────┬────────┘
         │
    ┌────↓────────────────┐
    │ TransformService    │ - Business Logic
    │ - Transform logic   │ - Data mapping
    │ - Pagination        │ - Aggregation
    └────────┬────────────┘
             │
    ┌────────↓────────┐
    │ LiferayService  │ - WebClient
    │ - HTTP calls    │ - Auth
    │ - JSON parsing  │ - Error handling
    └────────┬────────┘
             │
    ┌────────↓──────────────────────────┐
    │     Liferay Headless API          │
    │  - /o/c/programs                  │
    │  - /o/c/organizations/{id}/address│
    │  - /o/c/addresses/{id}/geolocations│
    └───────────────────────────────────┘
```

## 🚀 Cài Đặt và Chạy

### Yêu Cầu Hệ Thống
- Java 21 hoặc cao hơn
- Maven 3.6+
- Kết nối đến Liferay Server (http://172.16.42.227:8080)

### Cấu Hình

File `application.yml`:
```yaml
server:
  port: 9102

liferay:
  base-url: http://172.16.42.227:8080
  auth:
    username: test@liferay.com
    password: 123
```

### Build và Run

```bash
# Build project
./mvnw clean package -DskipTests

# Run application
java -jar target/program-gateway-0.0.1-SNAPSHOT.jar
```

hoặc trên Windows PowerShell:
```powershell
# Build
.\mvnw.cmd clean package -DskipTests

# Run
java -jar target\program-gateway-0.0.1-SNAPSHOT.jar
```

Application sẽ start tại: **http://localhost:9102**

## 📡 API Endpoints

### Base URL
```
http://localhost:9102/api/ooapi
```

### 1. Lấy Danh Sách Programs (Có Phân Trang)

```http
GET /api/ooapi/programs?pageNumber={page}&pageSize={size}
```

**Parameters:**
- `pageNumber` (optional, default: 1) - Số trang
- `pageSize` (optional, default: 10) - Số lượng items mỗi trang

**Example:**
```bash
curl http://localhost:9102/api/ooapi/programs?pageNumber=1&pageSize=2
```

**Response (OOAPI Standard):**
```json
{
  "pageSize": 2,
  "pageNumber": 1,
  "hasPreviousPage": false,
  "hasNextPage": true,
  "totalPages": 2,
  "items": [
    {
      "programId": "cfad61a2-8f5b-629a-e908-72bdfa7c9242",
      "primaryCode": {
        "codeType": "identifier",
        "code": "qwe123"
      },
      "programType": "program",
      "name": [
        {
          "language": "vi-VN",
          "value": "Chương trình MMT & TTDL K47"
        }
      ],
      "abbreviation": "MMT & TTDL",
      "description": [
        {
          "language": "vi-VN",
          "value": "Mạng máy tính và TT dữ liệu K47"
        }
      ],
      "teachingLanguage": "VN",
      "studyLoad": {
        "studyLoadUnit": "Tín chỉ",
        "value": "156"
      },
      "qualificationAwarded": "Kỹ sư",
      "modeOfStudy": "fulltime",
      "modeOfDelivery": ["situated"],
      "duration": "4,5 năm",
      "firstStartDate": "2023-06-06T00:00:00.000Z",
      "levelOfQualification": "6",
      "level": "bachelor",
      "sector": "Đào tạo chính quy",
      "fieldsOfStudy": "Mạng máy tính",
      "addresses": [
        {
          "addressType": "visit",
          "street": "Đ.Cổng DHCT",
          "streetNumber": "2",
          "additional": [
            {
              "language": "vi-VN",
              "value": "Xuân khánh, Ninh kiều"
            }
          ],
          "postalCode": "CICT",
          "city": "Cần Thơ",
          "countryCode": "VN",
          "geolocation": {
            "latitude": 10.031106898974375,
            "longitude": 105.76928053667469
          }
        }
      ],
      "organization": "23dc2206-3608-6edf-7783-3c3086e98f78",
      "validFrom": "2019-11-09T00:00:00.000Z",
      "validTo": "2025-11-09T00:00:00.000Z"
    }
  ]
}
```

### 2. Lấy Chi Tiết Một Program

```http
GET /api/ooapi/programs/{programId}
```

**Parameters:**
- `programId` - UUID của program (externalReferenceCode)

**Example:**
```bash
curl http://localhost:9102/api/ooapi/programs/cfad61a2-8f5b-629a-e908-72bdfa7c9242
```

## 🔄 Quy Trình Chuyển Đổi Dữ Liệu

### 1. Program Data Flow

```
Liferay Program API
    ↓
LiferayProgramResponse (DTO)
    ↓
TransformService.transformSingleProgram()
    ↓ (for each program)
    ├─→ Get Organization Addresses
    │       ↓
    │   LiferayAddressResponse
    │       ↓ (for each address)
    │   ├─→ Get Address Geolocations
    │   │       ↓
    │   │   LiferayGeolocationResponse
    │   │       ↓
    │   │   Transform to GeoLocation
    │   │       ↓
    │   └─→ Transform to OOAPIAddress
    │           ↓
    └─→ Build OOAPIProgram with addresses
            ↓
        OOAPIProgramResponse
```

### 2. Key Transformations

#### Picklist Extraction
Liferay trả về picklist dạng object:
```json
{
  "key": "bachelor",
  "name": "Đại học"
}
```
→ Extract `key` hoặc `name` tùy theo field

#### LocalizedString Wrapping
String đơn giản → Array of LocalizedString:
```json
"Chương trình KHMT K47"
```
→
```json
[
  {
    "language": "vi-VN",
    "value": "Chương trình KHMT K47"
  }
]
```

#### Nested API Calls
- Program → Organization ID → Addresses
- Address → Address ID → Geolocations

## 📊 Cấu Trúc Dữ Liệu

### Input: Liferay Program API

```
GET http://172.16.42.227:8080/o/c/programs/
```

Trả về collection với các fields:
- `id`, `externalReferenceCode`, `name`, `description`
- `programType` (picklist), `level` (picklist), `sector` (picklist)
- `modeOfStudyType[]` (picklist array), `modeOfDelivery[]` (picklist array)
- `r_organizationHasProgram_c_organizationId` (FK to Organization)
- `r_programs_c_educationSpecificationERC` (FK to EducationSpec)
- ... và nhiều fields khác

### Output: OOAPI Program

Tuân thủ chuẩn OOAPI với structure:
- `programId` (UUID)
- `primaryCode` (object)
- `name[]` (LocalizedString array)
- `addresses[]` (nested objects with geolocation)
- `consumers[]` (RIO format)
- ... đầy đủ theo spec OOAPI

## 🛠️ Tech Stack

- **Spring Boot 3.5.7** - Framework chính
- **Spring WebFlux** - Reactive programming (Mono/Flux)
- **WebClient** - HTTP client cho Liferay API calls
- **Lombok** - Reduce boilerplate code
- **Jackson** - JSON serialization/deserialization
- **SLF4J** - Logging

## 📁 Cấu Trúc Thư Mục

```
program-gateway/
├── src/main/java/vn/edu/ctu/program_gateway/
│   ├── ProgramGatewayApplication.java      # Main class
│   ├── controller/
│   │   └── ProgramController.java          # REST endpoints
│   ├── service/
│   │   ├── LiferayService.java             # Liferay API client
│   │   └── TransformService.java           # Business logic & transformation
│   ├── dto/
│   │   ├── liferay/                        # Liferay DTOs
│   │   │   ├── LiferayProgram.java
│   │   │   ├── LiferayProgramResponse.java
│   │   │   ├── LiferayAddress.java
│   │   │   ├── LiferayAddressResponse.java
│   │   │   ├── LiferayGeolocation.java
│   │   │   └── LiferayGeolocationResponse.java
│   │   └── ooapi/                          # OOAPI DTOs
│   │       ├── OOAPIProgram.java
│   │       ├── OOAPIProgramResponse.java
│   │       ├── OOAPIAddress.java
│   │       ├── GeoLocation.java
│   │       ├── Consumer.java
│   │       ├── PrimaryCode.java
│   │       ├── LocalizedString.java
│   │       ├── Code.java
│   │       └── OOAPIStudyLoad.java
│   ├── config/
│   │   └── WebClientConfig.java            # WebClient configuration
│   └── resources/
│       └── application.yml                 # Application config
├── pom.xml                                 # Maven dependencies
├── TEST_RESULTS.md                         # Test documentation
└── README.md                               # This file
```

## 🧪 Testing

Xem chi tiết trong file `TEST_RESULTS.md`

### Quick Test

```powershell
# Test pagination
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs?pageNumber=1&pageSize=2" -UseBasicParsing

# Test single program
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs/cfad61a2-8f5b-629a-e908-72bdfa7c9242" -UseBasicParsing
```

## 🔍 Logging

Application có logging chi tiết ở cấp DEBUG:

```yaml
logging:
  level:
    vn.edu.ctu.program_gateway: DEBUG
```

Logs hiển thị:
- 🚀 Starting transformation
- 📦 Data received from Liferay
- 🔄 Processing each program/address/geolocation
- ✅ Success messages
- ❌ Error messages with details

## ⚠️ Known Issues

1. **Unicode in PowerShell**: Tiếng Việt có thể hiển thị sai trong terminal. Dùng Postman hoặc browser.

2. **Consumer Field**: Hiện tại generate mock data vì Liferay `consumers` field trả về empty.

3. **Liferay Typos**:
   - `frisrtStartDate` → should be `firstStartDate`
   - `longtituede` → should be `longitude`

## 🚀 Next Steps / Improvements

- [ ] Add validation cho required fields
- [ ] Implement caching (Redis) cho performance
- [ ] Add unit tests & integration tests
- [ ] Add Swagger/OpenAPI documentation
- [ ] Implement filtering & search
- [ ] Add health check endpoints
- [ ] Implement retry logic cho failed API calls
- [ ] Add metrics & monitoring

## 👥 Contributors

- **Developer**: [Your Name]
- **Date**: November 14, 2025
- **Version**: 0.0.1-SNAPSHOT

## 📄 License

[Your License Here]

## 📞 Support

Nếu có vấn đề, vui lòng tạo issue hoặc liên hệ team.
