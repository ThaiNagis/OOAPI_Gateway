# 📚 Rooms OOAPI Gateway - API Documentation

## 🔗 Endpoints

### 1. Get All Rooms (OOAPI Format)

**Endpoint:** `GET /api/ooapi/rooms`

**URL:** http://localhost:9091/api/ooapi/rooms

**Description:** Lấy danh sách tất cả rooms theo chuẩn OOAPI (bao gồm geolocation nếu có)

**Response Example:**
```json
{
  "pageSize": 20,
  "pageNumber": 1,
  "hasPreviousPage": false,
  "hasNextPage": false,
  "totalPages": 1,
  "items": [
    {
      "roomId": "622a44a4-94b5-ab2c-32b2-a39fdc789e4d",
      "primaryCode": {
        "codeType": "identifier",
        "code": "103/C1"
      },
      "roomType": "Phòng học lý thuyết",
      "abbreviation": "103/C1",
      "name": [
        {
          "language": "vi-VN",
          "value": "P.103/C1"
        }
      ],
      "description": [
        {
          "language": "vi-VN",
          "value": "Phòng P.103/C1"
        }
      ],
      "totalSeats": 40,
      "availableSeats": 40,
      "floor": "1",
      "wing": "",
      "geolocation": {
        "latitude": 10.029933,
        "longitude": 105.768632
      },
      "building": "60198558-f7ad-67ec-ea32-dfe6ee0e6d36",
      "otherCodes": [
        {
          "codeType": "liferayId",
          "code": "41779"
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

### 2. Get Single Room by ID (OOAPI Format) ⭐

**Endpoint:** `GET /api/ooapi/rooms/{roomId}`

**URL:** 
- http://localhost:9091/api/ooapi/rooms/622a44a4-94b5-ab2c-32b2-a39fdc789e4d (UUID)
- http://localhost:9091/api/ooapi/rooms/41779 (Liferay ID)

**Description:** Lấy thông tin chi tiết của 1 room theo OOAPI (bao gồm geolocation)

**Path Parameters:**
- `roomId` (string, required) - Có thể là:
  - External Reference Code (UUID): `622a44a4-94b5-ab2c-32b2-a39fdc789e4d`
  - Hoặc Liferay Internal ID: `41779`

**Response Example:**
```json
{
  "roomId": "622a44a4-94b5-ab2c-32b2-a39fdc789e4d",
  "primaryCode": {
    "codeType": "identifier",
    "code": "103/C1"
  },
  "roomType": "Phòng học lý thuyết",
  "abbreviation": "103/C1",
  "name": [
    {
      "language": "vi-VN",
      "value": "P.103/C1"
    }
  ],
  "description": [
    {
      "language": "vi-VN",
      "value": "Phòng P.103/C1"
    }
  ],
  "totalSeats": 40,
  "availableSeats": 40,
  "floor": "1",
  "wing": "",
  "geolocation": {
    "latitude": 10.029933,
    "longitude": 105.768632
  },
  "otherCodes": [
    {
      "codeType": "liferayId",
      "code": "41779"
    }
  ],
  "building": "60198558-f7ad-67ec-ea32-dfe6ee0e6d36",
  "consumers": [],
  "ext": {}
}
```

---

### 3. Debug - Get All Rooms (Liferay Raw)

**Endpoint:** `GET /api/debug/liferay/rooms`

**URL:** http://localhost:9091/api/debug/liferay/rooms

**Description:** Xem dữ liệu gốc từ Liferay (để debug)

---

### 4. Debug - Get Single Room (Liferay Raw)

**Endpoint:** `GET /api/debug/liferay/rooms/{roomId}`

**URL:** 
- http://localhost:9091/api/debug/liferay/rooms/41779
- http://localhost:9091/api/debug/liferay/rooms/622a44a4-94b5-ab2c-32b2-a39fdc789e4d

**Description:** Xem dữ liệu gốc của 1 room từ Liferay (để debug)

---

## 📊 Field Mapping (Liferay → OOAPI)

| Liferay Field | OOAPI Field | Type | Notes |
|--------------|-------------|------|-------|
| `externalReferenceCode` | `roomId` | string (UUID) | Primary identifier |
| `roomID` | `primaryCode.code` | string | Room code (e.g., "103/C1") |
| - | `primaryCode.codeType` | string | Always "identifier" |
| `name` | `name[0].value` | string | Room name |
| - | `name[0].language` | string | Always "vi-VN" |
| - | `description[0].value` | string | Auto-generated from name |
| - | `description[0].language` | string | Always "vi-VN" |
| `roomType.name` | `roomType` | string | Type of room |
| `abbreviation` | `abbreviation` | string | Short name |
| `totalSeats` | `totalSeats` | integer | Total seats |
| `availableSeats` | `availableSeats` | integer | Available seats |
| `floor` | `floor` | string | Floor number |
| `wing` | `wing` | string | Wing/section |
| `r_rooms_c_buildingERC` | `building` | string (UUID) | Building reference |
| `r_rooms_c_geolocationERC` | - | string (UUID) | Geolocation reference (used to fetch) ⭐ |
| → `geolocation.latitude` | `geolocation.latitude` | double | Latitude từ API geolocation ⭐ |
| → `geolocation.longitude` | `geolocation.longitude` | double | Longitude từ API geolocation ⭐ |
| `id` | `otherCodes[0].code` | string | Liferay internal ID |
| - | `otherCodes[0].codeType` | string | Always "liferayId" |
| - | `consumers` | array | Empty array |
| - | `ext` | object | Empty object |

**📍 Geolocation Processing:**
- Nếu room có `r_rooms_c_geolocationERC`, hệ thống sẽ tự động gọi API:
  - `GET /o/c/geolocations/{geolocationERC}`
- Lấy `latitude` và `longitude` từ response
- Nếu không có geolocation hoặc API lỗi, trường `geolocation` sẽ là `null`

---

## 🧪 Testing

### Using PowerShell Script:
```powershell
.\test-api.ps1
```

### Using curl:
```bash
# Get all rooms (with geolocation)
curl http://localhost:9091/api/ooapi/rooms

