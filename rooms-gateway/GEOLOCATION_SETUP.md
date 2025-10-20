# 📍 Hướng dẫn Setup Geolocation trong Liferay

## Bước 1: Tạo Object "Geolocation" trong Liferay

### 1.1. Truy cập Liferay Admin
- Đăng nhập vào Liferay: http://localhost:8080
- Vào: **Control Panel** → **Object**

### 1.2. Tạo Object mới
Click **Add** (➕) và điền thông tin:

- **Label:** Geolocation
- **Plural Label:** Geolocations
- **Object Name:** Geolocation

### 1.3. Thêm Fields

Click vào Object vừa tạo → Tab **Fields** → Add các field sau:

| Field Label | Field Name | Type | Required | Settings |
|------------|-----------|------|----------|----------|
| Name | name | Text | ✅ Yes | Max Length: 255 |
| Latitude | latitude | Decimal | ✅ Yes | Precision: 10, Scale: 8 |
| Longitude | longitude | Decimal | ✅ Yes | Precision: 11, Scale: 8 |
| Description | description | Long Text | ❌ No | - |

### 1.4. Publish Object
- Click **Publish** ở góc trên

---

## Bước 2: Tạo Relationship giữa Room và Geolocation

### 2.1. Vào Object "Rooms"
- **Control Panel** → **Object** → Chọn **Rooms**

### 2.2. Tạo Relationship
- Tab **Relationships** → Click **Add** (➕)

Điền thông tin:

- **Label:** Geolocation
- **Name:** geolocation
- **Type:** One to Many (Room có 1 geolocation)
- **Object:** Geolocation
- **Deletion Type:** Prevent (hoặc Cascade)

### 2.3. Save & Publish
- Click **Save**
- Chờ Liferay rebuild

---

## Bước 3: Tạo dữ liệu Geolocation mẫu

### 3.1. Dùng Postman/cURL

**Tạo Geolocation:**
```bash
POST http://localhost:8080/o/c/geolocations/
Authorization: Basic dGVzdEBsaWZlcmF5LmNvbToxMjM=
Content-Type: application/json

{
  "name": "CTU Khu II - Tòa C",
  "latitude": 10.029933,
  "longitude": 105.768632,
  "description": "Trường Đại học Cần Thơ - Khu II - Tòa C"
}
```

**Response:**
```json
{
  "id": 12345,
  "externalReferenceCode": "abc123-geo-uuid",
  "name": "CTU Khu II - Tòa C",
  "latitude": 10.029933,
  "longitude": 105.768632
}
```

**Lưu lại `externalReferenceCode` để dùng ở bước sau!**

---

## Bước 4: Gán Geolocation cho Room

### 4.1. Lấy danh sách Rooms
```bash
GET http://localhost:8080/o/c/rooms/
```

### 4.2. Update Room với Geolocation
```bash
PATCH http://localhost:8080/o/c/rooms/41779
Authorization: Basic dGVzdEBsaWZlcmF5LmNvbToxMjM=
Content-Type: application/json

{
  "r_geolocation_c_geolocationERC": "abc123-geo-uuid"
}
```

**Hoặc dùng ID:**
```json
{
  "r_geolocation_c_geolocationId": 12345
}
```

---

## Bước 5: Kiểm tra dữ liệu

### 5.1. Xem Room với Geolocation
```bash
GET http://localhost:8080/o/c/rooms/41779
```

**Response sẽ có:**
```json
{
  "id": 41779,
  "name": "P.103/C1",
  "r_geolocation_c_geolocationId": 12345,
  "r_geolocation_c_geolocationERC": "abc123-geo-uuid",
  ...
}
```

### 5.2. Test OOAPI Gateway
```bash
GET http://localhost:9091/api/ooapi/rooms/41779
```

**Response sẽ có geolocation:**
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

---

## 📊 Dữ liệu mẫu cho CTU

### Geolocations cho các tòa nhà CTU:

