# Liferay Headless API to OOAPI Mapping

## Overview
Tài liệu này mô tả cách chuyển đổi dữ liệu từ Liferay Headless API sang định dạng OOAPI chuẩn.

## Education Specification Mapping

### Response Structure

| Liferay Field | OOAPI Field | Transformation |
|---------------|-------------|----------------|
| `pageSize` | `pageSize` | Direct mapping |
| `page` | `pageNumber` | Direct mapping |
| `lastPage` | `totalPages` | Direct mapping |
| `items` | `items` | Transform each item |

### Education Specification Item Mapping

| Liferay Field | OOAPI Field | Type | Transformation |
|---------------|-------------|------|----------------|
| `externalReferenceCode` | `educationSpecificationId` | String | Direct mapping |
| `educationSpecificationID` | `primaryCode.code` | String | Convert Long to String |
| - | `primaryCode.codeType` | String | Fixed value: "identifier" |
| `id` | `otherCodes[0].code` | String | Convert Long to String |
| - | `otherCodes[0].codeType` | String | Fixed value: "liferayId" |
| `educationSpecificationType.key` | `educationSpecificationType` | String | Extract 'key' from picklist |
| `name` | `name[0].value` | LocalizedString[] | Wrap in array with language "vi-VN" |
| `abbreviation` OR `organization.shortName` | `abbreviation` | String | Use abbreviation if exists, fallback to org shortName |
| - | `description` | LocalizedString[] | Always null (not available in Liferay) |
| `formalDocument.key` | `formalDocument` | String | Extract 'key' from picklist |
| `level.key` | `level` | String | Extract 'key' from picklist |
| `sector.key` | `sector` | String | Extract 'key' from picklist |
| `levelOfQualification.name` | `levelOfQualification` | String | Extract 'name' from picklist |
| `fieldsOfStudy` | `fieldsOfStudy` | String | Direct mapping |
| `studyLoad.name` | `studyLoad.value` | Integer | Parse integer from picklist name |
| - | `studyLoad.studyLoadUnit` | String | Fixed value: "ects" |
| `learningOutcomes` | `learningOutcomes[0][0].value` | LocalizedString[][] | Wrap string in nested array |
| `link` | `link` | String | Direct mapping |
| `r_children_c_educationSpecificationERC` | `parent` | String | Parent ERC |
| `children` | `children` | String[] | Direct mapping |
| `r_educationSpecifications_c_organizationERC` | `organization` | String | Organization ERC |
| - | `consumers` | Consumer[] | Empty array |
| `validFrom` | `validFrom` | LocalDate | Direct mapping |
| `validTo` | `validTo` | LocalDate | Direct mapping |
| Original picklist objects | `ext.*` | Object | Store original Liferay picklist objects for reference |

## Picklist Mapping Strategy

Liferay sử dụng picklist với cấu trúc:
```json
{
  "key": "program",
  "name": "Program",
  "name_i18n": { ... }
}
```

OOAPI mapping rules:
- Đối với các trường kiểu type/enum: sử dụng `key` (ví dụ: educationSpecificationType, formalDocument, level, sector)
- Đối với levelOfQualification: sử dụng `name` (thường là số như "6", "7")
- Đối với studyLoad: parse `name` thành integer

## Null Handling

- Tất cả các OOAPI DTOs sử dụng `@JsonInclude(JsonInclude.Include.NON_NULL)`
- Các trường không có dữ liệu sẽ không xuất hiện trong JSON response
- Consumers luôn là empty array nếu không có data

## Extension Fields (ext)

Các picklist objects gốc từ Liferay được lưu trong `ext` để:
- Giữ lại thông tin đa ngôn ngữ (`name_i18n`)
- Cho phép client sử dụng cả `key` và `name`
- Truy xuất metadata bổ sung

Ví dụ ext object:
```json
{
  "ext": {
    "formalDocument": {
      "key": "diploma",
      "name": "Diploma",
      "name_i18n": {
        "en-GB": "Diploma",
        "vi-VN": "Bằng tốt nghiệp"
      }
    }
  }
}
```

## Language Codes

- Vietnamese: `vi-VN`
- English (UK): `en-GB`

## Example Transformation

### Input (Liferay):
```json
{
  "id": 12345,
  "externalReferenceCode": "123e4567-e89b-12d3-a456-426614174000",
  "educationSpecificationID": 1001,
  "name": "Công nghệ Hóa học",
  "abbreviation": "CNHH",
  "educationSpecificationType": {
    "key": "program",
    "name": "Program"
  },
  "studyLoad": {
    "key": "ects_180",
    "name": "180"
  },
  "r_educationSpecifications_c_organizationERC": "org-456"
}
```

### Output (OOAPI):
```json
{
  "educationSpecificationId": "123e4567-e89b-12d3-a456-426614174000",
  "primaryCode": {
    "codeType": "identifier",
    "code": "1001"
  },
  "otherCodes": [
    {
      "codeType": "liferayId",
      "code": "12345"
    }
  ],
  "educationSpecificationType": "program",
  "name": [
    {
      "language": "vi-VN",
      "value": "Công nghệ Hóa học"
    }
  ],
  "abbreviation": "CNHH",
  "studyLoad": {
    "studyLoadUnit": "ects",
    "value": 180
  },
  "organization": "org-456",
  "consumers": [],
  "ext": {
    "educationSpecificationType": {
      "key": "program",
      "name": "Program"
    },
    "studyLoad": {
      "key": "ects_180",
      "name": "180"
    }
  }
}
```

## Notes

1. **Reactive Programming**: Service sử dụng Project Reactor (Mono/Flux) để xử lý bất đồng bộ
2. **Organization Lookup**: Thông tin Organization được fetch riêng biệt từ API
3. **Error Handling**: StudyLoad parsing có error handling khi không parse được integer
4. **Logging**: Sử dụng SLF4J để log warnings khi có vấn đề với data transformation