# Get single room by UUID (with geolocation)
curl http://localhost:9091/api/ooapi/rooms/622a44a4-94b5-ab2c-32b2-a39fdc789e4d

# Get single room by Liferay ID (with geolocation)
curl http://localhost:9091/api/ooapi/rooms/41779
```

### Using Browser:
- List all rooms: http://localhost:9091/api/ooapi/rooms
- Get room by ID: http://localhost:9091/api/ooapi/rooms/41779

---

## 🔧 Configuration

File: `src/main/resources/application.yml`

```yaml
server:
  port: 9091

liferay:
  base-url: http://localhost:8080
  auth:
    username: test@liferay.com
    password: 123
```

---

## 📝 Liferay Setup Requirements

Để geolocation hoạt động, bạn cần:

1. **Tạo Object "Geolocation" trong Liferay** với các trường:
   - `latitude` (Decimal)
   - `longitude` (Decimal)
   - `name` (Text)
   - `description` (Text)

2. **Tạo Relationship** giữa Room và Geolocation:
   - One-to-Many: `rooms` → `geolocations`
   - Field name: `r_rooms_c_geolocation`

3. **Gán geolocation cho room** trong Liferay:
   - Mỗi room có thể link với 1 geolocation
   - Hệ thống tự động lấy thông tin tọa độ

---

## ⚠️ Error Handling

### Geolocation not found
- Nếu `geolocationERC` không hợp lệ, `geolocation` sẽ là `null`
- Log level DEBUG sẽ ghi: "Geolocation {id} not found, returning empty"

### 404 Not Found
Room không tồn tại với ID đã cho

### 500 Internal Server Error
Lỗi kết nối với Liferay hoặc lỗi xử lý dữ liệu

### Connection Refused
Server chưa được khởi động. Chạy: `.\mvnw.cmd spring-boot:run`
