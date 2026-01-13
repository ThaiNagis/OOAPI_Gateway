# Education Specification Gateway - Liferay to OOAPI

## Mô tả

Service này chuyển đổi dữ liệu Education Specification từ Liferay Headless API sang định dạng OOAPI (Open Education API) chuẩn.

## Tính năng

- ✅ Chuyển đổi Education Specification từ Liferay sang OOAPI
- ✅ Hỗ trợ pagination
- ✅ Xử lý picklist và localization
- ✅ Xử lý null values an toàn
- ✅ Lưu trữ metadata gốc trong ext field
- ✅ Reactive programming với Project Reactor

## Cấu trúc dự án

```
src/
├── main/
│   ├── java/
│   │   └── vn/edu/ctu/education_specification_gateway/
│   │       ├── config/
│   │       │   └── WebClientConfig.java
│   │       ├── controller/
│   │       │   └── EducationSpecificationController.java
│   │       ├── dto/
│   │       │   ├── liferay/
│   │       │   │   ├── LiferayEducationSpecification.java
│   │       │   │   ├── LiferayEducationSpecificationResponse.java
│   │       │   │   └── LiferayOrganization.java
│   │       │   └── ooapi/
│   │       │       ├── Code.java
│   │       │       ├── Consumer.java
│   │       │       ├── LocalizedString.java
│   │       │       ├── OOAPIEducationSpecification.java
│   │       │       ├── OOAPIEducationSpecificationResponse.java
│   │       │       ├── OOAPIStudyLoad.java
│   │       │       └── PrimaryCode.java
│   │       └── service/
│   │           ├── LiferayService.java
│   │           └── TransformService.java
│   └── resources/
│       └── application.yml
└── test/
    └── java/
        └── vn/edu/ctu/education_specification_gateway/
            └── service/
                └── TransformServiceTest.java
```

## API Endpoints

### GET /api/education-specifications
Lấy danh sách tất cả Education Specifications

**Response:**
```json
{
  "pageSize": 10,
  "pageNumber": 1,
  "hasPreviousPage": false,
  "hasNextPage": true,
  "totalPages": 8,
  "items": [
    {
      "educationSpecificationId": "123e4567-e89b-12d3-a456-426614174000",
      "primaryCode": {
        "codeType": "identifier",
        "code": "1001"
      },
      "otherCodes": [
        {
          "codeType": "liferayId",
          "code": "12345"
        }
      ],
      "educationSpecificationType": "program",
      "name": [
        {
          "language": "vi-VN",
          "value": "Công nghệ Hóa học"
        }
      ],
      "abbreviation": "CNHH",
      "formalDocument": "diploma",
      "level": "bachelor",
      "sector": "university_education",
      "levelOfQualification": "6",
      "fieldsOfStudy": "0732",
      "studyLoad": {
        "studyLoadUnit": "ects",
        "value": 180
      },
      "learningOutcomes": [
        [
          {
            "language": "vi-VN",
            "value": "Kiến thức chuyên sâu về công nghệ hóa học"
          }
        ]
      ],
      "link": "https://example.com",
      "organization": "org-456",
      "consumers": [],
      "validFrom": "2024-01-01",
      "validTo": "2028-12-31",
      "ext": {
        "educationSpecificationType": {
          "key": "program",
          "name": "Program"
        }
      }
    }
  ],
  "ext": {}
}
```

### GET /api/education-specifications/{id}
Lấy thông tin một Education Specification theo ID

**Response:** Tương tự item trong mảng items ở trên

## Mapping Chi tiết

Xem file [MAPPING.md](./MAPPING.md) để biết chi tiết về cách mapping từng trường.

## Key Features

### 1. Null Safety
- Tất cả DTO sử dụng `@JsonInclude(JsonInclude.Include.NON_NULL)`
- Các trường null sẽ không xuất hiện trong JSON response
- Xử lý an toàn khi Liferay trả về null values

### 2. Picklist Handling
Liferay picklists được chuyển đổi thông minh:
- **Type fields** (educationSpecificationType, level, sector, formalDocument): sử dụng `key`
- **levelOfQualification**: sử dụng `name` (thường là số)
- **studyLoad**: parse `name` thành integer

### 3. Extension Fields
Metadata gốc từ Liferay được lưu trong `ext` object:
```json
{
  "ext": {
    "formalDocument": {
      "key": "diploma",
      "name": "Diploma",
      "name_i18n": {
        "vi-VN": "Bằng tốt nghiệp",
        "en-GB": "Diploma"
      }
    }
  }
}
```

### 4. Reactive Programming
Service sử dụng Project Reactor:
- `Mono<T>`: Single value hoặc empty
- `Flux<T>`: Stream of values
- Non-blocking I/O
- Efficient resource utilization

## Configuration

File `application.yml`:
```yaml
liferay:
  base-url: http://localhost:8080
  api-version: v1.0
  
spring:
  application:
    name: education-specification-gateway
```

## Dependencies

```xml
<dependencies>
    <!-- Spring Boot WebFlux -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webflux</artifactId>
    </dependency>
    
    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
    </dependency>
    
    <!-- Testing -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
    
    <dependency>
        <groupId>io.projectreactor</groupId>
        <artifactId>reactor-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

## Running the Application

### Development
```bash
./mvnw spring-boot:run
```

### Testing
```bash
./mvnw test
```

### Building
```bash
./mvnw clean package
```

## Error Handling

Service xử lý các trường hợp lỗi:
- Invalid studyLoad values (không parse được thành số)
- Missing organization data
- Null picklist values
- Network errors khi gọi Liferay API

## Logging

Service sử dụng SLF4J với các log levels:
- **WARN**: Khi không parse được studyLoad value
- **ERROR**: Khi có lỗi nghiêm trọng
- **INFO**: Các thông tin chung về xử lý

## Future Enhancements

- [ ] Caching để giảm số lần gọi Liferay API
- [ ] Support thêm nhiều ngôn ngữ
- [ ] Batch processing cho large datasets
- [ ] GraphQL endpoint
- [ ] Metrics và monitoring
- [ ] API documentation với Swagger/OpenAPI

## OOAPI Compliance

Service tuân thủ [OOAPI v5 specification](https://open-education-api.github.io/specification/v5/docs.html) cho Education Specification endpoint.

## License

Copyright © 2025 Đại học Cần Thơ

## Contact

Để biết thêm thông tin, vui lòng liên hệ: [your-email@example.com]
