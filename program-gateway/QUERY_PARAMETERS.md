# Query Parameters Documentation - Program Gateway

## Tổng Quan

Program Gateway hỗ trợ đầy đủ các query parameters theo chuẩn OOAPI để filtering, sorting và pagination.

## Danh Sách Query Parameters

### 1. **primaryCode** (string)
Filter theo mã chính của program (identifier).

**Type**: String  
**Required**: No  
**Example**: 
```bash
GET /api/ooapi/programs?primaryCode=qwe123
```

**Test Result**:
```powershell
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs?primaryCode=qwe123"
# Returns: 1 program với primaryCode = "qwe123"
```

---

### 2. **pageSize** (integer)
Số lượng items trên mỗi trang.

**Type**: Integer  
**Required**: No  
**Default**: 10  
**Enum**: 10, 20, 50, 100, 250  
**Example**:
```bash
GET /api/ooapi/programs?pageSize=20
```

---

### 3. **pageNumber** (integer)
Số trang cần lấy (bắt đầu từ 1).

**Type**: Integer (>= 1)  
**Required**: No  
**Default**: 1  
**Example**:
```bash
GET /api/ooapi/programs?pageNumber=1&pageSize=10
```

**Test Result**:
```powershell
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs?pageNumber=1&pageSize=2"
# Returns: Page 1 với 2 items
```

---

### 4. **consumer** (string)
Filter theo consumer key (e.g., "rio").

**Type**: String  
**Required**: No  
**Example**:
```bash
GET /api/ooapi/programs?consumer=rio
```

**Note**: Hiện tại programs có consumer key = "rio" hoặc empty. Filter này sẽ chỉ trả về programs có consumer với key match.

---

### 5. **q** (string)
Search term để tìm trong name, abbreviation, hoặc description (case insensitive, partial match).

**Type**: String  
**Required**: No  
**Example**:
```bash
GET /api/ooapi/programs?q=KHMT
GET /api/ooapi/programs?q=công nghệ
GET /api/ooapi/programs?q=K47
```

**Test Result**:
```powershell
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs?q=KHMT"
# Returns: 1 program với "KHMT" trong name hoặc abbreviation
```

**Matching Logic**:
- Search in `name[].value`
- Search in `abbreviation`
- Search in `description[].value`
- Case insensitive
- Partial match (contains)

---

### 6. **teachingLanguage** (string)
Filter theo ngôn ngữ giảng dạy (ISO 639-2 code, 3 ký tự).

**Type**: String (3 characters)  
**Required**: No  
**Example**:
```bash
GET /api/ooapi/programs?teachingLanguage=nld
GET /api/ooapi/programs?teachingLanguage=VN
```

**Test Result**:
```powershell
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs?teachingLanguage=VN"
# Returns: All programs với teachingLanguage = "VN"
```

---

### 7. **programType** (string)
Filter theo loại program.

**Type**: String  
**Required**: No  
**Enum**: `program`, `minor`, `honours`, `specialisation`, `track`  
**Example**:
```bash
GET /api/ooapi/programs?programType=program
GET /api/ooapi/programs?programType=minor
```

**Test Result**:
```powershell
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs?programType=program"
# Returns: All programs với type = "program"
```

---

### 8. **qualificationAwarded** (string)
Filter theo bằng cấp được trao.

**Type**: String  
**Required**: No  
**Enum**: `AD`, `BA`, `BSc`, `LLB`, `MA`, `MSc`, `LLM`, `PhD`, `None`  
**Example**:
```bash
GET /api/ooapi/programs?qualificationAwarded=BSc
GET /api/ooapi/programs?qualificationAwarded=Kỹ sư
```

**Note**: Giá trị từ Liferay là "Kỹ sư", filter theo exact match (case insensitive).

---

### 9. **levelOfQualification** (string)
Filter theo cấp độ trình độ.

