# Hướng dẫn sử dụng API GET /courses

## 📋 Tổng quan

API này chuyển đổi dữ liệu từ Liferay Headless Object API sang định dạng OOAPI chuẩn cho danh sách courses.

## 🏗️ Các file đã tạo

### 1. DTOs - Liferay
- `LiferayProgram.java` - DTO cho Program từ Liferay
- `LiferayProgramResponse.java` - Response wrapper cho Programs

### 2. Configuration
- `RestTemplateConfig.java` - Cấu hình RestTemplate để gọi HTTP APIs

### 3. Services
- `LiferayApiService.java` - Service gọi các Liferay endpoints:
  - `GET /o/c/courses/` - Lấy danh sách courses
  - `GET /o/c/organizations/{erc}/d6500309-a0e5-c801-bb13-a9215a10becf` - Lấy addresses
  - `GET /o/c/courses/{id}/programCourse` - Lấy programs
  - `GET /o/c/courses/{id}/coodinators` - Lấy coordinators

- `CourseMapperService.java` - Service chuyển đổi dữ liệu từ Liferay sang OOAPI:
  - Map các fields cơ bản (name, description, etc.)
  - Chuyển đổi studyLoad, modeOfDelivery, level
  - Xử lý LocalizedString với ngôn ngữ mặc định "vi-VN"
  - Parse dates sang LocalDate format
  - Map addresses, programs, coordinators

- `CourseService.java` - Service tổng hợp:
  - Gọi LiferayApiService để lấy dữ liệu
  - Với mỗi course, gọi thêm các API phụ
  - Sử dụng CourseMapperService để chuyển đổi
  - Xử lý pagination
  - Error handling

### 4. Controllers
- `CourseController.java` - REST endpoint:
  - `GET /courses?pageNumber={n}&pageSize={size}`
  - Validation parameters
  - Error handling

### 5. Tests
- `CourseMapperServiceTest.java` - Unit tests cho mapper service

## 🔄 Luồng xử lý dữ liệu

```
Client Request
    ↓
CourseController.getCourses()
    ↓
CourseService.getCourses()
    ↓
    ├─→ LiferayApiService.getCourses() ─────────────────┐
    │                                                    │
    └─→ For each course:                                │
        ├─→ LiferayApiService.getOrganizationAddresses()│
        ├─→ LiferayApiService.getCourseProgramCourse()  │
        ├─→ LiferayApiService.getCourseCoordinators()   │
        └─→ CourseMapperService.mapToOOAPICourse()      │
                                                         │
    ←──────────────────────────────────────────────────┘
    ↓
OOAPICourseResponse
    ↓
JSON Response to Client
```

## 🔧 Cấu hình cần thiết

### application.yml

```yaml
server:
  port: 9096

spring:
  application:
    name: courses-gateway

liferay:
  base-url: http://192.168.101.85:8080
  auth:
    username: test@liferay.com
    password: 123
```

## 🚀 Cách chạy

1. **Build project:**
   ```bash
   mvn clean install
   ```

2. **Run application:**
   ```bash
   mvn spring-boot:run
   ```

3. **Test API:**
   ```bash
   curl -X GET "http://localhost:9096/courses?pageNumber=1&pageSize=10"
   ```

## 📊 Ví dụ Request/Response

### Request
```http
GET http://localhost:9096/courses?pageNumber=1&pageSize=10
```

