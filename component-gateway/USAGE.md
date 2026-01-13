# Hướng dẫn Test Endpoint mới

## URL mới

### Endpoint đã được cập nhật:

**GET /api/ooapi/components/{componentId}**

- Base URL: `http://localhost:9097`
- Full Path: `/api/ooapi/components/{componentId}`
- Tham số `{componentId}` có thể là:
  - **ERC (UUID)**: `27cf0627-23b8-648a-d489-639d4dc9dc77`
  - **ID số**: `38983`

## Ví dụ Test

### 1. Test với ERC (External Reference Code)

```powershell
# PowerShell
Invoke-RestMethod -Uri "http://localhost:9097/api/ooapi/components/27cf0627-23b8-648a-d489-639d4dc9dc77" -Method Get | ConvertTo-Json -Depth 10

# Hoặc dùng curl
curl http://localhost:9097/api/ooapi/components/27cf0627-23b8-648a-d489-639d4dc9dc77
```

### 2. Test với ID số

```powershell
# PowerShell
Invoke-RestMethod -Uri "http://localhost:9097/api/ooapi/components/38983" -Method Get | ConvertTo-Json -Depth 10

# Hoặc dùng curl
curl http://localhost:9097/api/ooapi/components/38983
```

## Cách hoạt động

Endpoint tự động nhận diện loại componentId:
- **Nếu là số** (ví dụ: `38983`) → Gọi Liferay API: `GET /o/c/components/{id}`
- **Nếu là UUID** (ví dụ: `27cf0627-23b8-648a-d489-639d4dc9dc77`) → Gọi Liferay API: `GET /o/c/components/by-external-reference-code/{erc}`

## Kết quả mong đợi

```json
{
  "componentId": "27cf0627-23b8-648a-d489-639d4dc9dc77",
  "primaryCode": {
    "codeType": "identifier",
    "code": "123qe"
  },
  "componentType": "test",
  "name": [
    {
      "language": "vi-VN",
      "value": "Thi thực hành CTDL"
    }
  ],
  "abbreviation": "Thi thực hành CTDL",
  "modeOfDelivery": ["situated"],
  "duration": "45 phút",
  "description": [
    {
      "language": "vi-VN",
      "value": "Thi cuối kì thực hành CTDL"
    }
  ],
  "teachingLanguage": "VN",
  "learningOutcomes": [[
    {
      "language": "vi-VN",
      "value": "Có kiến thức về lập trình cấu trúc"
    }
  ]],
  "enrollment": [
    {
      "language": "vi-VN",
      "value": "HTQL"
    }
  ],
  "resources": ["tư viện"],
  "assessment": [
    {
      "language": "vi-VN",
      "value": "trung bình"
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
      }
    }
  ],
  "otherCodes": [
    {
      "codeType": "legacyCode",
      "code": "123qe"
    },
    {
      "codeType": "liferayId",
      "code": "38983"
    }
  ],
  "course": "8f311dc1-9be9-b600-3968-25cb868e5511",
  "organization": "23dc2206-3608-6edf-7783-3c3086e98f78",
  "consumers": [],
  "ext": {}
}
```

## Lưu ý

- Application sử dụng Spring DevTools nên sẽ tự động reload khi có thay đổi code
- Nếu không reload tự động, bạn có thể restart bằng: `mvn spring-boot:run`
- Kiểm tra logs để debug nếu có lỗi
