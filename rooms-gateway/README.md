# 🏢 Rooms OOAPI Gateway

Gateway chuyển đổi Liferay Headless API sang chuẩn OOAPI (Open Education API) cho Rooms, bao gồm hỗ trợ Geolocation.

---

## 🚀 Quick Start

### 1. Khởi động server
```powershell
.\mvnw.cmd spring-boot:run
```

### 2. Truy cập API
- **OOAPI (chuẩn):** http://localhost:9091/api/ooapi/rooms
- **OOAPI (chi tiết):** http://localhost:9091/api/ooapi/rooms/{roomId}

---

## 📋 Yêu cầu

- **Java 17+**
- **Maven 3.6+**
- **Liferay** đang chạy tại `http://localhost:8080`
- **(Optional)** Geolocation object đã được setup trong Liferay

---

## 📚 Tài liệu

| File | Mô tả |
|------|-------|
| [API_DOCS.md](API_DOCS.md) | Tài liệu API đầy đủ, field mapping |
| [GEOLOCATION_SETUP.md](GEOLOCATION_SETUP.md) | Hướng dẫn setup geolocation trong Liferay |
| [QUICKSTART.md](QUICKSTART.md) | Hướng dẫn chạy nhanh |
| [HELP.md](HELP.md) | Troubleshooting & FAQs |

---

## 🔗 API Endpoints

### OOAPI (Chuẩn hóa)

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| GET | `/api/ooapi/rooms` | Danh sách rooms (OOAPI format) |
| GET | `/api/ooapi/rooms/{roomId}` | Chi tiết 1 room (OOAPI format) |

### Debug (Liferay Raw)

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| GET | `/api/debug/liferay/rooms` | Danh sách rooms (Liferay raw) |
| GET | `/api/debug/liferay/rooms/{roomId}` | Chi tiết 1 room (Liferay raw) |

---

## 📊 Response OOAPI Mẫu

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

## 🌍 Geolocation Support

Hệ thống tự động lấy thông tin tọa độ (latitude, longitude) từ Liferay:

1. **Room có relationship với Geolocation** → Geolocation được hiển thị
2. **Room không có geolocation** → `geolocation: null`

### Setup Geolocation

```powershell
# 1. Tạo geolocations trong Liferay
.\create-geolocations.ps1

# 2. Gán geolocation cho room
.\assign-geolocation.ps1 -RoomId "41779" -GeolocationERC "abc-123-xyz"

# 3. Test API
Start-Process "http://localhost:9091/api/ooapi/rooms/41779"
```

Chi tiết: [GEOLOCATION_SETUP.md](GEOLOCATION_SETUP.md)

---

## 🧪 Testing

### Script PowerShell
```powershell
# Test tất cả endpoints
.\test-api.ps1
```

### Browser
- http://localhost:9091/api/ooapi/rooms
- http://localhost:9091/api/ooapi/rooms/41779

### cURL
```bash
curl http://localhost:9091/api/ooapi/rooms
curl http://localhost:9091/api/ooapi/rooms/41779
```

---

## ⚙️ Configuration

File: `src/main/resources/application.yml`

```yaml
server:
  port: 9091

liferay:
  base-url: http://localhost:8080
  auth:
    username: test@liferay.com  # Đổi theo Liferay của bạn
    password: 123                 # Đổi theo password
```

---

## 📁 Cấu trúc Project

```
rooms-gateway/
├── src/main/java/vn/edu/ctu/rooms_gateway/
│   ├── RoomsGatewayApplication.java
│   ├── config/
│   │   └── WebClientConfig.java          # WebClient + Basic Auth
│   ├── controller/
│   │   └── RoomsController.java          # REST endpoints
│   ├── dto/
│   │   ├── liferay/
│   │   │   ├── LiferayRoom.java
│   │   │   ├── LiferayRoomResponse.java
│   │   │   └── LiferayGeolocation.java   # ⭐ Geolocation DTO
│   │   └── ooapi/
│   │       ├── OOAPIRoom.java
│   │       ├── OOAPIRoomResponse.java
│   │       ├── PrimaryCode.java
│   │       ├── LocalizedString.java
│   │       ├── Geolocation.java          # ⭐ OOAPI Geolocation
│   │       ├── Code.java
│   │       └── Consumer.java
│   └── service/
│       ├── LiferayService.java           # Gọi Liferay API
│       └── TransformService.java         # Transform Liferay → OOAPI
├── src/main/resources/
│   └── application.yml
├── scripts/
│   ├── create-geolocations.ps1           # ⭐ Tạo geolocation
│   ├── assign-geolocation.ps1            # ⭐ Gán geolocation
│   ├── test-api.ps1                      # Test API
│   └── start.ps1                         # Start server
├── API_DOCS.md                           # API documentation
├── GEOLOCATION_SETUP.md                  # ⭐ Geolocation guide
├── QUICKSTART.md                         # Quick start guide
└── README.md                             # This file
```

---

## 🎯 Features

✅ Chuyển đổi Liferay Headless API → OOAPI chuẩn  
✅ Hỗ trợ pagination (pageSize, pageNumber, hasNext/PreviousPage)  
✅ Tự động lấy geolocation từ relationship  
✅ Reactive programming với WebFlux  
✅ Basic Authentication với Liferay  
✅ Error handling & logging  
✅ Field mapping chi tiết  
✅ Multi-language support (vi-VN)  
✅ Scripts hỗ trợ PowerShell  

---

## 🔄 Luồng xử lý

```
Client Request
    ↓
RoomsController
    ↓
TransformService
    ↓
LiferayService ────→ Liferay /o/c/rooms/
    ↓                      ↓
    └─→ LiferayService ────→ Liferay /o/c/geolocations/{id} (nếu có)
    ↓
Transform to OOAPI
    ↓
Return JSON Response
```

---

## 📊 Field Mapping

| Liferay | OOAPI | Notes |
|---------|-------|-------|
| `externalReferenceCode` | `roomId` | UUID |
| `roomID` | `primaryCode.code` | Room code |
| `name` | `name[0].value` | Vietnamese |
| `roomType.name` | `roomType` | Room type |
| `totalSeats` | `totalSeats` | Capacity |
| `r_geolocation_c_geolocationERC` | → fetch geolocation | Async |
| → `latitude` | `geolocation.latitude` | From API |
| → `longitude` | `geolocation.longitude` | From API |

Chi tiết: [API_DOCS.md](API_DOCS.md)

---

## 🐛 Troubleshooting

### Connection Refused
→ Server chưa chạy. Chạy: `.\mvnw.cmd spring-boot:run`

### 401 Unauthorized
→ Sai username/password trong `application.yml`

### Geolocation = null
→ Room chưa được gán geolocation. Xem: [GEOLOCATION_SETUP.md](GEOLOCATION_SETUP.md)

### Port 9091 đã dùng
→ Đổi port trong `application.yml`: `server.port: 9092`

---

## 📞 Support

- **Documentation:** [API_DOCS.md](API_DOCS.md)
- **Setup Guide:** [GEOLOCATION_SETUP.md](GEOLOCATION_SETUP.md)
- **OOAPI Spec:** https://open-education-api.github.io/specification/

---

## 📝 License

Educational project - CTU (Trường Đại học Cần Thơ)
