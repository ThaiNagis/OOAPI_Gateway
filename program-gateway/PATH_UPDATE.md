# Cập Nhật Base Path - /api/ooapi/programs

## Thay Đổi

### Đường Dẫn Cũ
```
http://localhost:9102/programs
```

### Đường Dẫn Mới ✅
```
http://localhost:9102/api/ooapi/programs
```

## Chi Tiết

### 1. Controller Path Update
**File**: `ProgramController.java`

**Thay đổi**:
```java
// Trước
@RequestMapping("/programs")

// Sau
@RequestMapping("/api/ooapi/programs")
```

### 2. API Endpoints

#### GET - Danh sách Programs
```
http://localhost:9102/api/ooapi/programs
```

Query Parameters: primaryCode, pageSize, pageNumber, consumer, q, teachingLanguage, programType, qualificationAwarded, levelOfQualification, sector, fieldsOfStudy, sort

**Examples**:
```bash
# Basic
GET http://localhost:9102/api/ooapi/programs

# With pagination
GET http://localhost:9102/api/ooapi/programs?pageSize=10&pageNumber=1

# With filter
GET http://localhost:9102/api/ooapi/programs?q=KHMT&levelOfQualification=6

# With sorting
GET http://localhost:9102/api/ooapi/programs?sort=-name&pageSize=5
```

#### GET - Chi tiết Program
```
http://localhost:9102/api/ooapi/programs/{programId}
```

**Example**:
```bash
GET http://localhost:9102/api/ooapi/programs/f3b1ab30-8a24-b976-b53a-cbe587780bb4
```

### 3. Test Commands (PowerShell)

```powershell
# Test basic endpoint
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs?pageSize=2"

# Test with search
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs?q=KHMT"

# Test with filter
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs?levelOfQualification=6"

# Test sorting
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs?sort=-name"

# Test specific program
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs/f3b1ab30-8a24-b976-b53a-cbe587780bb4"
```

### 4. Test Results ✅

| Endpoint | Status | Result |
|----------|--------|--------|
| `GET /api/ooapi/programs?pageSize=2` | 200 OK | Returns 2 programs |
| `GET /api/ooapi/programs?q=KHMT` | 200 OK | Returns 1 program with "KHMT" |
| `GET /api/ooapi/programs?levelOfQualification=6` | 200 OK | Returns 2 programs (level 6) |
| `GET /api/ooapi/programs?sort=-name` | 200 OK | Programs sorted descending |
| `GET /api/ooapi/programs/{programId}` | 200 OK | Returns single program |

## Tính Năng Không Đổi

✅ Tất cả query parameters vẫn hoạt động bình thường:
- primaryCode
- pageSize, pageNumber
- consumer
- q (search)
- teachingLanguage
- programType
- qualificationAwarded
- levelOfQualification
- sector
- fieldsOfStudy
- sort

✅ Response format vẫn theo chuẩn OOAPI
✅ Filtering logic không thay đổi
✅ Sorting logic không thay đổi
✅ Pagination logic không thay đổi

## Lý Do Thay Đổi

1. **Chuẩn hóa URL theo OOAPI**: Endpoint path theo chuẩn `/api/ooapi/{resource}`
2. **Versioning**: Dễ dàng add version sau này (e.g., `/api/ooapi/v1/programs`)
3. **Namespace**: Tách biệt OOAPI endpoints với các API khác
4. **RESTful**: Tuân thủ best practices cho API design

## Backward Compatibility

⚠️ **Breaking Change**: Endpoint cũ `/programs` không còn hoạt động.

Nếu cần backward compatibility, có thể:
1. Tạo thêm một controller với path cũ redirect đến path mới
2. Hoặc sử dụng API Gateway để route

## Documentation Updates

Đã cập nhật:
- ✅ `README.md` - Tất cả examples và endpoints
- ✅ `QUERY_PARAMETERS.md` - Tất cả examples và test commands
- ✅ `ProgramController.java` - JavaDoc comments

## Migration Guide

### Cho Client Applications

**Thay đổi base URL**:
```javascript
// Trước
const BASE_URL = 'http://localhost:9102/programs';

// Sau
const BASE_URL = 'http://localhost:9102/api/ooapi/programs';
```

### Cho API Testing Tools (Postman, etc.)

1. Cập nhật collection base URL
2. Thay đổi tất cả requests từ `/programs` → `/api/ooapi/programs`
3. Query parameters không cần thay đổi

## Build & Deploy

```bash
# Build
./mvnw clean package -DskipTests

# Run
java -jar target/program-gateway-0.0.1-SNAPSHOT.jar

# Application starts at
http://localhost:9102

# OOAPI endpoints available at
http://localhost:9102/api/ooapi/programs
```

## Version
- **Date**: 2025-11-14
- **Version**: 0.0.1-SNAPSHOT
- **Change Type**: Breaking Change
- **Status**: ✅ Completed & Tested
