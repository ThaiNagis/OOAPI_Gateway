# Hướng dẫn Test API với Postman

## 🚀 Quick Start

Application đang chạy tại: **http://localhost:9092**

## 📋 Các Endpoints cần test

### 1. Public Endpoints (Không cần token)
- ✅ `GET /api/ooapi/educationspecifications` - OOAPI public
- ✅ `POST /auth/login` - Login
- ✅ `GET /actuator/health` - Health check

### 2. Protected Endpoints (Cần JWT token)
- 🔒 `GET /api/education-specifications` - Liferay API (cần USER/ADMIN)
- 🔒 `GET /actuator/**` - Actuator metrics (cần ADMIN)

---

## 📌 BƯỚC 1: Test Public Endpoints (Không cần authentication)

### ✅ Test OOAPI Endpoint

**Method:** `GET`  
**URL:** `http://localhost:9092/api/ooapi/educationspecifications`

**Postman Steps:**
1. Tạo New Request
2. Chọn method: `GET`
3. Nhập URL: `http://localhost:9092/api/ooapi/educationspecifications`
4. Click **Send**

**Browser:**
Mở trực tiếp: http://localhost:9092/api/ooapi/educationspecifications

**Expected Response:**
```json
{
  "pageSize": 10,
  "pageNumber": 1,
  "hasPreviousPage": false,
  "hasNextPage": true,
  "totalPages": 5,
  "items": [
    {
      "educationSpecificationId": "123e4567...",
      "primaryCode": {
        "codeType": "identifier",
        "code": "1001"
      },
      "name": [
        {
          "language": "vi-VN",
          "value": "Công nghệ Hóa học"
        }
      ],
      ...
    }
  ]
}
```

### ✅ Test Health Check

**Method:** `GET`  
**URL:** `http://localhost:9092/actuator/health`

**Browser:**
http://localhost:9092/actuator/health

**Expected Response:**
```json
{
  "status": "UP"
}
```

---

## 📌 BƯỚC 2: Login để lấy JWT Token

### 🔑 Login với ADMIN

**Method:** `POST`  
**URL:** `http://localhost:9092/auth/login`

**Postman Steps:**
1. Tạo New Request
2. Chọn method: `POST`
3. URL: `http://localhost:9092/auth/login`
4. Tab **Headers**: 
   - Key: `Content-Type`
   - Value: `application/json`
5. Tab **Body**:
   - Chọn `raw`
   - Chọn type: `JSON`
   - Nhập:
   ```json
   {
     "username": "admin",
     "password": "admin123"
   }
   ```
6. Click **Send**

**Expected Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJyb2xlIjoiQURNSU4iLCJzdWIiOiJhZG1pbiIsImlhdCI6MTczMDA...",
  "username": "admin",
  "role": "ADMIN",
  "expiresIn": 86400000
}
```

**⚠️ QUAN TRỌNG:** Copy cái `token` này, bạn sẽ dùng nó cho các requests tiếp theo!

### 🔑 Login với USER (Optional)

Dùng credentials:
```json
{
  "username": "user",
  "password": "user123"
}
```

---

## 📌 BƯỚC 3: Test Protected Endpoints (Cần JWT Token)

### 🔒 Test với JWT Token

**Method:** `GET`  
**URL:** `http://localhost:9092/api/education-specifications`

**Postman Steps:**
1. Tạo New Request
2. Method: `GET`
3. URL: `http://localhost:9092/api/education-specifications`
4. Tab **Authorization**:
   - Type: `Bearer Token`
   - Token: Paste token từ login response
   
   **HOẶC** Tab **Headers**:
   - Key: `Authorization`
   - Value: `Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...` (thêm "Bearer " trước token)

5. Click **Send**

**Expected Response:**
```json
{
  "pageSize": 10,
  "pageNumber": 1,
  "items": [...]
}
```

### 🔒 Test ADMIN Endpoint

**Method:** `GET`  
**URL:** `http://localhost:9092/actuator/metrics`

**Requirements:** Cần ADMIN role

**Postman Steps:**
1. Same as above
2. Authorization: Bearer Token (dùng token của admin)
3. Send

---

## 📌 BƯỚC 4: Test Rate Limiting

Gửi > 100 requests trong 1 phút để test rate limit.

**Postman Steps:**
1. Tạo request bất kỳ
2. Click Send nhiều lần (hoặc dùng Collection Runner)
3. Sau 100 requests, bạn sẽ nhận được:

**Expected Response (429 Too Many Requests):**
```json
{
  "error": "Too many requests. Please try again later."
}
```

---

## 📌 BƯỚC 5: Test Token Validation

**Method:** `POST`  
**URL:** `http://localhost:9092/auth/validate`

