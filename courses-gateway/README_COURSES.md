# Courses Gateway OOAPI

Gateway service để chuyển đổi dữ liệu từ Liferay Headless API sang định dạng OOAPI chuẩn cho Courses.

## Tính năng

- ✅ GET `/api/ooapi/courses` - Lấy danh sách courses theo chuẩn OOAPI
- ✅ GET `/api/ooapi/courses/{courseId}` - Lấy chi tiết course theo ID hoặc ERC
- ✅ Tự động gọi các API phụ để lấy thông tin bổ sung:
  - Addresses của organization (kèm geolocation)
  - Programs liên quan
  - Coordinators của course
- ✅ Hỗ trợ pagination
- ✅ Reactive programming với WebFlux
- ✅ Chuyển đổi tự động từ Liferay format sang OOAPI format

## Cấu trúc dự án

```
src/main/java/vn/edu/ctu/courses_gateway/
├── controler/
│   └── CourseController.java            # REST Controller (Reactive)
├── dto/
│   ├── liferay/                         # DTOs cho Liferay API
│   │   ├── LiferayCourse.java
│   │   ├── LiferayCourseResponse.java
│   │   ├── LiferayAddress.java
│   │   ├── LiferayAddressResponse.java
│   │   ├── LiferayProgram.java
│   │   ├── LiferayProgramResponse.java
│   │   ├── LiferayPerson.java
│   │   ├── LiferayPersonResponse.java
│   │   ├── LiferayOrganization.java
│   │   ├── LiferayGeoLocation.java
│   │   └── LiferayGeoLocationResponse.java
│   └── ooapi/                           # DTOs cho OOAPI format
│       ├── OOAPICourse.java
│       ├── OOAPICourseResponse.java
│       ├── OOAPIAddress.java
│       ├── OOAPIGeoLocation.java
│       ├── OOAPIStudyLoad.java
│       ├── PrimaryCode.java
│       ├── Code.java
│       ├── LocalizedString.java
│       └── Consumer.java
└── service/
    ├── LiferayApiService.java           # Service gọi Liferay APIs (WebClient)
    └── CourseTransformService.java      # Service chuyển đổi dữ liệu (Reactive)
```

## Cấu hình

File `application.yml`:

```yaml
server:
  port: 9096

spring:
  application:
    name: courses-gateway
  jackson:
    serialization:
      write-dates-as-timestamps: false
    deserialization:
      adjust-dates-to-context-time-zone: false
    default-property-inclusion: non_null

# Liferay Configuration
liferay:
  base-url: http://192.168.101.85:8080
  auth:
    username: test@liferay.com
    password: 123
```

## API Endpoints

### GET /api/ooapi/courses

Lấy danh sách courses theo chuẩn OOAPI.

**Parameters:**
- `pageNumber` (optional, default: 1) - Số trang
- `pageSize` (optional, default: 10) - Số lượng items mỗi trang

**Example Request:**
```bash
GET http://localhost:9096/api/ooapi/courses?pageNumber=1&pageSize=10
```

### GET /api/ooapi/courses/{courseId}

Lấy chi tiết course theo ID (numeric) hoặc ExternalReferenceCode.

**Example Request:**
```bash
GET http://localhost:9096/api/ooapi/courses/26712c23-a691-49eb-8441-38506703c9ac
GET http://localhost:9096/api/ooapi/courses/43371
```

**Example Response:**
```json
{
  "pageSize": 10,
  "pageNumber": 1,
  "hasPreviousPage": false,
  "hasNextPage": false,
  "totalPages": 1,
  "items": [
    {
      "courseId": "26712c23-a691-49eb-8441-38506703c9ac",
      "primaryCode": {
        "codeType": "identifier",
        "code": "CT101"
      },
      "name": [
        {
          "language": "vi-VN",
          "value": "Lập trình căn bản A"
        }
      ],
      "abbreviation": "Lập trình C",
      "studyLoad": {
        "studyLoadUnit": "ects",
        "value": "4"
      },
      "modeOfDelivery": ["onCampus"],
      "duration": "15 tuần",
      "firstStartDate": "2021-04-25",
      "description": [
        {
          "language": "vi-VN",
          "value": "Lap trinh C cơ bản"
        }
      ],
      "teachingLanguage": "VN",
      "fieldsOfStudy": "Lập trình",
      "learningOutcomes": [
        [
          {
            "language": "vi-VN",
            "value": "Có kiến thức về lập trình cơ bản"
          }
        ]
      ],
      "level": "bachelor",
      "addresses": [
        {
          "addressType": "visit",
          "street": "Đường 3/2",
          "streetNumber": "2",
          "postalCode": "111",
          "city": "Cần thơ",
          "countryCode": "VN"
        }
      ],
      "programs": ["06d036e3-34bd-229a-6c6a-5e99a20c203d"],
      "coordinators": ["68dab9a5-fac8-04c1-3eee-39722d8cbeda"],
      "organization": "3971330a-e5a6-37f1-8a6b-7f46c4fb8cb5",
      "validFrom": "2021-02-25",
      "validTo": "2021-06-23"
    }
  ]
}
```

