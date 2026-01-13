# Sample Data Examples

## Example 1: Full Education Specification

### Liferay Input
```json
{
  "id": 12345,
  "externalReferenceCode": "123e4567-e89b-12d3-a456-426614174000",
  "educationSpecificationID": 1001,
  "name": "Cử nhân Công nghệ Hóa học",
  "abbreviation": "CNHH",
  "link": "https://ctu.edu.vn/programs/chemical-technology",
  "fieldsOfStudy": "0732",
  "learningOutcomes": "Sinh viên có kiến thức chuyên sâu về công nghệ hóa học, kỹ năng thực hành và nghiên cứu khoa học.",
  "validFrom": "2024-01-01",
  "validTo": "2028-12-31",
  "educationSpecificationType": {
    "key": "program",
    "name": "Program",
    "name_i18n": {
      "vi-VN": "Chương trình",
      "en-GB": "Program"
    }
  },
  "formalDocument": {
    "key": "diploma",
    "name": "Diploma",
    "name_i18n": {
      "vi-VN": "Bằng tốt nghiệp",
      "en-GB": "Diploma"
    }
  },
  "level": {
    "key": "bachelor",
    "name": "Bachelor",
    "name_i18n": {
      "vi-VN": "Cử nhân",
      "en-GB": "Bachelor"
    }
  },
  "sector": {
    "key": "university_education",
    "name": "University Education",
    "name_i18n": {
      "vi-VN": "Giáo dục đại học",
      "en-GB": "University Education"
    }
  },
  "levelOfQualification": {
    "key": "level_6",
    "name": "6",
    "name_i18n": {
      "vi-VN": "Bậc 6",
      "en-GB": "Level 6"
    }
  },
  "studyLoad": {
    "key": "ects_180",
    "name": "180",
    "name_i18n": {
      "vi-VN": "180 tín chỉ",
      "en-GB": "180 credits"
    }
  },
  "r_educationSpecifications_c_organizationId": 100,
  "r_educationSpecifications_c_organizationERC": "org-ctu-main"
}
```