### Response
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
      "otherCodes": [
        {
          "codeType": "educationCoursesERC",
          "code": "745c1c7a-3c67-360d-2174-057fea248122"
        }
      ],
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
      "admissionRequirements": [
        {
          "language": "vi-VN",
          "value": "Nhập môn"
        }
      ],
      "qualificationRequirements": [
        {
          "language": "vi-VN",
          "value": "Nhập môn"
        }
      ],
      "level": "bachelor",
      "enrollment": [
        {
          "language": "vi-VN",
          "value": "Đăng ký hệ thông quản lý"
        }
      ],
      "resources": [
        "Giáo trình",
        "tài liệu giảng viên (slide)"
      ],
      "assessment": [
        {
          "language": "vi-VN",
          "value": ""
        }
      ],
      "educationSpecification": "745c1c7a-3c67-360d-2174-057fea248122",
      "addresses": [
        {
          "addressType": "visit",
          "street": "Đường 3/2",
          "streetNumber": "2",
          "additional": [
            {
              "language": "vi-VN",
              "value": "Địa điểm học tập"
            }
          ],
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

## 🗺️ Mapping Liferay → OOAPI

| Liferay Field | OOAPI Field | Transformation |
|--------------|-------------|----------------|
| `externalReferenceCode` | `courseId` | Direct |
| `courseID` | `primaryCode.code` | Wrapped with codeType="identifier" |
| `educationCoursesERC` | `otherCodes[0].code` | Array with codeType="educationCoursesERC" |
| `name` | `name[0].value` | Wrapped in LocalizedString array |
| `abbreviation` | `abbreviation` | Direct |
| `studyLoad.key` | `studyLoad.value` | Added studyLoadUnit="ects" |
| `modesOfDelivery[].key` | `modeOfDelivery[]` | Extract keys only |
| `duration` | `duration` | Direct |
| `firstStartDate` | `firstStartDate` | Parse to LocalDate |
| `description` | `description[0].value` | Wrapped in LocalizedString |
| `teachingLanguage` | `teachingLanguage` | Direct |
| `fieldsOfStudy` | `fieldsOfStudy` | Direct |
| `learningOutcomes` | `learningOutcomes[0][0].value` | Nested array structure |
| `admissionRequiments` | `admissionRequirements[0].value` | Wrapped in LocalizedString |
| `qualificationRequirements` | `qualificationRequirements[0].value` | Wrapped in LocalizedString |
| `level.key` | `level` | Extract key only |
| `enrollment` | `enrollment[0].value` | Wrapped in LocalizedString |
| `resources` | `resources[]` | Split by comma to array |
| `asessment` | `assessment[0].value` | Wrapped in LocalizedString |
| `educationSpecificationERC` | `educationSpecification` | Direct |
| Organization addresses | `addresses[]` | Fetch from separate API |
| Course programs | `programs[]` | Fetch from separate API, extract ERCs |
| Course coordinators | `coordinators[]` | Fetch from separate API, extract ERCs |
| `r_courses_c_organizationERC` | `organization` | Direct |
| `validFrom` | `validFrom` | Parse to LocalDate |
| `validTo` | `validTo` | Parse to LocalDate |

## ⚠️ Lưu ý quan trọng

1. **Liferay API phải đang chạy** tại địa chỉ cấu hình
2. **Credentials** phải chính xác trong `application.yml`
3. **Organization ERC** trong Liferay API để lấy addresses là: `d6500309-a0e5-c801-bb13-a9215a10becf`
4. **Pagination** từ Liferay được giữ nguyên cho OOAPI
5. **Error handling**: Nếu không lấy được addresses/programs/coordinators, sẽ trả về mảng rỗng thay vì lỗi
6. **Language mặc định**: `vi-VN` cho tất cả LocalizedString
7. **Date format**: Tất cả dates chuyển về ISO 8601 format (YYYY-MM-DD)

## 🧪 Testing

Chạy tests:
```bash
mvn test
```

Test cụ thể:
```bash
mvn test -Dtest=CourseMapperServiceTest
```

## 📝 Changelog

### Version 1.0.0
- ✅ Implement GET /courses endpoint
- ✅ Integration với 4 Liferay APIs
- ✅ Mapper service với đầy đủ field mapping
- ✅ Error handling và logging
- ✅ Pagination support
- ✅ Unit tests cho mapper

## 🔍 Troubleshooting

### Lỗi kết nối Liferay
- Kiểm tra Liferay server đang chạy
- Verify username/password
- Check network/firewall

### Response rỗng
- Kiểm tra dữ liệu trong Liferay
- Xem logs để tìm lỗi
- Verify pagination parameters

### Thiếu addresses/programs/coordinators
- Check organization ERC có đúng không
- Verify course có relationships không
- Xem logs warning messages

## 📚 Tài liệu tham khảo

- [OOAPI Specification](https://open-education-api.github.io/specification/)
- Liferay Headless API Documentation
- Spring Boot Documentation
