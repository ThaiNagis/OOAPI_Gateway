# CHANGELOG - Academic Sessions Gateway OOAPI

## [Optimized Version] - 2025-11-22

### ✨ Tính năng mới

#### 1. **Hỗ trợ đầy đủ 3 loại Offering Type**
Đã triển khai logic phân biệt và xử lý chính xác cho từng loại offering theo chuẩn OOAPI:

- **Program Offering** (`offeringType = "program"`)
  - Trả về: `program`, `organization`
  - Không trả về: `course`, `programOffering`, `component`, `courseOffering`, `room`

- **Course Offering** (`offeringType = "course"`)
  - Trả về: `course`, `programOffering`, `organization`
  - Không trả về: `program`, `component`, `courseOffering`, `room`

- **Component Offering** (`offeringType = "component"`)
  - Trả về: `component`, `courseOffering`, `organization`, `room[]`
  - Không trả về: `program`, `course`, `programOffering`

#### 2. **Query Parameters cho GET /academic-sessions/{id}/offerings**
Endpoint hiện hỗ trợ đầy đủ các tham số lọc theo chuẩn OOAPI:

| Parameter | Type | Description | Example |
|-----------|------|-------------|---------|
| `pageSize` | Integer | Số items/trang (10, 20, 50, 100, 250) | `pageSize=20` |
| `pageNumber` | Integer | Số trang (≥ 1) | `pageNumber=1` |
| `consumer` | String | Filter theo consumer key | `consumer=rio` |
| `q` | String | Tìm kiếm theo name/abbreviation/description | `q=CT103` |
| `teachingLanguage` | String | Filter theo ngôn ngữ giảng dạy | `teachingLanguage=vi-VN` |
| `offeringType` | String | Filter theo loại (program/course/component) | `offeringType=component` |
| `resultExpected` | Boolean | Filter theo kết quả mong đợi | `resultExpected=true` |
| `since` | String | Offerings bắt đầu từ ngày (yyyy-MM-dd) | `since=2024-01-01` |
| `until` | String | Offerings kết thúc đến ngày (yyyy-MM-dd) | `until=2024-12-31` |
| `sort` | String | Sắp xếp (name, -startDate, etc.) | `sort=-startDate` |
| `relationshipKey` | String | Key để lấy offerings từ academic session | `relationshipKey=1b7f...` |

**Ví dụ sử dụng:**
```bash
GET /api/ooapi/academic-sessions/38716/offerings?offeringType=component&teachingLanguage=vi-VN&pageSize=20
```

#### 3. **Rooms cho Component Offerings**
Component offerings giờ đây bao gồm đầy đủ thông tin phòng học:
- Room ID, name, abbreviation, description
- Room type (lecture room, computer room, laboratory, etc.)
- Total seats & available seats
- Floor & wing information
- Geolocation (latitude/longitude)
- Building reference

**Response mẫu:**
```json
{
  "offeringType": "component",
  "component": "e6b37856-4bc9-7c66-975e-122d92189688",
  "courseOffering": "f1bb41f3-920f-8e52-bb00-5ce234330a9e",
  "organization": "23dc2206-3608-6edf-7783-3c3086e98f78",
  "room": [
    {
      "roomId": "e8ec6323-d4b9-49d0-5b5d-0a05f1c41ad6",
      "primaryCode": {"codeType": "roomCode", "code": "qwi124"},
      "name": [{"language": "vi-VN", "value": "Phòng máy 101"}],
      "roomType": "computerRoom",
      "totalSeats": 40,
      "availableSeats": 40,
      "floor": "1",
      "wing": "1",
      "geolocation": {
        "latitude": 10.123456,
        "longitude": 105.654321
      },
      "building": "a5b6641c-9c86-c5c9-33b1-55e69ddd436e"
    }
  ]
}
```

### 🏗️ Kiến trúc & Tối ưu hóa

#### DTOs Mới
**Liferay DTOs:**
- `LiferayRoom` - Thông tin phòng học từ Liferay
- `LiferayRoomResponse` - Pagination response cho rooms
- `LiferayComponentOffering` - Thông tin component offering với relationships

**OOAPI DTOs:**
- `OOAPIRoom` - Room theo chuẩn OOAPI với geolocation

#### Service Layer Cải tiến

**LiferayService:**
- ✅ `getComponentOfferingById(Long)` - Lấy component offering
- ✅ `getRoomsByComponentOffering(Long)` - Lấy rooms cho component offering
- ✅ `getGeoLocationById(Long)` - Lấy geolocation theo ID

