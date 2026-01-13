# Test Groups Endpoint

## Manual Testing

### 1. Khởi động server
```bash
.\mvnw.cmd spring-boot:run
```

### 2. Test với browser hoặc Postman

#### Test với personId = 42915 (từ data mẫu)
```
GET http://localhost:9101/api/ooapi/persons/42915/groups
```

Expected Response:
- 2 groups (CT103_nhom01 và CT103_nhom02)
- groupType: "learning group"
- personCount: 30 và 40
- startDate, endDate được format về YYYY-MM-DD

#### Test với pagination
```
GET http://localhost:9101/api/ooapi/persons/42915/groups?pageSize=1&pageNumber=1
```

Expected:
- 1 item per page
- hasPreviousPage: false
- hasNextPage: true (nếu có nhiều hơn 1 group)

### 3. Expected Response Structure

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
    }
  ]
}
```

### 4. Verify Transformations

Kiểm tra các transformations đã đúng:

✅ **externalReferenceCode** → **groupId** (UUID)  
✅ **primaryCode** → **primaryCode.code** (wrapped in object)  
✅ **name** → **name[0].value** (LocalizedString array)  
✅ **description** → **description[0].value** (LocalizedString array)  
✅ **groupType.key="class"** → **groupType="learning group"**  
✅ **startDate** → Convert "2023-01-01T00:00:00.000Z" → "2023-01-01"  
✅ **endDate** → Convert "2023-05-05T00:00:00.000Z" → "2023-05-05"  
✅ **personCount** → Direct mapping  
✅ **otherCodes** → **otherCodes[0].code** (wrapped in array)  
✅ **r_organizationHasGroup_c_organizationERC** → **organization**

### 5. Alternative Testing (if Invoke-RestMethod causes shutdown)

Use curl or browser directly:
```bash
curl http://localhost:9101/api/ooapi/persons/42915/groups
```

Or open in browser:
```
http://localhost:9101/api/ooapi/persons/42915/groups
```

### 6. Test với UUID personId

Nếu có UUID của person trong data Liferay:
```
GET http://localhost:9101/api/ooapi/persons/{personERC}/groups
```

Ví dụ:
```
GET http://localhost:9101/api/ooapi/persons/650801df-f4dd-43da-4efa-c954050b8c07/groups
```

## Notes

- Server đang chạy trên port 9101
- Liferay API: http://192.168.1.5:8080
- Endpoint source: `/o/c/personses/{personId}/groups`
- Authentication: Basic Auth (test@liferay.com / 123)
