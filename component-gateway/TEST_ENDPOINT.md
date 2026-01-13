# Test GET /components/{componentId} Endpoint

## Thông tin Endpoint

### Endpoint mới đã triển khai:

1. **GET /components/{componentId}** - Lấy component theo ID
   - URL: `http://localhost:9097/components/{componentId}`
   - Method: GET
   - Response: OOAPI Component format

2. **GET /components/by-erc/{erc}** - Lấy component theo External Reference Code
   - URL: `http://localhost:9097/components/by-erc/{erc}`
   - Method: GET
   - Response: OOAPI Component format

## Ví dụ Test

### 1. Test với ID từ ví dụ của bạn (ID: 38983)

```bash
# PowerShell
Invoke-RestMethod -Uri "http://localhost:9097/components/38983" -Method Get | ConvertTo-Json -Depth 10

# hoặc sử dụng curl
curl http://localhost:9097/components/38983
```

### 2. Test với External Reference Code

```bash
# PowerShell
Invoke-RestMethod -Uri "http://localhost:9097/components/by-erc/27cf0627-23b8-648a-d489-639d4dc9dc77" -Method Get | ConvertTo-Json -Depth 10

# hoặc sử dụng curl
curl http://localhost:9097/components/by-erc/27cf0627-23b8-648a-d489-639d4dc9dc77
```

## Kết quả mong đợi

API sẽ trả về dữ liệu ở định dạng OOAPI bao gồm:

- **componentId**: External Reference Code của component
- **primaryCode**: Mã chính của component
- **componentType**: Loại component (test, lecture, etc.)
- **name**: Tên component (dạng LocalizedString)
- **abbreviation**: Tên viết tắt
- **modeOfDelivery**: Phương thức giảng dạy
- **duration**: Thời lượng
- **description**: Mô tả chi tiết
- **teachingLanguage**: Ngôn ngữ giảng dạy
- **learningOutcomes**: Kết quả học tập
- **enrollment**: Thông tin đăng ký
- **resources**: Tài nguyên
- **assessment**: Đánh giá
- **addresses**: Danh sách địa chỉ (bao gồm geolocation)
  - Lấy từ Organization liên kết
  - Bao gồm thông tin geolocation (latitude, longitude)
- **otherCodes**: Các mã khác
- **course**: ERC của Course liên kết
- **organization**: ERC của Organization liên kết

## Luồng dữ liệu

1. **Client** gọi GET `/components/{componentId}`
2. **ComponentController** nhận request
3. **TransformService** xử lý:
   - Gọi `LiferayService.getComponentById()` để lấy component data
   - Từ component data, lấy `organizationId`
   - Gọi `LiferayService.getAddressesForOrganization()` để lấy addresses
   - Với mỗi address, gọi `LiferayService.getGeolocationsForAddress()` để lấy geolocation
   - Transform tất cả dữ liệu sang định dạng OOAPI
4. **Response** được trả về client ở định dạng OOAPI

## Kiểm tra logs

Application sẽ log thông tin chi tiết:
- `🚀 Starting Component transformation to OOAPI for ID: {componentId}`
- `=== RAW Liferay Component Response for ID {id} ===`
- `=== RAW Liferay Address Response for Org {orgId} ===`
- `=== RAW Liferay Geolocation Response for Address {addressId} ===`
- `✅ Combining Component '{name}' with {count} addresses`
- `✅ Successfully transformed component ID: {componentId}`

## Troubleshooting

Nếu gặp lỗi 404:
- Kiểm tra xem componentId có tồn tại trong Liferay không
- Kiểm tra URL Liferay trong `application.yml`
- Kiểm tra authentication credentials

Nếu không có addresses hoặc geolocation:
- Kiểm tra xem component có liên kết với organization không
- Kiểm tra xem organization có addresses không
- Kiểm tra xem addresses có geolocations không