## Luồng xử lý

1. **CourseController** nhận request GET /api/ooapi/courses
2. **CourseTransformService** điều phối các bước (Reactive):
   - Gọi `LiferayApiService.getCourses()` để lấy danh sách courses
   - Với mỗi course (parallel processing):
     - Gọi `LiferayApiService.getOrganizationAddresses()` để lấy địa chỉ
     - Gọi `LiferayApiService.getGeoLocationByAddressId()` cho mỗi address
     - Gọi `LiferayApiService.getCourseProgramCourse()` để lấy programs
     - Gọi `LiferayApiService.getCourseCoordinators()` để lấy coordinators
   - Transform tất cả dữ liệu sang OOAPI format
3. Trả về Mono<OOAPICourseResponse> theo format OOAPI

## Công nghệ

- **Spring Boot 3.5.7** - Framework chính
- **Spring WebFlux** - Reactive programming
- **WebClient** - HTTP client reactive
- **Project Reactor** - Reactive streams
- **Lombok** - Giảm boilerplate code
- **Jackson** - JSON serialization/deserialization

## Chuyển đổi dữ liệu

### Liferay → OOAPI Mapping

| Liferay Field | OOAPI Field | Ghi chú |
|--------------|-------------|---------|
| externalReferenceCode | courseId | UUID của course |
| courseID | primaryCode.code | Mã môn học |
| name | name[0].value | Tên môn học |
| abbreviation | abbreviation | Tên viết tắt |
| studyLoad.key | studyLoad.value | Số tín chỉ |
| modesOfDelivery[].key | modeOfDelivery[] | Hình thức học |
| duration | duration | Thời lượng |
| firstStartDate | firstStartDate | Ngày bắt đầu |
| description | description[0].value | Mô tả |
| teachingLanguage | teachingLanguage | Ngôn ngữ giảng dạy |
| fieldsOfStudy | fieldsOfStudy | Lĩnh vực học |
| learningOutcomes | learningOutcomes[0][0].value | Kết quả học tập |
| level.key | level | Cấp độ |
| r_courses_c_organizationERC | organization | Organization ID |

## Xử lý lỗi

- Nếu không lấy được addresses/programs/coordinators, API sẽ trả về mảng rỗng thay vì lỗi
- Tất cả các lỗi đều được log để debug
- Sử dụng `onErrorResume` để graceful error handling
- Nếu course không tìm thấy, API trả về HTTP 404
- Nếu có lỗi nghiêm trọng khác, API trả về HTTP 500

## Chạy ứng dụng

```bash
# Build project
mvn clean install

# Run application
mvn spring-boot:run

# Hoặc chạy file jar
java -jar target/courses-gateway-0.0.1-SNAPSHOT.jar
```

Ứng dụng sẽ chạy tại: `http://localhost:9096`

## Testing

Test API bằng cURL:

```bash
# Get all courses
curl -X GET "http://localhost:9096/api/ooapi/courses?pageNumber=1&pageSize=10"

# Get course by ERC
curl -X GET "http://localhost:9096/api/ooapi/courses/26712c23-a691-49eb-8441-38506703c9ac"

# Get course by ID
curl -X GET "http://localhost:9096/api/ooapi/courses/43371"
```

Hoặc dùng Postman/Insomnia để test.

## Lưu ý

- Đảm bảo Liferay server đang chạy tại `http://192.168.101.85:8080`
- Cập nhật username/password trong `application.yml` nếu cần
- API sử dụng Basic Authentication để gọi Liferay APIs
- Tất cả dates được chuyển đổi sang format ISO 8601 (YYYY-MM-DD)
- Language mặc định là `vi-VN`
- **Reactive**: Tất cả operations đều non-blocking
- **WebClient**: Thay thế RestTemplate cho performance tốt hơn
- **GeoLocation**: Tự động fetch cho mỗi address
