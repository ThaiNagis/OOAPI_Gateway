# API Documentation - Academic Sessions Gateway

## Base URL
```
http://localhost:9010/api/ooapi
```

---

## Endpoints

### 1. GET /academic-sessions
Lấy danh sách tất cả academic sessions (học kỳ).

**Query Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `primaryCode` | string | No | Filter theo mã học kỳ |
| `pageSize` | integer | No | Số items/trang (default: 20) |
| `pageNumber` | integer | No | Số trang (default: 1) |
| `consumer` | string | No | Filter theo consumer key |
| `academicSessionType` | string | No | Filter theo loại (semester, year, etc.) |
| `parent` | string | No | Filter theo parent session |
| `year` | string | No | Filter theo năm |
| `sort` | string | No | Sắp xếp (name, startDate, etc.) |

**Example Request:**
```bash
GET http://localhost:9010/api/ooapi/academic-sessions?pageSize=10&year=2024
```

**Example Response:**
```json
{
  "pageSize": 10,
  "pageNumber": 1,
  "totalPages": 5,
  "hasNextPage": true,
  "hasPreviousPage": false,
  "items": [
    {
      "academicSessionId": "02570621-9deb-5c56-1e02-0b678064dfdd",
      "primaryCode": {"codeType": "identifier", "code": "HK1-2024"},
      "academicSessionType": "semester",
      "name": [{"language": "vi-VN", "value": "Học kỳ 1 năm 2024"}],
      "startDate": "2024-09-01",
      "endDate": "2025-01-15",
      "year": "2024",
      "parent": null
    }
  ]
}
```

---

### 2. GET /academic-sessions/{academicSessionId}
Lấy chi tiết một academic session.

**Path Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `academicSessionId` | string | Yes | ID hoặc ERC của academic session |

**Example Request:**
```bash
GET http://localhost:9010/api/ooapi/academic-sessions/38716
GET http://localhost:9010/api/ooapi/academic-sessions/02570621-9deb-5c56-1e02-0b678064dfdd
```

**Example Response:**
```json
{
  "academicSessionId": "02570621-9deb-5c56-1e02-0b678064dfdd",
  "primaryCode": {"codeType": "identifier", "code": "HK1-2024"},
  "academicSessionType": "semester",
  "name": [{"language": "vi-VN", "value": "Học kỳ 1 năm 2024"}],
  "abbreviation": "HK1",
  "description": [{"language": "vi-VN", "value": "Học kỳ 1 năm học 2024-2025"}],
  "startDate": "2024-09-01",
  "endDate": "2025-01-15",
  "year": "2024",
  "parent": null,
  "ext": {}
}
```

---

### 3. GET /academic-sessions/{academicSessionId}/offerings ⭐ **NEW**
Lấy danh sách offerings (chương trình học) của một academic session.

**Path Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `academicSessionId` | string | Yes | ID hoặc ERC của academic session |

**Query Parameters:**
| Parameter | Type | Required | Default | Description |
|-----------|------|----------|---------|-------------|
| `relationshipKey` | string | No | `1b7f5b39-...` | Key để lấy offerings từ Liferay |
| `pageSize` | integer | No | - | Số items/trang (10, 20, 50, 100, 250) |
| `pageNumber` | integer | No | 1 | Số trang |
| `consumer` | string | No | - | Filter theo consumer key |
| `q` | string | No | - | Tìm kiếm theo name/abbreviation/description |
| `teachingLanguage` | string | No | - | Filter theo ngôn ngữ giảng dạy |
| `offeringType` | string | No | - | Filter theo loại: `program`, `course`, `component` |
| `resultExpected` | boolean | No | - | Filter theo kết quả mong đợi |
| `since` | string | No | - | Offerings bắt đầu từ ngày (yyyy-MM-dd) |
| `until` | string | No | - | Offerings kết thúc đến ngày (yyyy-MM-dd) |
| `sort` | string | No | - | Sắp xếp (name, -startDate, etc.) |

**Example Requests:**
```bash
# Lấy tất cả offerings
GET http://localhost:9010/api/ooapi/academic-sessions/38716/offerings

# Filter component offerings
GET http://localhost:9010/api/ooapi/academic-sessions/38716/offerings?offeringType=component

# Tìm kiếm "CT103"
GET http://localhost:9010/api/ooapi/academic-sessions/38716/offerings?q=CT103

# Filter theo ngôn ngữ và loại
GET http://localhost:9010/api/ooapi/academic-sessions/38716/offerings?teachingLanguage=vi-VN&offeringType=component

# Pagination
GET http://localhost:9010/api/ooapi/academic-sessions/38716/offerings?pageSize=20&pageNumber=2
```

**Example Response - Program Offering:**
```json
{
  "pageSize": 20,
  "pageNumber": 1,
  "totalPages": 1,
  "hasNextPage": false,
  "hasPreviousPage": false,
  "items": [
    {
      "offeringId": "b3bd3218-0b3b-1206-8c61-a3e32ab521a2",
      "primaryCode": {"codeType": "identifier", "code": "CNTT2024"},
      "offeringType": "program",
      "academicSession": "02570621-9deb-5c56-1e02-0b678064dfdd",
      "name": [{"language": "vi-VN", "value": "Chương trình Công nghệ thông tin"}],
      "abbreviation": "CNTT",
      "teachingLanguage": "vi-VN",
      "startDate": "2024-09-01",
      "endDate": "2028-06-30",
      "program": "b3bd3218-0b3b-1206-8c61-a3e32ab521a2",
      "organization": "23dc2206-3608-6edf-7783-3c3086e98f78",
      "addresses": [...],
      "priceInformation": [...]
    }
  ]
}
```

