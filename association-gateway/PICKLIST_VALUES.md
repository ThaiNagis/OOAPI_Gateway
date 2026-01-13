# Tất cả các giá trị picklist hợp lệ từ Liferay

## Association Type (3 giá trị)
- programOfferingAssociation
- CourseOfferingAssociation
- componentOfferingAssociation

## Role (3 giá trị)
- student
- lecturer
- teachingAssistant

## State (4 giá trị)
- inProgress
- postponed
- completed
- queued

## Remote State (4 giá trị)
- inProgress
- postponed
- completed
- queued

## Result State (4 giá trị)
- inProgress
- postponed
- completed
- queued

## Result Pass (3 giá trị)
- passed
- failed
- unknown

## Study Load (18 giá trị) - Chỉ dùng cho Program và Course
- 156
- 143
- 161
- 1
- 2
- 3
- 4
- 14
- 15
- 10
- 6
- 5
- 7
- 8
- 9
- 141
- 171
- 150

## Weight (integer) - Chỉ dùng cho Component
- Bất kỳ số nguyên nào (ví dụ: 10, 15, 20, etc.)

---

## Ví dụ JSON hợp lệ:

### 1. Program Offering Association
```json
{
  "associationId": "unique-id",
  "associationType": "programOfferingAssociation",
  "role": "student",
  "state": "queued",
  "remoteState": "inProgress",
  "result": {
    "state": "inProgress",
    "pass": "passed",
    "studyLoad": "156"
  },
  "person": "person-erc",
  "offering": "offering-erc"
}
```

### 2. Course Offering Association
```json
{
  "associationId": "unique-id",
  "associationType": "CourseOfferingAssociation",
  "role": "lecturer",
  "state": "completed",
  "remoteState": "completed",
  "result": {
    "state": "completed",
    "pass": "passed",
    "studyLoad": "143"
  },
  "person": "person-erc",
  "offering": "offering-erc"
}
```

### 3. Component Offering Association
```json
{
  "associationId": "unique-id",
  "associationType": "componentOfferingAssociation",
  "role": "teachingAssistant",
  "state": "postponed",
  "remoteState": "postponed",
  "result": {
    "state": "postponed",
    "pass": "unknown",
    "weight": 15
  },
  "person": "person-erc",
  "offering": "offering-erc"
}
```
