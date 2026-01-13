# Query Parameters cho GET /rooms

## Endpoint
```
GET http://localhost:9091/api/ooapi/rooms
```

## Query Parameters

### 1. **primaryCode** (String, optional)
Lọc theo mã định danh chính của phòng (roomID).

**Ví dụ:**
```
GET /api/ooapi/rooms?primaryCode=ROOM-001
```

### 2. **pageSize** (Integer, optional)
Số lượng items trên mỗi trang. Mặc định: 10.

**Giá trị hợp lệ:** 10, 20, 50, 100, 250

**Ví dụ:**
```
GET /api/ooapi/rooms?pageSize=20
```

### 3. **pageNumber** (Integer, optional)
Số trang cần lấy. Trang đầu tiên là 1. Mặc định: 1.

**Ví dụ:**
```
GET /api/ooapi/rooms?pageNumber=2
```

### 4. **consumer** (String, optional)
Lọc các entities dành cho một consumer cụ thể. Tham số này độc lập với thuộc tính `consumers`.

**Ví dụ:**
```
GET /api/ooapi/rooms?consumer=ctu-portal
```

### 5. **q** (String, optional)
Tìm kiếm theo tên hoặc abbreviation của phòng (tìm kiếm không phân biệt chữ hoa/thường, khớp một phần).

**Ví dụ:**
```
GET /api/ooapi/rooms?q=Giảng
```
→ Sẽ tìm các phòng có tên hoặc abbreviation chứa "Giảng" (ví dụ: "Giảng đường")

### 6. **roomType** (String, optional)
Lọc theo loại phòng.

**Giá trị hợp lệ:**
- `general purpose` - Phòng sinh hoạt chung
- `lecture room` - Giảng đường
- `computer room` - Phòng máy tính
- `laboratory` - Phòng thí nghiệm
- `office` - Văn phòng
- `workspace` - Không gian làm việc
- `exam location` - Phòng thi
- `study room` - Phòng học lý thuyết
- `examination room` - Phòng kiểm tra
- `conference room` - Phòng hội nghị

**Ví dụ:**
```
GET /api/ooapi/rooms?roomType=lecture room
```
hoặc
```
GET /api/ooapi/rooms?roomType=laboratory
```

### 7. **sort** (String, optional)
Sắp xếp kết quả theo một hoặc nhiều thuộc tính. Mặc định là tăng dần.

**Cú pháp:**
- `name` - Sắp xếp theo tên (tăng dần)
- `-name` - Sắp xếp theo tên (giảm dần)
- Có thể kết hợp nhiều tiêu chí, phân tách bằng dấu phẩy

**Các thuộc tính có thể sắp xếp:**
- `roomId` - ID phòng
- `name` - Tên phòng
- `totalSeats` - Tổng số ghế
- `availableSeats` - Số ghế còn trống
- `-totalSeats` - Tổng số ghế (giảm dần)
- `-name` - Tên (giảm dần)

**Ví dụ:**
```
GET /api/ooapi/rooms?sort=name
GET /api/ooapi/rooms?sort=-totalSeats
GET /api/ooapi/rooms?sort=name,-totalSeats
```

## Kết hợp nhiều parameters

Bạn có thể kết hợp nhiều query parameters cùng lúc:

**Ví dụ 1:** Tìm tất cả giảng đường có chứa từ "Giảng", sắp xếp theo tên, lấy 20 items mỗi trang:
```
GET /api/ooapi/rooms?roomType=lecture room&q=Giảng&sort=name&pageSize=20
```

**Ví dụ 2:** Lấy trang 2, mỗi trang 50 items, lọc theo loại phòng máy tính:
```
GET /api/ooapi/rooms?roomType=computer room&pageSize=50&pageNumber=2
```

**Ví dụ 3:** Tìm phòng theo mã và consumer:
```
GET /api/ooapi/rooms?primaryCode=ROOM-001&consumer=ctu-app
```

## Response Format

Response sẽ trả về theo định dạng OOAPI:

```json
{
  "pageSize": 10,
  "pageNumber": 1,
  "totalPages": 5,
  "hasNextPage": true,
  "hasPreviousPage": false,
  "items": [
    {
      "roomId": "26d04874-9ef1-2da4-4454-4027f1ce5a6c",
      "primaryCode": {
        "codeType": "identifier",
        "code": "ROOM-001"
      },
      "roomType": "lecture room",
      "abbreviation": "GD",
      "name": [
        {
          "language": "vi-VN",
          "value": "Giảng đường"
        }
      ],
      "description": [
        {
          "language": "vi-VN",
          "value": "Phòng Giảng đường"
        }
      ],
      "totalSeats": 100,
      "availableSeats": 100,
      "floor": "1",
      "geolocation": {
        "latitude": 10.0296,
        "longitude": 105.7715
      },
      "consumers": [],
      "ext": {}
    }
  ],
  "ext": {}
}
```

## Lưu ý

1. **Tất cả các query parameters đều là optional** - Nếu không truyền parameter nào, API sẽ trả về tất cả rooms với pagination mặc định.

2. **Filter được xử lý ở Liferay API** - Các parameters như `primaryCode`, `q`, `roomType`, `sort`, `pageSize`, `pageNumber` được truyền trực tiếp đến Liferay API.

3. **Consumer filter được xử lý ở tầng Gateway** - Vì đây là thuộc tính OOAPI, nó được filter sau khi transform từ Liferay.

4. **Search không phân biệt chữ hoa/thường** - Parameter `q` sẽ tìm kiếm trong cả `name` và `abbreviation` của phòng.

5. **Encoding URL** - Đảm bảo encode các giá trị đặc biệt trong URL (ví dụ: space → %20).

## Testing

Bạn có thể test API bằng các công cụ như:
- **Browser**: Truy cập trực tiếp URL
- **Postman**: Import và test các requests
- **cURL**: 
  ```bash
  curl "http://localhost:9091/api/ooapi/rooms?roomType=lecture%20room&pageSize=20"
  ```

## Debug

Để xem dữ liệu gốc từ Liferay:
```
GET http://localhost:9091/api/debug/liferay/rooms
```