**Example Response - Course Offering:**
```json
{
  "items": [
    {
      "offeringId": "03827bda-da84-da04-e164-0117fe947678",
      "offeringType": "course",
      "academicSession": "02570621-9deb-5c56-1e02-0b678064dfdd",
      "name": [{"language": "vi-VN", "value": "Lập trình hướng đối tượng"}],
      "course": "03827bda-da84-da04-e164-0117fe947678",
      "programOffering": "b3bd3218-0b3b-1206-8c61-a3e32ab521a2",
      "organization": "23dc2206-3608-6edf-7783-3c3086e98f78",
      "addresses": [...],
      "priceInformation": [...]
    }
  ]
}
```

**Example Response - Component Offering:**
```json
{
  "items": [
    {
      "offeringId": "f1bb41f3-920f-8e52-bb00-5ce234330a9e",
      "primaryCode": {"codeType": "identifier", "code": "TH CT103"},
      "offeringType": "component",
      "academicSession": "02570621-9deb-5c56-1e02-0b678064dfdd",
      "name": [{"language": "vi-VN", "value": "TH CT103"}],
      "abbreviation": "TH",
      "description": [{"language": "vi-VN", "value": "TH"}],
      "teachingLanguage": "Lập trình cấu trúc",
      "modeOfDelivery": ["situated"],
      "maxNumberStudents": 40,
      "enrolledNumberStudents": 40,
      "pendingNumberStudents": 0,
      "minNumberStudents": 40,
      "resultExpected": true,
      "resultValueType": "Dso",
      "startDate": "2021-07-08",
      "endDate": "2025-04-25",
      "enrollStartDate": "2021-05-04",
      "enrollEndDate": "2026-01-05",
      "component": "e6b37856-4bc9-7c66-975e-122d92189688",
      "courseOffering": "f1bb41f3-920f-8e52-bb00-5ce234330a9e",
      "organization": "23dc2206-3608-6edf-7783-3c3086e98f78",
      "room": [
        {
          "roomId": "e8ec6323-d4b9-49d0-5b5d-0a05f1c41ad6",
          "primaryCode": {"codeType": "roomCode", "code": "qwi124"},
          "abbreviation": "DI",
          "name": [{"language": "vi-VN", "value": "Phòng máy 101"}],
          "description": [{"language": "vi-VN", "value": "DI"}],
          "roomType": "computerRoom",
          "totalSeats": 40,
          "availableSeats": 40,
          "floor": "1",
          "wing": "1",
          "geolocation": {
            "latitude": 10.029981,
            "longitude": 105.768084
          },
          "building": "a5b6641c-9c86-c5c9-33b1-55e69ddd436e",
          "ext": {}
        }
      ],
      "addresses": [
        {
          "addressType": "postal",
          "street": "Đường 3/2",
          "streetNumber": "168",
          "city": "Cần Thơ",
          "postalCode": "90000",
          "countryCode": "VN",
          "geolocation": {
            "latitude": 10.029981,
            "longitude": 105.768084
          },
          "ext": {}
        }
      ],
      "priceInformation": [
        {
          "costType": "tuition",
          "amount": 6000000,
          "currency": "VND",
          "displayAmount": [{"language": "vi-VN", "value": "6.000.000 VND"}],
          "ext": {}
        }
      ],
      "otherCodes": [
        {"codeType": "identifier", "code": "TH CT103"},
        {"codeType": "otherCode", "code": "qwt"}
      ],
      "consumers": [],
      "ext": {}
    }
  ]
}
```

---

## Debug Endpoints

### GET /debug/liferay-academic-sessions
Xem dữ liệu gốc từ Liferay API cho academic sessions.

```bash
GET http://localhost:9010/api/debug/liferay-academic-sessions
```

### GET /debug/liferay-offerings/{academicSessionId}/{relationshipKey}
Xem dữ liệu gốc từ Liferay API cho offerings.

```bash
GET http://localhost:9010/api/debug/liferay-offerings/38716/1b7f5b39-06e0-ec5b-0486-8148aac31c8a
```

---

## Data Model - Offering Types

### Program Offering
```
program ─── organization
```
**Fields:** `program`, `organization`, `addresses`, `priceInformation`

### Course Offering
```
course ─── programOffering ─── organization
```
**Fields:** `course`, `programOffering`, `organization`, `addresses`, `priceInformation`

### Component Offering
```
component ─── courseOffering ─── organization
         └─── room[] (with geolocation)
```
**Fields:** `component`, `courseOffering`, `organization`, `room[]`, `addresses`, `priceInformation`

---

## Error Handling

**404 Not Found:**
```json
{
  "timestamp": "2025-11-22T12:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Academic session not found"
}
```

**500 Internal Server Error:**
```json
{
  "timestamp": "2025-11-22T12:00:00Z",
  "status": 500,
  "error": "Internal Server Error",
  "message": "Failed to fetch data from Liferay"
}
```

---

## Authentication
Hiện tại API sử dụng Basic Auth để gọi Liferay backend:
- Username: `test@liferay.com`
- Password: `123`

Cấu hình trong `application.yaml`:
```yaml
liferay:
  auth:
    username: test@liferay.com
    password: 123
```

---

## Actuator Endpoints
Management endpoints tại `/actuator`:
- `/actuator/health` - Health check
- `/actuator/info` - Application info
- `/actuator/metrics` - Metrics
- `/actuator/env` - Environment variables

---

**Version:** 0.0.1-SNAPSHOT  
**Last Updated:** 2025-11-22  
**Port:** 9010
