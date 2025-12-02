# API Examples for Unified OOAPI Gateway

This file contains example requests for all major endpoints.

## Base URL
```
http://localhost:8080
```

---

## 🔐 Authentication

### Login
```bash
POST /auth/login
Content-Type: application/json

{
  "username": "test@liferay.com",
  "password": "admin"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "test@liferay.com",
  "role": "USER",
  "expiresIn": 86400000
}
```

### Use Token in Requests
```bash
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

---

## 📚 Academic Sessions

### Get All Academic Sessions
```bash
GET /api/ooapi/academic-sessions?pageNumber=1&pageSize=10
```

### Get Single Academic Session
```bash
GET /api/ooapi/academic-sessions/{academicSessionId}
```

### Get Offerings of Academic Session
```bash
GET /api/ooapi/academic-sessions/{academicSessionId}/offerings?pageNumber=1&pageSize=10
```

---

## 🔗 Associations

### Get All Associations
```bash
GET /association
```

### Get Single Association
```bash
GET /association/{associationId}
```

### Create Association
```bash
POST /association
Content-Type: application/json

{
  "associationType": "componentOffering",
  "result": "passed",
  "state": "associated"
}
```

---

## 🏢 Buildings

### Get All Buildings
```bash
GET /api/ooapi/buildings?pageNumber=1&pageSize=10
```

### Get Buildings by Name
```bash
GET /api/ooapi/buildings?pageNumber=1&pageSize=10&name=Building A
```

### Get Single Building
```bash
GET /api/ooapi/buildings/{buildingId}
```

### Get Rooms in Building
```bash
GET /api/ooapi/buildings/{buildingId}/rooms?pageNumber=1&pageSize=10
```

---

## 📦 Components

### Get Component Details
```bash
GET /api/ooapi/components/{componentId}
```

### Get Offerings of Component
```bash
GET /api/ooapi/components/{componentId}/offerings?pageNumber=1&pageSize=10
```

---

## 📖 Courses

### Get All Courses
```bash
GET /api/ooapi/courses?pageNumber=1&pageSize=10
```

### Get Courses by Type
```bash
GET /api/ooapi/courses?pageNumber=1&pageSize=10&type=module
```

### Get Single Course
```bash
GET /api/ooapi/courses/{courseId}
```

### Get Components of Course
```bash
GET /api/ooapi/courses/{courseId}/components?pageNumber=1&pageSize=10
```

### Get Offerings of Course
```bash
GET /api/ooapi/courses/{courseId}/offerings?pageNumber=1&pageSize=10
```

---

## 🎓 Education Specifications

### Get All Education Specifications (Legacy Endpoint)
```bash
GET /api/ooapi/educationspecifications?pageNumber=1&pageSize=10
```

### Get Single Education Specification (Legacy)
```bash
GET /api/ooapi/educationspecifications/{id}
```

### Get Single Education Specification
```bash
GET /api/ooapi/education-specifications/{educationSpecificationId}
```

### Get Child Education Specifications
```bash
GET /api/ooapi/education-specifications/{educationSpecificationId}/education-specifications?pageNumber=1&pageSize=10
```

### Get Courses of Education Specification
```bash
GET /api/ooapi/education-specifications/{educationSpecificationId}/courses?pageNumber=1&pageSize=10
```

### Get Programs of Education Specification
```bash
GET /api/ooapi/education-specifications/{educationSpecificationId}/programs?pageNumber=1&pageSize=10
```

---

## 👥 Groups

### Get All Groups
```bash
GET /api/ooapi/groups?pageNumber=1&pageSize=10
```

### Get Groups by Type
```bash
GET /api/ooapi/groups?pageNumber=1&pageSize=10&type=course-group
```

### Get Single Group
```bash
GET /api/ooapi/groups/{groupId}
```

### Get Persons in Group
```bash
GET /api/ooapi/groups/{groupId}/persons?pageNumber=1&pageSize=10
```

---

## 📰 News Feeds & Items

### Get All News Feeds
```bash
GET /api/ooapi/news-feeds?pageNumber=1&pageSize=10
```

### Get Single News Feed
```bash
GET /api/ooapi/news-feeds/{newsFeedId}
```

### Get News Items in Feed
```bash
GET /api/ooapi/news-feeds/{newsFeedId}/news-items?pageNumber=1&pageSize=10
```

### Get Single News Item
```bash
GET /api/ooapi/news-items/{newsItemId}
```

---

## 📅 Offerings

### Get Single Offering
```bash
GET /api/ooapi/offerings/{offeringId}
```

### Get Groups of Offering
```bash
GET /api/ooapi/offerings/{offeringId}/groups?pageNumber=1&pageSize=10
```

### Get Associations of Offering
```bash
GET /api/ooapi/offerings/{offeringId}/associations?pageNumber=1&pageSize=10
```

---

## 🏛️ Organizations

### Get All Organizations
```bash
GET /api/ooapi/organizations?pageNumber=1&pageSize=10
```

### Get Single Organization
```bash
GET /api/ooapi/organizations/{organizationId}
```

### Get Programs of Organization
```bash
GET /api/ooapi/organizations/{organizationId}/programs?pageNumber=1&pageSize=10
```

### Get Courses of Organization
```bash
GET /api/ooapi/organizations/{organizationId}/courses?pageNumber=1&pageSize=10
```

### Get Components of Organization
```bash
GET /api/ooapi/organizations/{organizationId}/components?pageNumber=1&pageSize=10
```

### Get Offerings of Organization
```bash
GET /api/ooapi/organizations/{organizationId}/offerings?pageNumber=1&pageSize=10
```

### Get Groups of Organization
```bash
GET /api/ooapi/organizations/{organizationId}/groups?pageNumber=1&pageSize=10
```

### Get Education Specifications of Organization
```bash
GET /api/ooapi/organizations/{organizationId}/education-specifications?pageNumber=1&pageSize=10
```

---

## 👤 Persons

### Get All Persons
```bash
GET /api/ooapi/persons?pageNumber=1&pageSize=10
```

### Get Persons by Name
```bash
GET /api/ooapi/persons?pageNumber=1&pageSize=10&givenName=John&surname=Doe
```

### Get Persons by Email
```bash
GET /api/ooapi/persons?pageNumber=1&pageSize=10&mail=john.doe@example.com
```

### Get Single Person
```bash
GET /api/ooapi/persons/{personId}
```

### Get Associations of Person
```bash
GET /api/ooapi/persons/{personId}/associations?pageNumber=1&pageSize=10
```

### Get Groups of Person
```bash
GET /api/ooapi/persons/{personId}/groups?pageNumber=1&pageSize=10
```

### Create New Person
```bash
POST /api/ooapi/persons
Content-Type: application/json

