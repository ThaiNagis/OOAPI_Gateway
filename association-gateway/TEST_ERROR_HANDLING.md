# Test Error Handling

## Đã cải thiện:
✅ Controller giờ trả về error message rõ ràng thay vì 500 generic error
✅ Extract error message từ Liferay API response
✅ Trả về HTTP status code đúng (400 Bad Request cho duplicate ID)

## Test trong Postman:

### Test 1: Tạo association mới (SUCCESS)
POST `http://localhost:9091/associations`

Body:
```json
{
  "associationId": "postman-test-UNIQUE-001",
  "associationType": "programOfferingAssociation",
  "role": "student",
  "state": "queued",
  "remoteState": "inProgress",
  "ext": {},
  "result": {
    "state": "inProgress",
    "pass": "passed",
    "comment": "Test",
    "score": "8.5",
    "resultDate": "2025-11-26",
    "ext": {},
    "studyLoad": "156"
  },
  "person": "650801df-f4dd-43da-4efa-c954050b8c07",
  "offering": "fba7a601-ee61-6b0b-37a9-2783f72e5311"
}
```

**Expected:** 200 OK với association data

---

### Test 2: Tạo lại với cùng ID (ERROR - CLEAR MESSAGE)
POST `http://localhost:9091/associations`

Body: **SAME AS ABOVE** (cùng associationId)

**Expected:** 400 Bad Request với response:
```json
{
  "error": "Liferay API Error",
  "message": "The Association ID is already in use. Please enter a unique Association ID.",
  "associationId": "postman-test-UNIQUE-001",
  "details": "..."
}
```

---

## Các lỗi thường gặp và message:

| Lỗi | HTTP Status | Message |
|------|-------------|---------|
| Duplicate Association ID | 400 | "The Association ID is already in use. Please enter a unique Association ID." |
| Invalid person/offering ERC | 400 | Liferay validation error message |
| Invalid picklist value | 400 | Liferay validation error message |
| Missing required field | 400 | Liferay validation error message |

---

## Lưu ý:
- Mỗi lần test, đổi `associationId` thành giá trị UNIQUE
- Hoặc xóa association cũ trong Liferay trước khi test lại
- Error response giờ có format JSON rõ ràng thay vì 500 generic error