**Type**: String  
**Required**: No  
**Enum**: `1`, `2`, `3`, `4`, `4+`, `5`, `6`, `7`, `8`  
**Example**:
```bash
GET /api/ooapi/programs?levelOfQualification=6
GET /api/ooapi/programs?levelOfQualification=7
```

**Test Result**:
```powershell
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs?levelOfQualification=6"
# Returns: 2 programs với level 6 (bachelor)

Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs?levelOfQualification=7"
# Returns: 1 program với level 7 (master)
```

---

### 10. **sector** (string)
Filter theo lĩnh vực giáo dục.

**Type**: String  
**Required**: No  
**Enum**: 
- `secondary vocational education`
- `higher professional education`
- `university education`

**Example**:
```bash
GET /api/ooapi/programs?sector=university education
GET /api/ooapi/programs?sector=Đào tạo chính quy
```

**Note**: Giá trị từ Liferay là "Đào tạo chính quy", filter theo exact match (case insensitive).

---

### 11. **fieldsOfStudy** (string)
Filter theo lĩnh vực học tập (partial match).

**Type**: String  
**Required**: No  
**Example**:
```bash
GET /api/ooapi/programs?fieldsOfStudy=Công nghệ thông tin
GET /api/ooapi/programs?fieldsOfStudy=Mạng máy tính
GET /api/ooapi/programs?fieldsOfStudy=0732
```

**Matching Logic**: Contains (case insensitive)

---

### 12. **sort** (array of strings)
Sắp xếp theo một hoặc nhiều attributes.

**Type**: Array of Strings  
**Required**: No  
**Default**: `["name"]` (ascending by name)  
**Format**: 
- `attribute` - ascending
- `-attribute` - descending
- Multiple: `attribute1,-attribute2`

**Supported Attributes**:
- `programId` - Sort by program ID
- `name` - Sort by program name
- `-programId` - Sort by program ID descending
- `-name` - Sort by program name descending

**Examples**:
```bash
# Sort by name ascending (default)
GET /api/ooapi/programs

# Sort by name descending
GET /api/ooapi/programs?sort=-name

# Sort by programId ascending
GET /api/ooapi/programs?sort=programId

# Multiple sort: by name ascending, then programId descending
GET /api/ooapi/programs?sort=name,-programId
```

**Test Results**:
```powershell
# Sort by name descending
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs?sort=-name&pageSize=5"
# Returns programs sorted: "Công nghệ thông tin K47", "Chương trình MMT...", "Chương trình KHMT..."

# Sort by name ascending (default)
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs?sort=name"
# Returns programs sorted: "Chương trình KHMT...", "Chương trình MMT...", "Công nghệ thông tin K47"
```

---

## Combining Multiple Parameters

Tất cả parameters có thể được kết hợp với nhau:

### Example 1: Filter + Pagination
```bash
GET /api/ooapi/programs?programType=program&teachingLanguage=VN&pageSize=3&pageNumber=1
```

**Test Result**:
```powershell
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs?programType=program&teachingLanguage=VN&pageSize=3"
# Returns: 3 programs với type="program" và language="VN"
```

### Example 2: Search + Sort
```bash
GET /api/ooapi/programs?q=CNTT&sort=-name&pageSize=10
```

### Example 3: Level + Qualification + Sort
```bash
GET /api/ooapi/programs?levelOfQualification=6&qualificationAwarded=Kỹ sư&sort=name
```

### Example 4: Complex Filter
```bash
GET /api/ooapi/programs?programType=program&levelOfQualification=6&sector=university%20education&teachingLanguage=VN&sort=-name&pageSize=5
```

---

## Response Structure

Mọi request đều trả về OOAPI-compliant response:

```json
{
  "pageSize": 10,
  "pageNumber": 1,
  "hasPreviousPage": false,
  "hasNextPage": true,
  "totalPages": 2,
  "items": [
    {
      "programId": "...",
      "primaryCode": {...},
      "name": [...],
      ...
    }
  ],
  "ext": {}
}
```

