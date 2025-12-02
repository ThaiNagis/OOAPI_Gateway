# 🚀 Getting Started - Unified OOAPI Gateway

Hướng dẫn nhanh cho người mới bắt đầu sử dụng Unified OOAPI Gateway.

---

## 📚 Bạn Đang Tìm Gì?

### Nếu bạn muốn...

- **Khởi động nhanh gateway** → Đọc phần [Quick Start](#-quick-start) dưới đây
- **Hiểu gateway làm gì** → Đọc [SUMMARY.md](SUMMARY.md)
- **Xem tất cả API endpoints** → Đọc [README.md](README.md) hoặc [API-EXAMPLES.md](API-EXAMPLES.md)
- **Deploy lên production** → Đọc [DEPLOYMENT.md](DEPLOYMENT.md)
- **Tham khảo nhanh** → Đọc [QUICK_REFERENCE.md](QUICK_REFERENCE.md)
- **Xem thay đổi gì** → Đọc [CHANGELOG.md](CHANGELOG.md)

---

## ⚡ Quick Start

### Bước 1: Kiểm Tra Yêu Cầu

Bạn cần có:
- ✅ Java 21 hoặc cao hơn
- ✅ Maven 3.8 hoặc cao hơn
- ✅ Liferay server đang chạy tại `http://172.16.40.186:8080`

### Bước 2: Chạy Script Quick Start

```powershell
.\quick-start.ps1
```

Script này sẽ tự động:
1. Kiểm tra Java và Maven
2. Build application
3. Start gateway

### Bước 3: Kiểm Tra Gateway

Mở browser hoặc dùng curl:

```bash
# Health check
curl http://localhost:8080/actuator/health

# Application info
curl http://localhost:8080/actuator/info
```

Nếu thấy `"status":"UP"` → Gateway đã chạy thành công! 🎉

---

## 🔑 Login & Lấy Token

### 1. Login

```powershell
$login = @{
    username = "test@liferay.com"
    password = "admin"
} | ConvertTo-Json

$response = Invoke-RestMethod -Uri "http://localhost:8080/auth/login" `
                              -Method POST `
                              -Body $login `
                              -ContentType "application/json"

$token = $response.token
Write-Host "Token: $token"
```

### 2. Sử Dụng Token

```powershell
$headers = @{
    "Authorization" = "Bearer $token"
}

# Gọi API với token
Invoke-RestMethod -Uri "http://localhost:8080/api/ooapi/programs" `
                  -Headers $headers
```

---

## 📡 Thử Nghiệm API

### Lấy Danh Sách Programs

```bash
GET http://localhost:8080/api/ooapi/programs?pageNumber=1&pageSize=10
```

### Lấy Danh Sách Courses

```bash
GET http://localhost:8080/api/ooapi/courses?pageNumber=1&pageSize=10
```

### Lấy Danh Sách Persons

```bash
GET http://localhost:8080/api/ooapi/persons?pageNumber=1&pageSize=10
```

### Lấy Chi Tiết Academic Session

```bash
GET http://localhost:8080/api/ooapi/academic-sessions/{id}
```

**Xem tất cả endpoints tại [API-EXAMPLES.md](API-EXAMPLES.md)**

---

## 🧪 Test Tất Cả Endpoints

Chạy script test tự động:

```powershell
.\test-all-endpoints.ps1
```

Script này sẽ test:
- ✅ Health check
- ✅ Authentication
- ✅ Tất cả 13 gateway modules
- ✅ Debug endpoints

Và hiển thị kết quả tổng hợp.

---

## 📖 Documentation Structure

```
unified-ooapi-gateway/
├── GETTING_STARTED.md         ← BẠN ĐANG ĐỌC FILE NÀY
├── README.md                  ← Tài liệu đầy đủ
├── SUMMARY.md                 ← Tổng quan project
├── QUICK_REFERENCE.md         ← Tham khảo nhanh
├── API-EXAMPLES.md            ← Examples cho tất cả APIs
├── DEPLOYMENT.md              ← Hướng dẫn deployment
└── CHANGELOG.md               ← Lịch sử thay đổi
```

### Đọc Theo Thứ Tự Khuyến Nghị:

1. **GETTING_STARTED.md** (file này) - Bắt đầu nhanh
2. **SUMMARY.md** - Hiểu tổng quan
3. **README.md** - Chi tiết đầy đủ
4. **API-EXAMPLES.md** - Học cách dùng APIs
5. **QUICK_REFERENCE.md** - Tham khảo hàng ngày

---

## 🎯 Common Tasks

### Task 1: Lấy tất cả programs
```bash
GET http://localhost:8080/api/ooapi/programs?pageNumber=1&pageSize=20
```

### Task 2: Tìm person theo tên
```bash
GET http://localhost:8080/api/ooapi/persons?givenName=John&surname=Doe
```

### Task 3: Lấy courses của một program
```bash
GET http://localhost:8080/api/ooapi/programs/{programId}/courses
```

### Task 4: Tạo person mới
```bash
POST http://localhost:8080/api/ooapi/persons
Content-Type: application/json

{
  "givenName": "John",
  "surname": "Doe",
  "mail": "john.doe@example.com",
  "displayName": "John Doe"
}
```

---

## 🐛 Gặp Vấn Đề?

### Lỗi: Port 8080 đang được sử dụng

```powershell
# Tìm process đang dùng port
netstat -ano | findstr :8080

# Kill process
taskkill /PID <process_id> /F
```

### Lỗi: Không kết nối được Liferay

1. Kiểm tra Liferay đang chạy:
```bash
curl http://172.16.40.186:8080
```

2. Kiểm tra cấu hình trong `application.yml`:
```yaml
liferay:
  base-url: http://172.16.40.186:8080
```

### Lỗi: JWT Token không hợp lệ

Token có thời hạn 24 giờ. Nếu hết hạn, login lại để lấy token mới.

### Lỗi: Rate Limit (429)

Đợi 1 phút để token bucket refill. Default: 100 requests/phút.

---

## 📞 Cần Trợ Giúp?

### Tài Liệu Chi Tiết
- **README.md** - Documentation đầy đủ
- **API-EXAMPLES.md** - Tất cả API examples
- **DEPLOYMENT.md** - Deployment guide

### Scripts
- **quick-start.ps1** - Khởi động nhanh
- **test-all-endpoints.ps1** - Test tất cả APIs

### Liên Hệ
- Email: support@ctu.edu.vn
- Team: CTU Development Team

---

## ✅ Next Steps

Sau khi gateway chạy thành công:

1. ✅ Đọc [README.md](README.md) để hiểu đầy đủ các tính năng
2. ✅ Xem [API-EXAMPLES.md](API-EXAMPLES.md) để học cách dùng APIs
3. ✅ Chạy [test-all-endpoints.ps1](test-all-endpoints.ps1) để test
4. ✅ Bookmark [QUICK_REFERENCE.md](QUICK_REFERENCE.md) để tham khảo nhanh
5. ✅ Đọc [DEPLOYMENT.md](DEPLOYMENT.md) nếu muốn deploy production

---

## 🎉 Chúc Mừng!

Bạn đã sẵn sàng sử dụng Unified OOAPI Gateway!

**Unified OOAPI Gateway = 13 Gateways in 1 🚀**

---

**Happy Coding! 💻**
