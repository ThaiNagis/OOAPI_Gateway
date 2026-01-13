# Kết quả Test Program Gateway - OOAPI

## Thông tin hệ thống
- **Service**: Program Gateway
- **Port**: 9102
- **Base URL**: http://localhost:9102
- **Liferay Source**: http://172.16.42.227:8080

## Endpoints đã implement

### 1. GET /programs
Lấy danh sách programs theo chuẩn OOAPI với phân trang

**Parameters:**
- `pageNumber` (optional, default: 1) - Số trang
- `pageSize` (optional, default: 10) - Kích thước trang

**Example Request:**
```bash
GET http://localhost:9102/programs?pageNumber=1&pageSize=2
```

**Response Structure (OOAPI Standard):**
```json
{
  "pageSize": 2,
  "pageNumber": 1,
  "hasPreviousPage": false,
  "hasNextPage": true,
  "totalPages": 2,
  "items": [
    {
      "programId": "f3b1ab30-8a24-b976-b53a-cbe587780bb4",
      "primaryCode": {
        "codeType": "identifier",
        "code": "qwe456"
      },
      "programType": "program",
      "name": [
        {
          "language": "vi-VN",
          "value": "Chương trình KHMT K47"
        }
      ],
      "abbreviation": "KHMT",
      "description": [
        {
          "language": "vi-VN",
          "value": "Khoa học máy tính K47"
        }
      ],
      "teachingLanguage": "VN",
      "studyLoad": {
        "studyLoadUnit": "Tín chỉ",
        "value": "156"
      },
      "qualificationAwarded": "Kỹ sư",
      "modeOfStudy": "fulltime",
      "modeOfDelivery": ["situated"],
      "duration": "4,5 năm",
      "levelOfQualification": "7",
      "sector": "Đào tạo chính quy",
      "fieldsOfStudy": "Trí tuệ nhân tạo",
      "enrollment": [
        {
          "language": "vi-VN",
          "value": "HTQL"
        }
      ],
      "resources": ["thư viện trường CNTT"],
      "learningOutcomes": [
        [
          {
            "language": "vi-VN",
            "value": "Có kiến thức cơ bản AI"
          }
        ]
      ],
      "assessment": [
        {
          "language": "vi-VN",
          "value": "Khó"
        }
      ],
      "admissionRequirements": [
        {
          "language": "vi-VN",
          "value": "cơ bản "
        }
      ],
      "qualificationRequirements": [
        {
          "language": "vi-VN",
          "value": "Cơ bản"
        }
      ],
      "link": "",
      "educationSpecification": "da03b86f-658b-ec43-0412-ec624159b3f5",
      "otherCodes": [
        {
          "codeType": "legacyCode",
          "code": "qwe345"
        },
        {
          "codeType": "liferayId",
          "code": "38316"
        }
      ],
      "addresses": [
        {
          "addressType": "visit",
          "street": "Đ.Cổng DHCT",
          "streetNumber": "2",
          "additional": [
            {
              "language": "vi-VN",
              "value": "Xuân khánh, Ninh kiều"
            },
            {
              "language": "vi-VN-hamlet",
              "value": "TP Cần Thơ"
            }
          ],
          "postalCode": "CICT",
          "city": "Cần Thơ",
          "countryCode": "VN",
          "geolocation": {
            "latitude": 10.031106898974375,
            "longitude": 105.76928053667469
          },
          "ext": {}
        }
      ],
      "children": [],
      "coordinators": [],
      "organization": "23dc2206-3608-6edf-7783-3c3086e98f78",
      "consumers": [],
      "ext": {},
      "validFrom": "2019-11-09T00:00:00.000Z",
      "validTo": "2025-11-09T00:00:00.000Z"
    }
  ],
  "ext": {}
}
```

### 2. GET /programs/{programId}
Lấy thông tin chi tiết của một program theo programId (externalReferenceCode)

**Example Request:**
```bash
GET http://localhost:9102/programs/f3b1ab30-8a24-b976-b53a-cbe587780bb4
```