### Response Fields:
- `pageSize` - Requested page size
- `pageNumber` - Current page number
- `hasPreviousPage` - Boolean, có trang trước không
- `hasNextPage` - Boolean, có trang sau không
- `totalPages` - Tổng số trang
- `items` - Array of programs (đã filtered và sorted)
- `ext` - Extension object (empty)

---

## Filter Logic Summary

| Parameter | Match Type | Case Sensitive | Notes |
|-----------|------------|----------------|-------|
| `primaryCode` | Exact | No | Match with `primaryCode.code` |
| `consumer` | Exact | No | Match with `consumers[].consumerKey` |
| `q` | Contains (Partial) | No | Search in name, abbreviation, description |
| `teachingLanguage` | Exact | No | Match with `teachingLanguage` |
| `programType` | Exact | No | Match with `programType` |
| `qualificationAwarded` | Exact | No | Match with `qualificationAwarded` |
| `levelOfQualification` | Exact | Yes | Match with `levelOfQualification` |
| `sector` | Exact | No | Match with `sector` |
| `fieldsOfStudy` | Contains (Partial) | No | Match with `fieldsOfStudy` |

---

## Testing Commands (PowerShell)

```powershell
# 1. Filter by primaryCode
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs?primaryCode=qwe123"

# 2. Search by term
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs?q=KHMT"

# 3. Filter by level
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs?levelOfQualification=6"

# 4. Sort descending
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs?sort=-name"

# 5. Pagination
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs?pageNumber=1&pageSize=2"

# 6. Multiple filters
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs?programType=program&teachingLanguage=VN&pageSize=3"

# 7. Complex query
Invoke-WebRequest -Uri "http://localhost:9102/api/ooapi/programs?q=công nghệ&levelOfQualification=6&sort=name"
```

---

## Implementation Details

### Controller Layer
File: `ProgramController.java`
- Nhận tất cả 12 parameters từ request
- Build `ProgramQueryParams` object
- Pass to `TransformService`

### Service Layer
File: `TransformService.java`

**Methods**:
1. `transformToOOAPI(ProgramQueryParams params)` - Main transformation
2. `applyFilters(List<OOAPIProgram>, ProgramQueryParams)` - Apply all filters
3. `applySorting(List<OOAPIProgram>, String[])` - Apply sorting
4. Individual filter methods: `filterByPrimaryCode()`, `filterBySearchTerm()`, etc.

**Filter Flow**:
```
Liferay API Response
    ↓
Transform all programs
    ↓
Apply filters sequentially:
  - primaryCode
  - consumer
  - q (search)
  - teachingLanguage
  - programType
  - qualificationAwarded
  - levelOfQualification
  - sector
  - fieldsOfStudy
    ↓
Apply sorting
    ↓
Apply pagination
    ↓
Return OOAPIProgramResponse
```

---

## Known Issues & Notes

1. **Unicode Display**: Tiếng Việt có thể hiển thị không đúng trong PowerShell. Sử dụng:
   ```powershell
   [Console]::OutputEncoding = [System.Text.Encoding]::UTF8
   ```

2. **Empty Consumer**: Hầu hết programs không có consumer data trong Liferay nên filter `consumer` có thể trả về empty.

3. **Case Sensitivity**: Chỉ có `levelOfQualification` là case sensitive (vì là số), các field khác đều case insensitive.

4. **Partial vs Exact Match**:
   - Partial (contains): `q`, `fieldsOfStudy`
   - Exact: tất cả các field còn lại

---

## Performance Notes

- **Filtering**: Thực hiện trên server side sau khi transform
- **Sorting**: Thực hiện trên toàn bộ dataset đã filter
- **Pagination**: Thực hiện cuối cùng trên kết quả đã sort

**Recommendation**: Với dataset lớn, nên implement caching hoặc filtering trực tiếp trên Liferay API.

---

## Version History

- **v0.0.1** (2025-11-14): 
  - ✅ Implemented all 12 query parameters
  - ✅ Full filtering support
  - ✅ Sorting support (name, programId)
  - ✅ Pagination support
  - ✅ OOAPI-compliant response
