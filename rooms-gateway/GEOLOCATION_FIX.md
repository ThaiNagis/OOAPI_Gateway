# 🔧 Geolocation Fix - Đã Khắc Phục

## ❌ Vấn đề ban đầu

Khi gọi API OOAPI, tất cả rooms đều có `"geolocation": null` mặc dù trong Liferay đã có dữ liệu geolocation.

## 🔍 Nguyên nhân

### 1. Tên trường relationship KHÔNG ĐÚNG

**Liferay trả về:**
```json
{
  "r_room_c_geoLocationId": 43077,
  "r_room_c_geoLocationERC": "79638276-9296-0d4a-a92f-26e611f0e75e"
}
```

**Code cũ (SAI):**
```java
@JsonProperty("r_rooms_c_geolocationId")  // ❌ SAI: có 's', chữ thường
private Long geolocationId;

@JsonProperty("r_rooms_c_geolocationERC")  // ❌ SAI: có 's', chữ thường  
private String geolocationERC;
```

**Điểm khác biệt:**
- ❌ `r_rooms_c_` → ✅ `r_room_c_` (không có chữ 's')
- ❌ `geolocation` → ✅ `geoLocation` (chữ 'L' viết HOA)

### 2. Trường longitude viết SAI CHÍNH TẢ trong Liferay

**Liferay trả về:**
```json
{
  "latitude": 10.030924219924582,
  "longtituede": 105.77037345151564  // ❌ SAI: "longtituede" thay vì "longitude"
}
```

## ✅ Giải pháp

### 1. Sửa LiferayRoom.java

```java
// Geolocation relationship - TÊN CHÍNH XÁC TỪ LIFERAY
@JsonProperty("r_room_c_geoLocationId")  // Không có 's', có 'L' viết hoa
private Long geolocationId;

@JsonProperty("r_room_c_geoLocationERC")  // Không có 's', có 'L' viết hoa
private String geolocationERC;
```

### 2. Sửa LiferayGeolocation.java

```java
import com.fasterxml.jackson.annotation.JsonProperty;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LiferayGeolocation {
    private Long id;
    private String externalReferenceCode;
    private String name;
    private Double latitude;
    
    // Liferay viết sai chính tả: "longtituede" thay vì "longitude"
    @JsonProperty("longtituede")
    private Double longitude;
    
    private String description;
}
```

## 📊 Dữ liệu mẫu từ Liferay

### Room với Geolocation
```json
{
  "id": 41779,
  "externalReferenceCode": "622a44a4-94b5-ab2c-32b2-a39fdc789e4d",
  "name": "P.103/C1",
  "roomID": "103/C1",
  "r_room_c_geoLocationId": 43077,
  "r_room_c_geoLocationERC": "79638276-9296-0d4a-a92f-26e611f0e75e",
  "r_rooms_c_buildingId": 36156,
  "r_rooms_c_buildingERC": "60198558-f7ad-67ec-ea32-dfe6ee0e6d36"
}
```

### Geolocation Object
```json
{
  "id": 43077,
  "externalReferenceCode": "79638276-9296-0d4a-a92f-26e611f0e75e",
  "latitude": 10.030924219924582,
  "longtituede": 105.77037345151564,
  "geoLocationID": "C1"
}
```

## 🎯 Kết quả mong đợi

Sau khi sửa, API OOAPI sẽ trả về:

```json
{
  "roomId": "622a44a4-94b5-ab2c-32b2-a39fdc789e4d",
  "primaryCode": {
    "codeType": "identifier",
    "code": "103/C1"
  },
  "name": [
    {
      "language": "vi-VN",
      "value": "P.103/C1"
    }
  ],
  "geolocation": {
    "latitude": 10.030924219924582,
    "longitude": 105.77037345151564
  },
  "building": "60198558-f7ad-67ec-ea32-dfe6ee0e6d36"
}
```

## 🧪 Test

```powershell
# Test single room với geolocation
Invoke-RestMethod -Uri "http://localhost:9091/api/ooapi/rooms/622a44a4-94b5-ab2c-32b2-a39fdc789e4d"

# Test tất cả rooms
Invoke-RestMethod -Uri "http://localhost:9091/api/ooapi/rooms"
```

## 📝 Ghi chú

1. **Tên trường relationship** phụ thuộc vào cách đặt tên trong Liferay Object Definition
2. **Liferay Object Builder** có thể tự động tạo tên trường với pattern: `r_{objectName}_c_{fieldName}[Id|ERC]`
3. Luôn kiểm tra **JSON response thực tế** từ Liferay thay vì đoán tên trường
4. **Chính tả sai** (như "longtituede") là lỗi từ phía Liferay nhưng phải map đúng để deserialize được

## 🔄 Các files đã sửa

1. ✅ `src/main/java/vn/edu/ctu/rooms_gateway/dto/liferay/LiferayRoom.java`
   - Sửa `@JsonProperty` cho geolocationId và geolocationERC

2. ✅ `src/main/java/vn/edu/ctu/rooms_gateway/dto/liferay/LiferayGeolocation.java`
   - Thêm `@JsonProperty("longtituede")` cho trường longitude

## ⚠️ Lưu ý

Nếu sau này Liferay sửa lại tên trường (ví dụ: sửa "longtituede" → "longitude"), cần:
1. Remove `@JsonProperty("longtituede")` 
2. Để trường `private Double longitude;` bình thường