```json
// Tòa C - Khu II
{
  "name": "CTU Khu II - Tòa C",
  "latitude": 10.029933,
  "longitude": 105.768632,
  "description": "Khu II - Tòa C"
}

// Tòa B - Khu II
{
  "name": "CTU Khu II - Tòa B",
  "latitude": 10.030200,
  "longitude": 105.768400,
  "description": "Khu II - Tòa B"
}

// Tòa D - Khu II
{
  "name": "CTU Khu II - Tòa D",
  "latitude": 10.029700,
  "longitude": 105.768900,
  "description": "Khu II - Tòa D"
}
```

---

## 🔧 Script tạo dữ liệu hàng loạt (PowerShell)

Lưu file: `create-geolocations.ps1`

```powershell
$baseUrl = "http://localhost:8080"
$auth = "test@liferay.com:123"
$encodedAuth = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes($auth))
$headers = @{
    "Authorization" = "Basic $encodedAuth"
    "Content-Type" = "application/json"
}

# Danh sách geolocation
$geolocations = @(
    @{name="CTU Khu II - Tòa C"; lat=10.029933; lng=105.768632},
    @{name="CTU Khu II - Tòa B"; lat=10.030200; lng=105.768400},
    @{name="CTU Khu II - Tòa D"; lat=10.029700; lng=105.768900}
)

foreach ($geo in $geolocations) {
    $body = @{
        name = $geo.name
        latitude = $geo.lat
        longitude = $geo.lng
        description = $geo.name
    } | ConvertTo-Json

    try {
        $response = Invoke-RestMethod -Uri "$baseUrl/o/c/geolocations/" `
            -Method Post -Headers $headers -Body $body
        
        Write-Host "✓ Created: $($geo.name)" -ForegroundColor Green
        Write-Host "  ID: $($response.id)" -ForegroundColor Gray
        Write-Host "  ERC: $($response.externalReferenceCode)" -ForegroundColor Gray
    } catch {
        Write-Host "✗ Failed: $($geo.name)" -ForegroundColor Red
        Write-Host "  Error: $($_.Exception.Message)" -ForegroundColor Red
    }
}
```

Chạy:
```powershell
.\create-geolocations.ps1
```

---

## ✅ Checklist hoàn thành

- [ ] Tạo Object "Geolocation" trong Liferay
- [ ] Thêm fields: name, latitude, longitude, description
- [ ] Publish Object
- [ ] Tạo Relationship Room → Geolocation
- [ ] Tạo ít nhất 1 geolocation mẫu
- [ ] Gán geolocation cho room
- [ ] Test API Liferay: `GET /o/c/rooms/{id}`
- [ ] Test OOAPI Gateway: `GET http://localhost:9091/api/ooapi/rooms`
- [ ] Verify geolocation hiển thị trong response

---

## 🐛 Troubleshooting

### Lỗi: Relationship field không xuất hiện
→ Chờ 1-2 phút sau khi publish, Liferay cần rebuild

### Lỗi: 400 Bad Request khi update room
→ Kiểm tra field name: `r_geolocation_c_geolocationERC` (chữ thường)

### Geolocation = null trong OOAPI
→ Kiểm tra:
1. Room có `r_geolocation_c_geolocationERC`?
2. Geolocation ID có tồn tại?
3. Xem log server: `📡 Calling Liferay API for geolocation`

### Log: "Geolocation not found"
→ GeolocationERC không đúng hoặc geolocation đã bị xóa

---

## 📝 Notes

- **Latitude:** -90 đến +90 (CTU ≈ 10.xx)
- **Longitude:** -180 đến +180 (CTU ≈ 105.xx)
- Độ chính xác: 6-8 chữ số thập phân
- 1° ≈ 111km, 0.000001° ≈ 0.11m

**Tọa độ CTU (Google Maps):**
- Khu II: `10.029933, 105.768632`
- Khu I: `10.031531, 105.769164`
