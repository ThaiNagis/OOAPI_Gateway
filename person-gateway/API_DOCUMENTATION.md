# OOAPI Person Gateway - API Documentation

## Endpoint: GET /persons

**URL**: `http://localhost:9101/api/ooapi/persons`

API này chuẩn hóa dữ liệu từ Liferay Headless API (`/o/c/personses`) sang định dạng OOAPI chuẩn quốc tế.

---

## Query Parameters

| Parameter | Type | Required | Description | Example |
|-----------|------|----------|-------------|---------|
| `primaryCode` | string | No | Lọc theo mã định danh chính (personId) | `B2110941` |
| `pageSize` | integer | No | Số lượng items mỗi trang (mặc định: 10) | `20` |
| `pageNumber` | integer | No | Số trang (bắt đầu từ 1) | `1` |
| `consumer` | string | No | Consumer key để lọc | `x-test-consumer` |
| `q` | string | No | Tìm kiếm theo tên (givenName, surname, displayName) | `Khoa` |
| `affiliations` | string | No | Lọc theo loại affiliation | `student`, `employee`, `guest` |
| `sort` | string | No | Sắp xếp kết quả | `surname`, `-givenName` (dấu `-` = descending) |

---

## Ví dụ Requests

### 1. Lấy tất cả persons (mặc định)
```http
GET http://localhost:9101/api/ooapi/persons
```

### 2. Lấy 20 persons đầu tiên
```http
GET http://localhost:9101/api/ooapi/persons?pageSize=20&pageNumber=1
```

### 3. Lọc theo primaryCode
```http
GET http://localhost:9101/api/ooapi/persons?primaryCode=B2110941
```

### 4. Tìm kiếm theo tên
```http
GET http://localhost:9101/api/ooapi/persons?q=Khoa
```

### 5. Lọc sinh viên và sắp xếp theo họ
```http
GET http://localhost:9101/api/ooapi/persons?affiliations=student&sort=surname
```

### 6. Kết hợp nhiều tham số
```http
GET http://localhost:9101/api/ooapi/persons?pageSize=10&pageNumber=1&affiliations=student&sort=surname&q=Nguyen
```

---

## Response Format (OOAPI Standard)

```json
{
  "pageSize": 10,
  "pageNumber": 1,
  "hasPreviousPage": false,
  "hasNextPage": true,
  "totalPages": 8,
  "items": [
    {
      "personId": "c9190ef0-7ebf-b885-7e27-139d5ee2ccdb",
      "primaryCode": {
        "codeType": "identifier",
        "code": "B2110941"
      },
      "givenName": "Khoa",
      "surnamePrefix": "Khoa Nguyen",
      "surname": "Nguyễn",
      "displayName": "Nguyễn Hoàng Kim Khoa",
      "initials": "no",
      "activeEnrollment": true,
      "dateOfBirth": "2003-02-14",
      "cityOfBirth": "Cần Thơ",
      "countryOfBirth": "VN",
      "nationality": "VN",
      "affiliations": ["student"],
      "mail": "KHoa@gmail.com",
      "secondaryMail": "KHoaNguyen@gmail.com",
      "telephoneNumber": "0352552486",
      "mobileNumber": "0123",
      "gender": "F",
      "titlePrefix": "no",
      "titleSuffix": "no",
      "office": "no1",
      "address": {
        "addressType": "permanent",
        "street": "Đồng khởi",
        "streetNumber": "1",
        "additional": [
          {
            "language": "vi-VN",
            "value": "Hẻm cuối đường Đồng khởi"
          }
        ],
        "postalCode": "DK_VN",
        "city": "Can THơ",
        "countryCode": "65",
        "geolocation": {
          "latitude": 10.123,
          "longitude": 105.456
        },
        "ext": {}
      },
      "ICEName": "no2",
      "ICEPhoneNumber": "no3",
      "ICERelation": "no4",
      "otherCodes": [
        {
          "codeType": "legacy",
          "code": "qwu"
        },
        {
          "codeType": "liferayId",
          "code": "38591"
        }
      ],
      "consumers": [],
      "ext": {}
    }
  ],
  "ext": {}
}
```

---

## Ánh xạ từ Liferay sang OOAPI