## Mapping từ Liferay Headless API sang OOAPI

### Program Fields Mapping

| Liferay Field | OOAPI Field | Transformation | Notes |
|---------------|-------------|----------------|--------|
| `externalReferenceCode` | `programId` | Direct | UUID identifier |
| `primaryCode` | `primaryCode.code` | Object wrapper | Added codeType="identifier" |
| `programType.key` | `programType` | Picklist value | Extract key from picklist |
| `name` | `name[0].value` | LocalizedString array | Wrapped in language structure |
| `abbreviation` | `abbreviation` | Direct | - |
| `description` | `description[0].value` | LocalizedString array | Wrapped in language structure |
| `teachingLanguage` | `teachingLanguage` | Direct | - |
| `studyLoad.name` | `studyLoad.value` | Object with unit | Added studyLoadUnit="Tín chỉ" |
| `qualificationAwarded.name` | `qualificationAwarded` | Picklist value | Extract name from picklist |
| `modeOfStudyType[0].key` | `modeOfStudy` | Picklist value | Extract first item's key |
| `modeOfDelivery[].key` | `modeOfDelivery[]` | Array map | Extract all keys |
| `duration` | `duration` | Direct | - |
| `frisrtStartDate` | `firstStartDate` | Direct | Note: Liferay has typo |
| `levelOfQualification.name` | `levelOfQualification` | Picklist value | Extract name from picklist |
| `level.key` | `level` | Picklist value | Extract key from picklist |
| `sector.name` | `sector` | Picklist value | Extract name from picklist |
| `fieldsOfStudy` | `fieldsOfStudy` | Direct | - |
| `enrollment` | `enrollment[0].value` | LocalizedString array | Wrapped in language structure |
| `resources` | `resources[0]` | String array | Wrapped in array |
| `learningOutcomes` | `learningOutcomes[0][0].value` | Nested LocalizedString | Double nested array |
| `assessment` | `assessment[0].value` | LocalizedString array | Wrapped in language structure |
| `admissionRequirements` | `admissionRequirements[0].value` | LocalizedString array | Wrapped in language structure |
| `qualificationRequirements` | `qualificationRequirements[0].value` | LocalizedString array | Wrapped in language structure |
| `link` | `link` | Direct | - |
| `r_programs_c_educationSpecificationERC` | `educationSpecification` | Direct | Reference to EducationSpec |
| `otherCodes` + `id` | `otherCodes[]` | Array of Code objects | Added legacyCode and liferayId |
| `r_organizationHasProgram_c_organizationERC` | `organization` | Direct | Reference to Organization |
| `programChildrenERC` | `children[0]` | String array | Wrapped in array |
| `validFrom` | `validFrom` | Direct | ISO date string |
| `validTo` | `validTo` | Direct | ISO date string |

### Address Fields Mapping (Nested API Call)

API: `GET /o/c/organizations/{organizationId}/address`

| Liferay Field | OOAPI Field | Transformation | Notes |
|---------------|-------------|----------------|--------|
| `type.key` | `addressType` | Picklist value | Extract key (e.g., "visit") |
| `street` | `street` | Direct | - |
| `streetNumber` | `streetNumber` | To string | Convert number to string |
| `additional` | `additional[0].value` | LocalizedString array | Wrapped in language structure |
| `hamletArea` | `additional[1].value` | LocalizedString array | Added with language="vi-VN-hamlet" |
| `postalCode` | `postalCode` | Direct | - |
| `city` | `city` | Direct | - |
| `countryCode` | `countryCode` | Direct | - |

### Geolocation Fields Mapping (Nested API Call)

API: `GET /o/c/addresses/{addressId}/geolocations`

| Liferay Field | OOAPI Field | Transformation | Notes |
|---------------|-------------|----------------|--------|
| `latitude` | `latitude` | Direct | Double value |
| `longtituede` | `longitude` | Direct | Note: Liferay has typo |

### Consumer Fields Mapping

