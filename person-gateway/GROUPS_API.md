# OOAPI Groups Endpoint Documentation

## GET /api/ooapi/persons/{personId}/groups

Lấy danh sách các groups (nhóm học, lớp học) mà một person tham gia.

### Path Parameters

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| personId | string | Yes | Person's External Reference Code (UUID) hoặc numeric ID |

### Query Parameters

| Parameter | Type | Required | Default | Enum Values | Description |
|-----------|------|----------|---------|-------------|-------------|
| pageSize | integer | No | 10 | 10, 20, 50, 100, 250 | Số lượng items trên mỗi trang |
| pageNumber | integer | No | 1 | >= 1 | Số trang (bắt đầu từ 1) |

### Response Fields

| Field | Type | Description |
|-------|------|-------------|
| groupId | string | UUID của group (externalReferenceCode) |
| primaryCode | object | Mã chính của group |
| primaryCode.codeType | string | Loại mã (luôn là "identifier") |
| primaryCode.code | string | Mã group |
| groupType | string | Loại group (learning group, project group, etc.) |
| name | array | Tên group (đa ngôn ngữ) |
| description | array | Mô tả group (đa ngôn ngữ) |
| startDate | string | Ngày bắt đầu (YYYY-MM-DD) |
| endDate | string | Ngày kết thúc (YYYY-MM-DD) |
| personCount | integer | Số lượng người trong group |
| otherCodes | array | Các mã khác của group |
| organization | string | UUID của tổ chức quản lý group |

### Group Type Mapping

Mapping từ Liferay groupType sang OOAPI groupType:

| Liferay Key | OOAPI groupType | Description |
|-------------|-----------------|-------------|
| class | learning group | Lớp học |
| project | project group | Nhóm dự án |
| study | learning group | Nhóm học tập |

### Examples

#### 1. Lấy tất cả groups của một person
```http
GET /api/ooapi/persons/650801df-f4dd-43da-4efa-c954050b8c07/groups
```

#### 2. Lấy groups với pagination
```http
GET /api/ooapi/persons/650801df-f4dd-43da-4efa-c954050b8c07/groups?pageSize=20&pageNumber=1
```

#### 3. Sử dụng numeric personId
```http
GET /api/ooapi/persons/42915/groups
```

### Response Example

```json
{
  "pageSize": 10,
  "pageNumber": 1,
  "hasPreviousPage": false,
  "hasNextPage": false,
  "totalPages": 1,
  "items": [
    {
      "groupId": "00d47d73-039e-bcc3-0d9a-ce6095942db5",
      "primaryCode": {
        "codeType": "identifier",
        "code": "qw123"
      },
      "groupType": "learning group",
      "name": [
        {
          "language": "vi-VN",
          "value": "CT103_nhom01"
        }
      ],
      "description": [
        {
          "language": "vi-VN",
          "value": "Nhóm học 01 cấu trúc dữ liệu"
        }
      ],
      "startDate": "2023-01-01",
      "endDate": "2023-05-05",
      "personCount": 30,
      "otherCodes": [
        {
          "codeType": "identifier",
          "code": "qw123"
        }
      ],
      "organization": "23dc2206-3608-6edf-7783-3c3086e98f78"
    },
    {
      "groupId": "432e0fe2-19b2-dd17-fdd0-3e8dcb4de265",
      "primaryCode": {
        "codeType": "identifier",
        "code": "qw145"
      },
      "groupType": "learning group",
      "name": [
        {
          "language": "vi-VN",
          "value": "CT103_nhom02"
        }
      ],
      "description": [
        {
          "language": "vi-VN",
          "value": "Nhóm học 02 cấu trúc dữ liệu"
        }
      ],
      "startDate": "2023-01-01",
      "endDate": "2023-06-06",
      "personCount": 40,
      "otherCodes": [
        {
          "codeType": "identifier",
          "code": "qw145"
        }
      ],
      "organization": "23dc2206-3608-6edf-7783-3c3086e98f78"
    }
  ],
  "ext": null
}
```

### Error Responses

#### 404 Not Found
```json
{
  "status": "404",
  "title": "Not Found",
  "detail": "Groups not found for person: {personId}"
}
```

### Liferay API Mapping

**Source API**: `GET /o/c/personses/{personId}/groups`

| Liferay Field | OOAPI Field | Transformation |
|---------------|-------------|----------------|
| externalReferenceCode | groupId | Direct mapping |
| primaryCode | primaryCode.code | Wrapped in PrimaryCode object |
| groupsID | - | Not used in OOAPI |
| name | name[0].value | Wrapped in LocalizedString array (vi-VN) |
| description | description[0].value | Wrapped in LocalizedString array (vi-VN) |
| groupType.key | groupType | Mapped (class → learning group) |
| startDate | startDate | Date format conversion (ISO → YYYY-MM-DD) |
| endDate | endDate | Date format conversion (ISO → YYYY-MM-DD) |
| personCount | personCount | Direct mapping |
| otherCodes | otherCodes[0].code | Wrapped in Code array |
| r_organizationHasGroup_c_organizationERC | organization | Direct mapping (UUID) |

### Notes

- Endpoint hỗ trợ cả UUID (externalReferenceCode) và numeric ID cho personId
- Tất cả dates được convert từ ISO 8601 format sang YYYY-MM-DD
- Name và description được wrap trong LocalizedString array với language="vi-VN"
- groupType được map từ Liferay picklist key sang OOAPI standard values
- consumers field luôn null vì không có data trong Liferay
- ext field luôn null (có thể mở rộng sau)
- Pagination được áp dụng dựa trên response từ Liferay