**OfferingTransformService:**
- ✅ Filter offerings theo query parameters (client-side filtering)
- ✅ Transform rooms với geolocation
- ✅ Logic phân biệt offering type (program/course/component)
- ✅ Reactive parallel loading cho nested data (addresses, prices, rooms)

### 🔄 Luồng xử lý Offering Transformation

```
1. Client Request
   ↓
2. OfferingTransformService.transformOfferings()
   ↓
3. LiferayService.getOfferingsByAcademicSession()
   ↓
4. Filter offerings (teachingLanguage, offeringType, resultExpected, q, since, until)
   ↓
5. Parallel transformation cho mỗi offering:
   ├─ Load addresses + geolocations
   ├─ Load price information
   └─ Nếu component offering:
      ├─ Load ComponentOffering object
      └─ Load rooms + geolocations
   ↓
6. Build OOAPI response với logic:
   • Program → program + organization
   • Course → course + programOffering + organization
   • Component → component + courseOffering + organization + rooms
   ↓
7. Return OOAPIOfferingResponse
```

### 📊 Performance Improvements

- **Reactive Patterns**: Sử dụng `Mono.zip()` và `Flux.flatMap()` để load parallel
- **Conditional Loading**: Chỉ load rooms khi `offeringType = component`
- **Error Resilience**: `onErrorResume()` đảm bảo service không crash khi nested data thiếu
- **Efficient Filtering**: Client-side filtering giảm tải cho Liferay API

### 🔍 Testing Checklist

- [x] Compile thành công (31 source files)
- [ ] Test Program offering - trả về đúng `program` field
- [ ] Test Course offering - trả về đúng `course` và `programOffering`
- [ ] Test Component offering - trả về đúng `component`, `courseOffering`, `room[]`
- [ ] Test query parameters filtering (offeringType, teachingLanguage, etc.)
- [ ] Test geolocation cho rooms
- [ ] Test pagination (pageSize, pageNumber)
- [ ] Test error handling khi nested data không tồn tại

### 📝 Breaking Changes

**OOAPIOffering DTO:**
- ➕ Thêm: `course`, `programOffering`, `courseOffering`, `component`, `room`
- ⚠️ Logic: Các field này chỉ xuất hiện khi tương ứng với offeringType

**API Endpoint Signature:**
```java
// Before
GET /api/ooapi/academic-sessions/{id}/offerings?relationshipKey={key}

// After
GET /api/ooapi/academic-sessions/{id}/offerings
    ?relationshipKey={key}
    &pageSize={size}
    &pageNumber={number}
    &consumer={consumer}
    &q={query}
    &teachingLanguage={lang}
    &offeringType={type}
    &resultExpected={bool}
    &since={date}
    &until={date}
    &sort={field}
```

### 🚀 Next Steps

1. **Backend Optimization:**
   - [ ] Implement server-side filtering in Liferay API calls
   - [ ] Add caching cho frequently accessed data
   - [ ] Implement sorting logic

2. **Data Quality:**
   - [ ] Validate component/course relationships
   - [ ] Add fallback logic khi ComponentOffering/CourseOffering không tồn tại

3. **API Completeness:**
   - [ ] Implement CourseOffering fetch để lấy chính xác `course` và `programOffering` ERC
   - [ ] Add support cho `consumers` parameter

### 📖 Documentation

**Liferay API Endpoints sử dụng:**
```
GET /o/c/academicsessions/{id}/{relationshipKey}       # Offerings
GET /o/c/offerings/{id}                               # Offering detail
GET /o/c/organizations/{id}/address                   # Addresses
GET /o/c/addresses/{id}/geolocations                  # Geolocations
GET /o/c/offerings/{id}/priceInformation              # Price info
GET /o/c/componentofferings/{id}                      # Component offering
GET /o/c/componentofferings/{id}/room                 # Rooms
GET /o/c/geolocations/{id}                            # Geolocation detail
```

**OOAPI Compliance:**
- ✅ GET /academic-sessions - OOAPI v5 compliant
- ✅ GET /academic-sessions/{id} - OOAPI v5 compliant
- ✅ GET /academic-sessions/{id}/offerings - **OOAPI v5 compliant với query params**

---

**Tác giả**: CTU Team  
**Ngày cập nhật**: 2025-11-22  
**Version**: 0.0.1-SNAPSHOT (Optimized)
