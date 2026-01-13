# Association OOAPI Gateway

Gateway chuyển đổi Liferay Headless API sang chuẩn OOAPI cho Association.

## 📁 Cấu trúc dự án

```
association-gateway/
├── config/
│   └── WebClientConfig.java           # Cấu hình WebClient
├── controller/
│   └── AssociationController.java     # REST endpoint
├── dto/
│   ├── liferay/                       # DTOs cho Liferay API
│   │   ├── LiferayAssociationDTO.java
│   │   ├── LiferayProgramResultDTO.java
│   │   ├── LiferayCourseResultDTO.java
│   │   ├── LiferayComponentResultDTO.java
│   │   └── LiferayResultResponse.java
│   └── ooapi/                         # DTOs chuẩn OOAPI
│       ├── AssociationResponse.java
│       ├── Result.java
│       └── Consumer.java
├── service/
│   ├── LiferayService.java            # Giao tiếp với Liferay API
│   ├── TransformService.java          # Chuẩn hóa dữ liệu
│   └── AssociationService.java        # Điều phối chính
└── resources/
    └── application.yml                # Cấu hình
```

## 🔄 Luồng xử lý

1. **Nhận request**: `GET /associations/{associationId}`
2. **Gọi Liferay API**: `http://localhost:8080/o/c/associations/{associationId}`
3. **Phân loại theo associationType**:
   - `programOfferingAssociation` → gọi `/programResult`
   - `CourseOfferingAssociation` → gọi `/courseResult`
   - `componentOfferingAssociation` → gọi `/componentResult`
4. **Chuẩn hóa dữ liệu** sang format OOAPI
5. **Trả về JSON** theo chuẩn OOAPI

## 📝 Result Structure theo Association Type

### programOfferingAssociation
```json
{
  "state": "completed",
  "pass": "passed",
  "comment": "...",
  "score": "9",
  "resultDate": "2026-06-06",
  "ext": {},
  "studyLoad": "156"
}
```

### CourseOfferingAssociation
```json
{
  "state": "inProgress",
  "pass": "passed",
  "comment": "...",
  "score": "3",
  "resultDate": "2025-06-06",
  "ext": {},
  "studyLoad": "3"
}
```

### componentOfferingAssociation
```json
{
  "state": "inProgress",
  "pass": "passed",
  "comment": "...",
  "score": "3",
  "resultDate": "2026-06-06",
  "ext": {},
  "weight": 3
}
```

## ⚙️ Cấu hình (application.yml)

```yaml
server:
  port: 9091

spring:
  application:
    name: association-ooapi-gateway

liferay:
  base-url: http://localhost:8080
  auth:
    username: test@liferay.com
    password: 123

logging:
  level:
    root: INFO
    vn.edu.ctu.association_gateway: DEBUG
```

## 🚀 Chạy ứng dụng

```bash
# Build
mvn clean package

# Run
mvn spring-boot:run
```

## 📡 API Endpoint

### GET /associations/{associationId}

**Request:**
```
GET http://localhost:9091/associations/44015
```

**Response (OOAPI format):**
```json
{
  "associationId": "LK_course",
  "associationType": "CourseOfferingAssociation",
  "role": "teachingAssistant",
  "state": "completed",
  "remoteState": "postponed",
  "consumers": null,
  "ext": {},
  "result": {
    "state": "inProgress",
    "pass": "passed",
    "comment": "Cấu trúc dữ liệu",
    "score": "3",
    "resultDate": "2025-06-06",
    "ext": {},
    "studyLoad": "3"
  },
  "person": "650801df-f4dd-43da-4efa-c954050b8c07",
  "offering": "f70bb3f6-2844-6582-f2b9-072f70715936"
}
```

## 🏗️ Kiến trúc Services

### LiferayService
- Chịu trách nhiệm giao tiếp với Liferay Headless API
- Xử lý authentication (Basic Auth)
- Gọi các endpoint: association, programResult, courseResult, componentResult

### TransformService
- Chuyển đổi dữ liệu từ Liferay format sang OOAPI format
- Extract key từ Map objects
- Format date theo chuẩn ISO (yyyy-MM-dd)

### AssociationService
- Điều phối giữa LiferayService và TransformService
- Logic phân loại theo association type
- Xử lý flow chính của request

## 📦 Dependencies

- Spring Boot 3.5.7
- Spring WebFlux (Reactive)
- Lombok
- Jackson (JSON processing)

## ✅ Tính năng

- ✅ Hỗ trợ 3 loại association: Program, Course, Component
- ✅ Tự động phân loại và lấy result tương ứng
- ✅ Chuẩn hóa dữ liệu sang format OOAPI
- ✅ Basic Authentication với Liferay
- ✅ Reactive programming với WebFlux
- ✅ Logging chi tiết cho debugging