### OOAPI Output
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
      "value": "Cử nhân Công nghệ Hóa học"
    }
  ],
  "abbreviation": "CNHH",
  "formalDocument": "diploma",
  "level": "bachelor",
  "sector": "university_education",
  "levelOfQualification": "6",
  "fieldsOfStudy": "0732",
  "studyLoad": {
    "studyLoadUnit": "ects",
    "value": 180
  },
  "learningOutcomes": [
    [
      {
        "language": "vi-VN",
        "value": "Sinh viên có kiến thức chuyên sâu về công nghệ hóa học, kỹ năng thực hành và nghiên cứu khoa học."
      }
    ]
  ],
  "link": "https://ctu.edu.vn/programs/chemical-technology",
  "organization": "org-ctu-main",
  "consumers": [],
  "validFrom": "2024-01-01",
  "validTo": "2028-12-31",
  "ext": {
    "educationSpecificationType": {
      "key": "program",
      "name": "Program",
      "name_i18n": {
        "vi-VN": "Chương trình",
        "en-GB": "Program"
      }
    },
    "formalDocument": {
      "key": "diploma",
      "name": "Diploma",
      "name_i18n": {
        "vi-VN": "Bằng tốt nghiệp",
        "en-GB": "Diploma"
      }
    },
    "level": {
      "key": "bachelor",
      "name": "Bachelor",
      "name_i18n": {
        "vi-VN": "Cử nhân",
        "en-GB": "Bachelor"
      }
    },
    "sector": {
      "key": "university_education",
      "name": "University Education",
      "name_i18n": {
        "vi-VN": "Giáo dục đại học",
        "en-GB": "University Education"
      }
    },
    "levelOfQualification": {
      "key": "level_6",
      "name": "6",
      "name_i18n": {
        "vi-VN": "Bậc 6",
        "en-GB": "Level 6"
      }
    },
    "studyLoad": {
      "key": "ects_180",
      "name": "180",
      "name_i18n": {
        "vi-VN": "180 tín chỉ",
        "en-GB": "180 credits"
      }
    }
  }
}
```

## Example 2: Minimal Education Specification

### Liferay Input
```json
{
  "id": 99999,
  "externalReferenceCode": "minimal-edu-spec",
  "educationSpecificationID": 9999,
  "name": "Basic Program"
}
```

### OOAPI Output
```json
{
  "educationSpecificationId": "minimal-edu-spec",
  "primaryCode": {
    "codeType": "identifier",
    "code": "9999"
  },
  "otherCodes": [
    {
      "codeType": "liferayId",
      "code": "99999"
    }
  ],
  "name": [
    {
      "language": "vi-VN",
      "value": "Basic Program"
    }
  ],
  "consumers": [],
  "ext": {}
}
```

## Example 3: Education Specification with Parent-Child Relationship

### Liferay Input
```json
{
  "id": 20001,
  "externalReferenceCode": "child-edu-spec-001",
  "educationSpecificationID": 2001,
  "name": "Chuyên ngành Kỹ thuật Hóa dầu",
  "abbreviation": "KTHD",
  "r_children_c_educationSpecificationId": 12345,
  "r_children_c_educationSpecificationERC": "123e4567-e89b-12d3-a456-426614174000",
  "children": [
    "course-001",
    "course-002",
    "course-003"
  ],
  "educationSpecificationType": {
    "key": "specialization",
    "name": "Specialization"
  },
  "r_educationSpecifications_c_organizationERC": "org-ctu-main"
}
```

### OOAPI Output
```json
{
  "educationSpecificationId": "child-edu-spec-001",
  "primaryCode": {
    "codeType": "identifier",
    "code": "2001"
  },
  "otherCodes": [
    {
      "codeType": "liferayId",
      "code": "20001"
    }
  ],
  "educationSpecificationType": "specialization",
  "name": [
    {
      "language": "vi-VN",
      "value": "Chuyên ngành Kỹ thuật Hóa dầu"
    }
  ],
  "abbreviation": "KTHD",
  "parent": "123e4567-e89b-12d3-a456-426614174000",
  "children": [
    "course-001",
    "course-002",
    "course-003"
  ],
  "organization": "org-ctu-main",
  "consumers": [],
  "ext": {
    "educationSpecificationType": {
      "key": "specialization",
      "name": "Specialization"
    }
  }
}
```

## Example 4: Paginated Response

### Liferay Input
```json
{
  "totalCount": 75,
  "page": 2,
  "pageSize": 10,
  "lastPage": 8,
  "items": [
    {
      "id": 1,
      "externalReferenceCode": "spec-001",
      "name": "Program 1"
    },
    {
      "id": 2,
      "externalReferenceCode": "spec-002",
      "name": "Program 2"
    }
  ]
}
```

### OOAPI Output
```json
{
  "pageSize": 10,
  "pageNumber": 2,
  "hasPreviousPage": true,
  "hasNextPage": true,
  "totalPages": 8,
  "items": [
    {
      "educationSpecificationId": "spec-001",
      "primaryCode": {
        "codeType": "identifier",
        "code": null
      },
      "otherCodes": [
        {
          "codeType": "liferayId",
          "code": "1"
        }
      ],
      "name": [
        {
          "language": "vi-VN",
          "value": "Program 1"
        }
      ],
      "consumers": [],
      "ext": {}
    },
    {
      "educationSpecificationId": "spec-002",
      "primaryCode": {
        "codeType": "identifier",
        "code": null
      },
      "otherCodes": [
        {
          "codeType": "liferayId",
          "code": "2"
        }
      ],
      "name": [
        {
          "language": "vi-VN",
          "value": "Program 2"
        }
      ],
      "consumers": [],
      "ext": {}
    }
  ],
  "ext": {}
}
```

## Example 5: Invalid StudyLoad Handling

### Liferay Input
```json
{
  "id": 30001,
  "externalReferenceCode": "spec-with-invalid-studyload",
  "name": "Test Program",
  "studyLoad": {
    "key": "invalid",
    "name": "not_a_number"
  }
}
```

### OOAPI Output
```json
{
  "educationSpecificationId": "spec-with-invalid-studyload",
  "primaryCode": {
    "codeType": "identifier",
    "code": null
  },
  "otherCodes": [
    {
      "codeType": "liferayId",
      "code": "30001"
    }
  ],
  "name": [
    {
      "language": "vi-VN",
      "value": "Test Program"
    }
  ],
  "studyLoad": {
    "studyLoadUnit": "ects"
  },
  "consumers": [],
  "ext": {
    "studyLoad": {
      "key": "invalid",
      "name": "not_a_number"
    }
  }
}
```

**Note:** Khi studyLoad không parse được thành số, giá trị `value` sẽ là `null` và service sẽ log warning.

## Testing with cURL

### Get all education specifications
```bash
curl -X GET http://localhost:8080/api/education-specifications
```

### Get single education specification by ID
```bash
curl -X GET http://localhost:8080/api/education-specifications/12345
```

## Common Field Values

### educationSpecificationType
- `program` - Chương trình đào tạo
- `course` - Học phần
- `module` - Module
- `specialization` - Chuyên ngành

### level
- `bachelor` - Cử nhân
- `master` - Thạc sĩ
- `doctorate` - Tiến sĩ
- `associate` - Cao đẳng

### formalDocument
- `diploma` - Bằng tốt nghiệp
- `certificate` - Chứng chỉ
- `degree` - Văn bằng

### sector
- `university_education` - Giáo dục đại học
- `higher_professional_education` - Giáo dục chuyên nghiệp cao đẳng

### levelOfQualification (EQF levels)
- `5` - Short cycle (2 years)
- `6` - Bachelor
- `7` - Master
- `8` - Doctorate
