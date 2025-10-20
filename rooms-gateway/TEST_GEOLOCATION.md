# 🧪 Test Geolocation Integration

## Mục tiêu
Đảm bảo hệ thống **tự động lấy geolocation (latitude, longitude) từ Liferay** và điền vào OOAPI response.

---

## ✅ Checklist Test

### Bước 1: Kiểm tra Room có geolocation chưa

```powershell
.\check-room-data.ps1 -RoomId "41779"
```

**Kết quả mong đợi:**
```
✓ Room found!
  r_rooms_c_geolocationERC: abc-123-xyz-456  (có giá trị)
  # HOẶC
  r_rooms_c_geolocationId: 12345            (có giá trị)
```

**Nếu NULL** → Chuyển sang Bước 2

---

### Bước 2: Tạo Geolocation trong Liferay

```powershell
.\create-geolocations.ps1
```

**Output:**
```
✓ Created: CTU Khu II - Tòa C
  ID: 12345
  ERC: abc-123-xyz-456
```

**Lưu lại `ERC`** để dùng bước 3!

---

### Bước 3: Gán Geolocation cho Room

```powershell
.\assign-geolocation.ps1 -RoomId "41779" -GeolocationERC "abc-123-xyz-456"
```

**Output:**
```
✓ SUCCESS!
Updated Room:
  ID: 41779
  Name: P.103/C1
  Geolocation ERC: abc-123-xyz-456
```

---

### Bước 4: Start Gateway Server

```powershell
.\mvnw.cmd spring-boot:run
```

**Xem log:**
```
🌍 Fetching geolocation abc-123-xyz-456 for room P.103/C1
📡 Calling Liferay API for geolocation: http://localhost:8080/o/c/geolocations/abc-123-xyz-456
✅ Successfully fetched geolocation: lat=10.029933, lng=105.768632
✅ Geolocation found: lat=10.029933, lng=105.768632
📍 Geolocation added for room P.103/C1: lat=10.029933, lng=105.768632
```

**Nếu thấy:**
```
⚠️ Room P.103/C1 does not have geolocation
```
→ Room chưa có geolocation, quay lại Bước 1!

---

### Bước 5: Test API

```powershell
.\test-api.ps1
```

**Hoặc mở browser:**
```
http://localhost:9091/api/ooapi/rooms/41779
```

**Response mong đợi:**
```json
{
  "roomId": "622a44a4-94b5-ab2c-32b2-a39fdc789e4d",
  "name": [{"language": "vi-VN", "value": "P.103/C1"}],
  "geolocation": {
    "latitude": 10.029933,
    "longitude": 105.768632
  },
  ...
}
```

**✅ Nếu có `geolocation` với `latitude` và `longitude`** → THÀNH CÔNG!

**❌ Nếu `geolocation: null`** → Xem phần Troubleshooting

---

## 🐛 Troubleshooting

### 1. Geolocation vẫn là null

**Kiểm tra log server:**
```
⚠️ Room P.103/C1 does not have geolocation
```

**Nguyên nhân:** Room chưa được gán geolocation trong Liferay

**Giải pháp:**
```powershell
# Kiểm tra room
.\check-room-data.ps1 -RoomId "41779"

# Nếu r_rooms_c_geolocationERC = null
# → Gán geolocation
.\assign-geolocation.ps1 -RoomId "41779" -GeolocationERC "<ERC>"

# Restart server
Ctrl+C
.\mvnw.cmd spring-boot:run
```

---

### 2. Log: "Error fetching geolocation"

```
❌ Error fetching geolocation abc-123: 404 Not Found
```

**Nguyên nhân:** Geolocation ID/ERC không tồn tại trong Liferay

**Giải pháp:**
```powershell
# Tạo geolocation mới
.\create-geolocations.ps1

# Gán lại cho room với ERC mới
.\assign-geolocation.ps1 -RoomId "41779" -GeolocationERC "<ERC-MỚI>"
```

---

### 3. Tên field không đúng

**Check field name trong Liferay:**
```powershell
.\check-room-data.ps1 -RoomId "41779"
```

**Tìm field có chứa "geo":**
```
All fields containing 'geo':
  r_geolocation_c_geolocationsERC: abc-123
  # Hoặc tên khác
```

**Nếu tên khác** → Cập nhật `LiferayRoom.java`:
```java
@JsonProperty("r_geolocation_c_geolocationsERC")  // Tên từ Liferay
private String geolocationERC;
```

---

### 4. Server không gọi API geolocation

**Kiểm tra log level:**

File: `application.yml`
```yaml
logging:
  level:
    vn.edu.ctu.rooms_gateway.service.TransformService: DEBUG
```

**Restart server và xem log:**
- Phải thấy: `📍 Room ... has geolocationERC: ...`
- Phải thấy: `🌍 Fetching geolocation ... for room ...`

---

## 📊 Test Cases

| Test Case | Input | Expected Output |
|-----------|-------|-----------------|
| Room có geolocation | Room với `r_rooms_c_geolocationERC` | `geolocation: {lat, lng}` |
| Room không có geo | Room không có field geo | `geolocation: null` |
| Geo không tồn tại | Room có ERC nhưng geo đã xóa | `geolocation: null` |
| Geo thiếu lat/lng | Geolocation không có tọa độ | `geolocation: null` |
| Dùng ID thay ERC | Room có `geolocationId` | `geolocation: {lat, lng}` |

---

## 🔍 Xác minh từng bước

### Test 1: Liferay API trả về gì?
```powershell
$headers = @{
    "Authorization" = "Basic dGVzdEBsaWZlcmF5LmNvbToxMjM="
}
Invoke-RestMethod -Uri "http://localhost:8080/o/c/rooms/41779" -Headers $headers | ConvertTo-Json -Depth 5
```

### Test 2: Geolocation API có hoạt động?
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/o/c/geolocations/<ERC>" -Headers $headers
```

### Test 3: Gateway có gọi Liferay không?
```powershell
# Trong log server, tìm:
grep "Calling Liferay API for geolocation" logs/spring.log
```

---

## ✅ Kết quả thành công

Khi test thành công, bạn sẽ thấy:

**1. Log server:**
```
🌍 Fetching geolocation abc-123 for room P.103/C1
📡 Calling Liferay API for geolocation: http://localhost:8080/o/c/geolocations/abc-123
✅ Successfully fetched geolocation: lat=10.029933, lng=105.768632
✅ Geolocation found: lat=10.029933, lng=105.768632
📍 Geolocation added for room P.103/C1: lat=10.029933, lng=105.768632
```

**2. API Response:**
```json
{
  "geolocation": {
    "latitude": 10.029933,
    "longitude": 105.768632
  }
}
```

**3. Test script:**
```
✓ SUCCESS!
  Room Details:
    - Geolocation: lat=10.029933, lng=105.768632
```

---

## 🎯 Summary

Hệ thống hoạt động như sau:

1. **Client** gọi: `GET /api/ooapi/rooms/{roomId}`
2. **Gateway** lấy room từ Liferay: `GET /o/c/rooms/{roomId}`
3. **Kiểm tra** room có `r_rooms_c_geolocationERC` hoặc `r_rooms_c_geolocationId`?
4. **Nếu có** → Gọi API: `GET /o/c/geolocations/{geoId}`
5. **Lấy** `latitude`, `longitude` từ response
6. **Điền** vào `geolocation` field trong OOAPI response
7. **Return** JSON với geolocation

**Nếu không có geolocation hoặc lỗi** → `geolocation: null`