### Liferay Headless API Structure
```
/o/c/personses → Danh sách persons
/o/c/personses/{id}/addresses → Addresses của person
/o/c/addresses/{id}/geolocations → Geolocation của address
```

### Mapping Fields

| Liferay Field | OOAPI Field | Notes |
|---------------|-------------|-------|
| `externalReferenceCode` | `personId` | UUID |
| `personId` | `primaryCode.code` | Mã sinh viên |
| `givenName` | `givenName` | Tên |
| `surname` | `surname` | Họ |
| `surnamePrefix` | `surnamePrefix` | Tên đệm |
| `displayName` | `displayName` | Tên hiển thị |
| `dateOfBirth` | `dateOfBirth` | Định dạng yyyy-MM-dd |
| `affiliations.key` | `affiliations[]` | Convert object → array |
| `gender.key` | `gender` | F/M/X |
| `addresses[0]` | `address` | Chỉ lấy address đầu tiên |
| `geolocations[0]` | `address.geolocation` | Coordinates |

---

## Đặc điểm Implementation

1. **Reactive Programming**: Sử dụng Spring WebFlux với Mono/Flux
2. **Nested API Calls**: 
   - Gọi `/o/c/personses` để lấy danh sách persons
   - Với mỗi person, gọi `/o/c/personses/{id}/addresses`
   - Với mỗi address, gọi `/o/c/addresses/{id}/geolocations`
3. **Data Transformation**: 
   - Transform từ Liferay format sang OOAPI format
   - Xử lý các trường nested và array
4. **Error Handling**: Graceful fallback nếu API call thất bại

---

## Testing

### Start Application
```bash
mvn spring-boot:run
```

### Test với curl
```bash
# Test basic
curl http://localhost:9101/api/ooapi/persons

# Test với pagination
curl "http://localhost:9101/api/ooapi/persons?pageSize=20&pageNumber=1"

# Test với filter
curl "http://localhost:9101/api/ooapi/persons?primaryCode=B2110941"

# Test với search
curl "http://localhost:9101/api/ooapi/persons?q=Khoa"
```

### Test với Postman/Insomnia
Import URL: `http://localhost:9101/api/ooapi/persons` với các query parameters tùy chọn.

---

## Technical Stack

- **Framework**: Spring Boot 3.x + WebFlux
- **Language**: Java 17+
- **HTTP Client**: WebClient (reactive)
- **Data Mapping**: Lombok + Jackson
- **Source**: Liferay Headless API
- **Target**: OOAPI v5 Standard

---

---

## POST /persons - Create New Person

### Endpoint
```
POST http://localhost:9101/api/ooapi/persons
Content-Type: application/json
```

### Request Body (OOAPI Format)

#### Required Fields
- `primaryCode` (object): Primary identifier
  - `codeType`: "identifier"
  - `code`: Student/employee ID
- `givenName` (string): First name (max 256 chars)
- `surname` (string): Family name (max 256 chars)
- `displayName` (string): Display name (max 256 chars)
- `activeEnrollment` (boolean): Enrollment status
- `affiliations` (array): Must contain at least one of: "student", "employee", "guest"
- `mail` (string): Primary email address

#### Optional Fields
- `surnamePrefix`: Prefix of family name
- `initials`: Person's initials
- `dateOfBirth`: Date in RFC3339 format (yyyy-MM-dd)
- `cityOfBirth`, `countryOfBirth`, `nationality`: Birth info
- `dateOfNationality`: Date of nationality
- `secondaryMail`, `telephoneNumber`, `mobileNumber`: Contact info
- `photoSocial`, `photoOfficial`: Photo URIs
- `gender`: "M", "F", "U", "X"
- `titlePrefix`, `titleSuffix`: Academic titles
- `office`: Office location
- `address`: Full address object (see below)
- `ICEName`, `ICEPhoneNumber`, `ICERelation`: Emergency contact
- `languageOfChoice`: Language preferences (RFC3066)
- `otherCodes`: Additional identifiers
- `consumers`: Consumer-specific data
- `ext`: Extension attributes

### Example Request