| Liferay Field | OOAPI Field | Transformation | Notes |
|---------------|-------------|----------------|--------|
| `consumers` (string) | `consumers[]` | Generated object | Currently generates sample RIO consumer |
| `programID` | `consumers[0].educationOffererCode` | Mapped | - |
| `r_organizationHasProgram_c_organizationERC` | `consumers[0].educationLocationCode` | Mapped | - |
| `teachingLanguage` | `consumers[0].teachingLanguages[0]` | Array wrapper | - |
| `validTo` | `consumers[0].lastStartDate` | Mapped | - |
| - | `consumers[0].consumerKey` | Constant | Always "rio" |

## API Call Flow

1. **GET /programs** (Controller)
   - Calls `TransformService.transformToOOAPI(pageNumber, pageSize)`

2. **TransformService** processes:
   - Calls `LiferayService.getPrograms()` → Liferay API: `/o/c/programs`
   - For each program:
     - Calls `transformSingleProgram(lfProg)`
       - Calls `LiferayService.getAddressesForOrganization(orgId)` → Liferay API: `/o/c/organizations/{id}/address`
       - For each address:
         - Calls `transformSingleAddress(lfAddr)`
           - Calls `LiferayService.getGeolocationsForAddress(addressId)` → Liferay API: `/o/c/addresses/{id}/geolocations`
   - Applies pagination to transformed results
   - Returns OOAPI-compliant response

## Features Implemented

✅ **Program transformation** từ Liferay sang OOAPI standard
✅ **Nested API calls** cho Address và Geolocation
✅ **Pagination support** với pageNumber và pageSize
✅ **Picklist value extraction** cho các trường enum
✅ **LocalizedString wrapping** cho các trường text đa ngôn ngữ
✅ **Consumer generation** với RIO format
✅ **Error handling** và fallback values
✅ **Reactive programming** với Spring WebFlux (Mono/Flux)
✅ **Logging** chi tiết cho debugging

## Testing Commands

### PowerShell
```powershell
# Test với pagination
Invoke-WebRequest -Uri "http://localhost:9102/programs?pageNumber=1&pageSize=2" -UseBasicParsing | Select-Object -ExpandProperty Content | ConvertFrom-Json | ConvertTo-Json -Depth 10

# Test single program
Invoke-WebRequest -Uri "http://localhost:9102/programs/f3b1ab30-8a24-b976-b53a-cbe587780bb4" -UseBasicParsing | Select-Object -ExpandProperty Content

# Save to file
Invoke-WebRequest -Uri "http://localhost:9102/programs" -UseBasicParsing | Select-Object -ExpandProperty Content | Out-File -Encoding UTF8 programs_output.json
```

### cURL
```bash
# Test với pagination
curl -s "http://localhost:9102/programs?pageNumber=1&pageSize=2"

# Test single program
curl -s "http://localhost:9102/programs/f3b1ab30-8a24-b976-b53a-cbe587780bb4"

# Save to file
curl -s "http://localhost:9102/programs" -o programs_output.json
```

## Known Issues & Notes

1. **Unicode Encoding**: Tiếng Việt có thể hiển thị không đúng trong PowerShell terminal. Sử dụng Postman hoặc browser để xem đúng.

2. **Consumer Field**: Hiện tại đang generate consumer mẫu vì Liferay API trả về field `consumers` là empty string. Cần cập nhật logic nếu Liferay thêm dữ liệu consumer.

3. **Liferay Typos**: 
   - `frisrtStartDate` → should be `firstStartDate`
   - `longtituede` → should be `longitude`

4. **Empty Fields**: Một số trường như `parent`, `coordinators` trả về empty vì không có trong Liferay data.

## Next Steps

1. ✅ Implement program transformation
2. ✅ Add nested API calls for address & geolocation
3. ✅ Add pagination support
4. ⚠️ Enhance consumer parsing (if Liferay provides data)
5. 📝 Add validation for required fields
6. 📝 Add caching for better performance
7. 📝 Add unit tests
8. 📝 Add API documentation (Swagger/OpenAPI)