**Postman Steps:**
1. Method: `POST`
2. Headers: `Content-Type: application/json`
3. Body (raw JSON):
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```
4. Send

**Expected Response:**
```json
{
  "valid": true,
  "username": "admin",
  "role": "ADMIN"
}
```

---

## 🎯 Postman Collection Setup (Recommended)

### Tạo Collection với Environment Variables

**1. Tạo Environment:**
- Click "Environments" → "New Environment"
- Name: "Education Gateway Local"
- Variables:
  ```
  baseUrl: http://localhost:9092
  token: (sẽ được set tự động sau khi login)
  ```

**2. Tạo Collection:**
- Click "Collections" → "New Collection"
- Name: "Education Specification Gateway"

**3. Thêm Requests vào Collection:**

#### A. Login Request
- Method: POST
- URL: `{{baseUrl}}/auth/login`
- Body:
  ```json
  {
    "username": "admin",
    "password": "admin123"
  }
  ```
- **Tests** tab (để auto-save token):
  ```javascript
  if (pm.response.code === 200) {
      var jsonData = pm.response.json();
      pm.environment.set("token", jsonData.token);
      pm.test("Token saved", function() {
          pm.expect(jsonData.token).to.not.be.null;
      });
  }
  ```

#### B. Get Education Specifications (Public)
- Method: GET
- URL: `{{baseUrl}}/api/ooapi/educationspecifications`

#### C. Get Education Specifications (Protected)
- Method: GET
- URL: `{{baseUrl}}/api/education-specifications`
- Authorization: Bearer Token → `{{token}}`

#### D. Health Check
- Method: GET
- URL: `{{baseUrl}}/actuator/health`

#### E. Validate Token
- Method: POST
- URL: `{{baseUrl}}/auth/validate`
- Body:
  ```json
  {
    "token": "{{token}}"
  }
  ```

---

## 🌐 Test trên Browser

### Public Endpoints (Mở trực tiếp trong browser):

1. **OOAPI Endpoint:**
   ```
   http://localhost:9092/api/ooapi/educationspecifications
   ```

2. **Health Check:**
   ```
   http://localhost:9092/actuator/health
   ```

### Protected Endpoints (Cần extension):

Cài extension: **ModHeader** hoặc **RESTClient**

1. Install ModHeader extension
2. Add Request Header:
   - Name: `Authorization`
   - Value: `Bearer <your-token-here>`
3. Navigate to: `http://localhost:9092/api/education-specifications`

---

## 🐛 Troubleshooting

### Lỗi 401 Unauthorized
```json
{
  "timestamp": "2025-10-26T...",
  "status": 401,
  "error": "Unauthorized"
}
```
**Giải pháp:**
- Login lại để lấy token mới
- Check token đã expire chưa (24 hours)
- Đảm bảo có `Bearer ` prefix trong Authorization header

### Lỗi 403 Forbidden
```json
{
  "status": 403,
  "error": "Forbidden"
}
```
**Giải pháp:**
- Check role của user (USER vs ADMIN)
- Endpoint này yêu cầu ADMIN role
- Login với account admin

### Lỗi 429 Too Many Requests
```json
{
  "error": "Too many requests. Please try again later."
}
```
**Giải pháp:**
- Đợi 1 phút
- Rate limit: 100 requests/phút

### Connection Refused
**Giải pháp:**
- Check application đang chạy: http://localhost:9092/actuator/health
- Restart application nếu cần

---

## 📊 Testing Checklist

- [ ] Health check works
- [ ] OOAPI endpoint returns data (no auth)
- [ ] Login với admin thành công
- [ ] Login với user thành công
- [ ] Protected endpoint works with valid token
- [ ] 401 error với invalid/missing token
- [ ] 403 error khi USER access ADMIN endpoint
- [ ] Token validation works
- [ ] Rate limiting triggers after 100 requests

---

## 💡 Tips

1. **Save Collection**: Export Postman collection để share với team
2. **Environment**: Dùng environment để dễ switch giữa local/dev/prod
3. **Tests**: Thêm automated tests trong Postman
4. **Variables**: Dùng `{{token}}` thay vì copy/paste token
5. **Runner**: Dùng Collection Runner để test tất cả endpoints cùng lúc

---

## 📝 Demo Credentials

| Username | Password  | Role  | Use Case                    |
|----------|-----------|-------|-----------------------------|
| admin    | admin123  | ADMIN | Full access, actuator       |
| user     | user123   | USER  | Basic API access            |

---

## 🔗 Quick Links

- Application: http://localhost:9092
- Health Check: http://localhost:9092/actuator/health
- OOAPI: http://localhost:9092/api/ooapi/educationspecifications
- Login: http://localhost:9092/auth/login (POST)

---

Bạn đã sẵn sàng! 🚀 Bắt đầu từ **BƯỚC 1** và test từng endpoint theo thứ tự.