```json
{
  "primaryCode": {
    "codeType": "identifier",
    "code": "B2110999"
  },
  "givenName": "John",
  "surnamePrefix": "van",
  "surname": "Doe",
  "displayName": "John van Doe",
  "initials": "JD",
  "activeEnrollment": true,
  "dateOfBirth": "2003-05-15",
  "cityOfBirth": "Can Tho",
  "countryOfBirth": "VN",
  "nationality": "VN",
  "affiliations": ["student"],
  "mail": "john.doe@student.ctu.edu.vn",
  "secondaryMail": "john.personal@gmail.com",
  "telephoneNumber": "+84 123 456 789",
  "mobileNumber": "+84 987 654 321",
  "gender": "M",
  "titlePrefix": "Mr",
  "office": "Room 101",
  "address": {
    "addressType": "postal",
    "street": "3/2 Street",
    "streetNumber": "123",
    "additional": [
      {
        "language": "vi-VN",
        "value": "Near central market"
      }
    ],
    "postalCode": "900000",
    "city": "Can Tho",
    "countryCode": "VN",
    "geolocation": {
      "latitude": 10.0341,
      "longitude": 105.7278
    }
  },
  "ICEName": "Jane Doe",
  "ICEPhoneNumber": "+84 912 345 678",
  "ICERelation": "parent"
}
```

### Response: 201 Created

```json
{
  "personId": "123e4567-e89b-12d3-a456-426614174000",
  "message": [
    {
      "language": "en-GB",
      "value": "Person created successfully with ID: B2110999"
    },
    {
      "language": "vi-VN",
      "value": "Tạo người dùng thành công với mã: B2110999"
    }
  ],
  "redirect": null
}
```

### Response: 400 Bad Request

```json
{
  "status": "400",
  "title": "Bad Request",
  "detail": "givenName is required"
}
```

### Implementation Flow

1. **Validate Request**: Check required fields
2. **Transform to Liferay Format**: OOAPI → Liferay Person schema
3. **Create Person**: POST to `/o/c/personses`
4. **Create Address** (if provided): POST to `/o/c/personses/{id}/addresses`
5. **Create Geolocation** (if provided): POST to `/o/c/addresses/{id}/geolocations`
6. **Return Response**: OOAPI 201 Created with personId

### Field Transformations

| OOAPI Field | Liferay Field | Transformation |
|-------------|---------------|----------------|
| `primaryCode.code` | `personId` | Direct mapping |
| `affiliations[]` | `affiliations{key,name}` | Array → Object |
| `gender` | `gender{key,name}` | String → Object |
| `dateOfBirth` | `dateOfBirth` | "yyyy-MM-dd" → "yyyy-MM-ddT00:00:00.000Z" |
| `address` | Separate API call | POST to `/addresses` endpoint |
| `address.geolocation` | Separate API call | POST to `/geolocations` endpoint |

### Testing with curl

```bash
# Create a new person
curl -X POST http://localhost:9101/api/ooapi/persons \
  -H "Content-Type: application/json" \
  -d '{
    "primaryCode": {"codeType": "identifier", "code": "B2110999"},
    "givenName": "John",
    "surname": "Doe",
    "displayName": "John Doe",
    "activeEnrollment": true,
    "affiliations": ["student"],
    "mail": "john.doe@example.com"
  }'
```

### Validation Rules

1. **Required Fields**: All required fields must be present and non-empty
2. **Affiliations**: Must be one of: "student", "employee", "guest"
3. **Gender**: Must be one of: "M", "F", "U", "X" (if provided)
4. **Date Format**: Must be RFC3339 compliant (yyyy-MM-dd)
5. **Email**: Must be valid email format

---

## Notes

1. **Pagination**: Liferay sử dụng `page` (1-indexed), OOAPI sử dụng `pageNumber` (1-indexed) - tương thích!
2. **Authentication**: Sử dụng Basic Auth với credentials từ `application.yml`
3. **Performance**: API gọi nested có thể chậm với dataset lớn - consider caching trong tương lai
4. **Consumer Parameter**: Hiện tại được thêm vào response nhưng chưa filter ở Liferay level
5. **Nested Creates**: Address và Geolocation được tạo tự động nếu có trong request
6. **Transaction**: Hiện tại không có rollback - nếu address/geo fail, person vẫn được tạo
