# OOAPI Associations Endpoint Documentation

## GET /api/ooapi/persons/{personId}/associations

Lấy danh sách các associations (enrollments) của một person.

### Path Parameters

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| personId | string | Yes | Person's External Reference Code (UUID) |

### Query Parameters

| Parameter | Type | Required | Default | Enum Values | Description |
|-----------|------|----------|---------|-------------|-------------|
| pageSize | integer | No | 10 | 10, 20, 50, 100, 250 | Số lượng items trên mỗi trang |
| pageNumber | integer | No | 1 | >= 1 | Số trang (bắt đầu từ 1) |
| consumer | string | No | - | - | Consumer key để filter |
| associationType | string | No | - | programOffering, courseOffering, componentOffering | Loại association |
| role | string | No | - | student, lecturer, teachingAssistant, coordinator, guest | Vai trò trong association |
| state | string | No | - | pending, canceled, denied, associated, queued | Trạng thái association |
| result-state | string | No | - | inProgress, postponed, completed, queued | Trạng thái kết quả |
| sort | string | No | associationId | associationId, -associationId, associationType, role, state | Sắp xếp (thêm `-` để giảm dần) |

### Picklist Values

#### Association Type (associationType)
- **programOffering**: Program Offering Association
- **courseOffering**: Course Offering Association  
- **componentOffering**: Component Offering Association

#### Association Role (role)
- **student**: Sinh viên
- **lecturer**: Giảng viên
- **teachingAssistant**: Trợ giảng
- **coordinator**: Coordinator
- **guest**: Guest

#### Association State (state)
- **pending**: Pending
- **canceled**: Canceled
- **denied**: Denied
- **associated**: Associated
- **queued**: Queued

#### Result State (result-state)
- **inProgress**: Đang thực hiện
- **postponed**: Hoãn
- **completed**: Hoàn thành
- **queued**: Chờ xử lý

### Examples

#### 1. Lấy tất cả associations với pagination
```http
GET /api/ooapi/persons/650801df-f4dd-43da-4efa-c954050b8c07/associations?pageSize=20&pageNumber=1
```

#### 2. Filter theo role = student
```http
GET /api/ooapi/persons/650801df-f4dd-43da-4efa-c954050b8c07/associations?role=student
```

#### 3. Filter theo associationType = courseOffering và state = associated
```http
GET /api/ooapi/persons/650801df-f4dd-43da-4efa-c954050b8c07/associations?associationType=courseOffering&state=associated
```

#### 4. Filter theo result-state = completed
```http
GET /api/ooapi/persons/650801df-f4dd-43da-4efa-c954050b8c07/associations?result-state=completed
```

#### 5. Sort theo associationType giảm dần
```http
GET /api/ooapi/persons/650801df-f4dd-43da-4efa-c954050b8c07/associations?sort=-associationType
```

#### 6. Kết hợp nhiều filters
```http
GET /api/ooapi/persons/650801df-f4dd-43da-4efa-c954050b8c07/associations?role=student&state=associated&result-state=completed&sort=associationId
```

### Response Example

```json
{
  "pageSize": 10,
  "pageNumber": 1,
  "items": [
    {
      "associationId": "123e4567-e89b-12d3-a456-426614174000",
      "associationType": "courseOffering",
      "role": "student",
      "state": "associated",
      "remoteState": null,
      "result": {
        "state": "completed",
        "pass": "passed",
        "comment": null,
        "score": 8.5,
        "resultDate": "2024-06-15",
        "studyLoad": {
          "studyLoadUnit": "ects",
          "value": 3
        }
      },
      "offering": {
        "offeringId": "456e7890-e89b-12d3-a456-426614174001",
        "name": [
          {
            "language": "vi-VN",
            "value": "Lập trình Java"
          }
        ],
        "abbreviation": "CT101",
        "addresses": [
          {
            "addressType": "postal",
            "street": "123 Đường ABC",
            "city": "Cần Thơ",
            "postalCode": "900000",
            "countryCode": "VN"
          }
        ],
        "priceInformation": [
          {
            "amount": 1500000,
            "currency": "VND",
            "displayAmount": [
              {
                "language": "vi-VN",
                "value": "1.500.000 VNĐ"
              }
            ]
          }
        ]
      },
      "academicSession": {
        "academicSessionId": "789e0123-e89b-12d3-a456-426614174002",
        "academicSessionType": "semester",
        "primaryCode": {
          "codeType": "identifier",
          "code": "HK2-2024"
        },
        "name": [
          {
            "language": "vi-VN",
            "value": "Học kỳ 2 năm 2024"
          }
        ],
        "startDate": "2024-01-15",
        "endDate": "2024-05-31",
        "year": "2024"
      }
    }
  ]
}
```

### Notes

- Tất cả các filters đều case-sensitive
- Sorting mặc định là tăng dần theo `associationId`
- Để sort giảm dần, thêm dấu `-` trước tên field (ví dụ: `-associationId`)
- Filter `result-state` chỉ áp dụng cho associations có result
- Pagination được áp dụng sau khi filter và sort