{
  "givenName": "John",
  "surname": "Doe",
  "displayName": "John Doe",
  "activeEnrollment": true,
  "dateOfBirth": "1990-01-01",
  "cityOfBirth": "Can Tho",
  "countryOfBirth": "VN",
  "nationality": "VN",
  "mail": "john.doe@example.com",
  "telephoneNumber": "+84123456789",
  "mobileNumber": "+84987654321",
  "photoSocial": "https://example.com/photo.jpg",
  "gender": "M"
}
```

---

## 🎯 Programs

### Get All Programs
```bash
GET /api/ooapi/programs?pageNumber=1&pageSize=10
```

### Get Programs by Type
```bash
GET /api/ooapi/programs?pageNumber=1&pageSize=10&type=bachelor
```

### Get Single Program
```bash
GET /api/ooapi/programs/{programId}
```

### Get Child Programs
```bash
GET /api/ooapi/programs/{programId}/programs?pageNumber=1&pageSize=10
```

### Get Courses of Program
```bash
GET /api/ooapi/programs/{programId}/courses?pageNumber=1&pageSize=10
```

### Get Offerings of Program
```bash
GET /api/ooapi/programs/{programId}/offerings?pageNumber=1&pageSize=10
```

---

## 🚪 Rooms

### Get All Rooms
```bash
GET /api/ooapi/rooms?pageNumber=1&pageSize=10
```

### Get Rooms by Name
```bash
GET /api/ooapi/rooms?pageNumber=1&pageSize=10&name=Room A101
```

### Get Rooms by Abbreviation
```bash
GET /api/ooapi/rooms?pageNumber=1&pageSize=10&abbreviation=A101
```

### Get Rooms by Capacity
```bash
GET /api/ooapi/rooms?pageNumber=1&pageSize=10&totalSeats=50
```

### Get Single Room
```bash
GET /api/ooapi/rooms/{roomId}
```

---

## 🐛 Debug Endpoints

### Debug Liferay Buildings
```bash
GET /debug/liferay
```

### Debug Liferay Rooms
```bash
GET /debug/liferay/rooms
GET /debug/liferay/rooms/{roomId}
```

### Debug Liferay Academic Sessions
```bash
GET /debug/liferay-academic-sessions
```

### Debug Liferay Offerings
```bash
GET /debug/liferay-offerings/{academicSessionId}/{relationshipKey}
GET /debug/liferay-offerings/{offeringId}
```

### Debug Liferay News Feeds
```bash
GET /debug/liferay-newsfeeds
```

### Debug Liferay Groups
```bash
GET /debug/liferay-groups
```

### Debug Liferay Organizations
```bash
GET /debug/liferay-organizations
```

### Debug Liferay Persons
```bash
GET /debug/liferay-persons
```

---

## 📊 Actuator Endpoints

### Health Check
```bash
GET /actuator/health
```

### Application Info
```bash
GET /actuator/info
```

### Metrics (Requires ADMIN role)
```bash
GET /actuator/metrics
Authorization: Bearer {admin-token}
```

### Environment (Requires ADMIN role)
```bash
GET /actuator/env
Authorization: Bearer {admin-token}
```

### Loggers (Requires ADMIN role)
```bash
GET /actuator/loggers
Authorization: Bearer {admin-token}
```

### Mappings (Requires ADMIN role)
```bash
GET /actuator/mappings
Authorization: Bearer {admin-token}
```

---

## 💡 Tips

1. **Pagination**: All list endpoints support `pageNumber` and `pageSize` parameters
2. **Filtering**: Many endpoints support query parameter filtering (name, type, etc.)
3. **Authentication**: Most endpoints are public, but some require JWT token
4. **Rate Limiting**: Maximum 100 requests per minute per IP
5. **CORS**: Enabled for localhost origins

---

## 🔍 Testing with cURL

```bash
# Get token
TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test@liferay.com","password":"admin"}' \
  | jq -r '.token')

# Use token
curl http://localhost:8080/api/ooapi/programs \
  -H "Authorization: Bearer $TOKEN"
```

---

## 🔍 Testing with PowerShell

```powershell
# Get token
$loginBody = @{
    username = "test@liferay.com"
    password = "admin"
} | ConvertTo-Json

$loginResponse = Invoke-RestMethod -Uri "http://localhost:8080/auth/login" `
                                   -Method POST `
                                   -Body $loginBody `
                                   -ContentType "application/json"

$token = $loginResponse.token

# Use token
$headers = @{
    "Authorization" = "Bearer $token"
}

Invoke-RestMethod -Uri "http://localhost:8080/api/ooapi/programs" `
                  -Headers $headers
```
