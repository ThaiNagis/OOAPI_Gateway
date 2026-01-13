# 🚀 QUICK REFERENCE - UNIFIED OOAPI GATEWAY

Tham khảo nhanh cho việc sử dụng hàng ngày.

---

## ⚡ Quick Commands

### Start Gateway
```powershell
# Option 1: Quick Start Script (Recommended)
.\quick-start.ps1

# Option 2: Manual
mvn spring-boot:run

# Option 3: JAR
java -jar target/unified-ooapi-gateway-1.0.0.jar

# Option 4: Docker
docker-compose up -d
```

### Build
```powershell
mvn clean package -DskipTests
```

### Test
```powershell
.\test-all-endpoints.ps1
```

---

## 🔑 Common Endpoints

### Health & Info
```bash
GET http://localhost:8080/actuator/health
GET http://localhost:8080/actuator/info
```

### Authentication
```bash
POST http://localhost:8080/auth/login
Body: {"username":"test@liferay.com","password":"admin"}
```

### Most Used APIs
```bash
# Academic Sessions
GET http://localhost:8080/api/ooapi/academic-sessions?pageNumber=1&pageSize=10

# Programs
GET http://localhost:8080/api/ooapi/programs?pageNumber=1&pageSize=10

# Courses
GET http://localhost:8080/api/ooapi/courses?pageNumber=1&pageSize=10

# Persons
GET http://localhost:8080/api/ooapi/persons?pageNumber=1&pageSize=10

# Organizations
GET http://localhost:8080/api/ooapi/organizations?pageNumber=1&pageSize=10
```

---

## 🔧 Configuration Quick Reference

### application.yml Key Settings

```yaml
server:
  port: 8080                      # Gateway port

liferay:
  base-url: http://172.16.40.186:8080  # Liferay URL
  auth:
    username: test@liferay.com    # Liferay username
    password: admin               # Liferay password

jwt:
  secret: YourSecretKey...        # JWT secret (change in production!)
  expiration: 86400000            # 24 hours

security:
  rate-limit:
    capacity: 100                 # Max requests
    refill-duration: 60           # Seconds
```

---

## 📊 All API Modules

| # | Module | Path | Main Endpoints |
|---|--------|------|----------------|
| 1 | Academic Sessions | `/api/ooapi/academic-sessions` | List, Detail, Offerings |
| 2 | Associations | `/association` | List, Detail, Create |
| 3 | Buildings | `/api/ooapi/buildings` | List, Detail, Rooms |
| 4 | Components | `/api/ooapi/components` | Detail, Offerings |
| 5 | Courses | `/api/ooapi/courses` | List, Detail, Components, Offerings |
| 6 | Education Specs | `/api/ooapi/education-specifications` | List, Detail, Subs, Courses, Programs |
| 7 | Groups | `/api/ooapi/groups` | List, Detail, Persons |
| 8 | News | `/api/ooapi/news-feeds` | Feeds, Items |
| 9 | Offerings | `/api/ooapi/offerings` | Detail, Groups, Associations |
| 10 | Organizations | `/api/ooapi/organizations` | List, Detail, + 6 sub-resources |
| 11 | Persons | `/api/ooapi/persons` | List, Detail, Create, Associations, Groups |
| 12 | Programs | `/api/ooapi/programs` | List, Detail, Programs, Courses, Offerings |
| 13 | Rooms | `/api/ooapi/rooms` | List, Detail |

---

## 🔐 Authentication Flow

1. **Login to get token:**
```powershell
$login = @{username="test@liferay.com";password="admin"} | ConvertTo-Json
$resp = Invoke-RestMethod -Uri "http://localhost:8080/auth/login" -Method POST -Body $login -ContentType "application/json"
$token = $resp.token
```

2. **Use token in requests:**
```powershell
$headers = @{"Authorization"="Bearer $token"}
Invoke-RestMethod -Uri "http://localhost:8080/api/ooapi/programs" -Headers $headers
```

---

## 📋 Common Query Parameters

All list endpoints support:
- `pageNumber` - Page number (default: 1)
- `pageSize` - Items per page (default: 10)

Specific filters:
- **Buildings/Rooms**: `name`, `abbreviation`, `totalSeats`
- **Courses**: `type`, `level`
- **Groups**: `type`
- **Persons**: `givenName`, `surname`, `mail`
- **Programs**: `type`, `level`

---

## 🐛 Debug Endpoints

Quick access to raw Liferay data:

```bash
GET /debug/liferay                          # Buildings
GET /debug/liferay/rooms                    # Rooms
GET /debug/liferay-academic-sessions        # Academic Sessions
GET /debug/liferay-newsfeeds                # News Feeds
GET /debug/liferay-groups                   # Groups
GET /debug/liferay-organizations            # Organizations
GET /debug/liferay-persons                  # Persons
```

---

## 🚨 Troubleshooting Quick Fix

### Issue: Port 8080 already in use
```powershell
# Find and kill process
netstat -ano | findstr :8080
taskkill /PID <process_id> /F
```

### Issue: Can't connect to Liferay
```powershell
# Check Liferay is running
curl http://172.16.40.186:8080
```

### Issue: JWT token invalid
```powershell
# Get new token
$login = @{username="test@liferay.com";password="admin"} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/auth/login" -Method POST -Body $login -ContentType "application/json"
```

### Issue: Rate limit exceeded (429)
```
Wait 1 minute for token bucket to refill
```

---

## 📦 Project Files

```
unified-ooapi-gateway/
├── src/main/                  # Source code
├── target/                    # Build output
├── pom.xml                    # Maven config
├── application.yml            # App config
├── Dockerfile                 # Docker build
├── docker-compose.yml         # Docker compose
│
├── README.md                  # Full documentation
├── API-EXAMPLES.md            # API examples
├── DEPLOYMENT.md              # Deployment guide
├── SUMMARY.md                 # Project summary
├── QUICK_REFERENCE.md         # This file
│
├── quick-start.ps1            # Quick start
└── test-all-endpoints.ps1     # Test all APIs
```

---

## ✅ Pre-deployment Checklist

- [ ] Liferay is running
- [ ] Java 21+ installed
- [ ] Maven installed (for build)
- [ ] Port 8080 available
- [ ] Changed JWT secret (production)
- [ ] Updated CORS origins (production)

---

## 📞 Quick Links

| Resource | Link |
|----------|------|
| **Application** | http://localhost:8080 |
| **Health** | http://localhost:8080/actuator/health |
| **Info** | http://localhost:8080/actuator/info |
| **Login** | http://localhost:8080/auth/login |
| **Liferay** | http://172.16.40.186:8080 |

---

## 💡 Pro Tips

1. **Always check health first**: `curl http://localhost:8080/actuator/health`
2. **Use pagination**: Add `?pageNumber=1&pageSize=10` to list endpoints
3. **Debug mode**: Use `/debug/*` endpoints to see raw Liferay data
4. **Token expires in 24h**: Save your token for reuse within 24 hours
5. **Rate limit**: 100 requests/min per IP - pace your calls
6. **CORS**: If testing from browser, ensure origin is in allowed list

---

## 🎯 Common Tasks

### Task: Get all programs
```bash
GET http://localhost:8080/api/ooapi/programs?pageNumber=1&pageSize=20
```

### Task: Search persons by name
```bash
GET http://localhost:8080/api/ooapi/persons?givenName=John&surname=Doe
```

### Task: Get courses of a program
```bash
GET http://localhost:8080/api/ooapi/programs/{programId}/courses
```

### Task: Create a new person
```bash
POST http://localhost:8080/api/ooapi/persons
Content-Type: application/json

{
  "givenName": "John",
  "surname": "Doe",
  "mail": "john.doe@example.com",
  ...
}
```

### Task: Get all offerings of an organization
```bash
GET http://localhost:8080/api/ooapi/organizations/{orgId}/offerings?pageNumber=1&pageSize=50
```

---

## ⚡ Performance Tips

1. **Use appropriate page sizes**: Don't fetch more than you need
2. **Cache tokens**: Reuse JWT token for 24 hours
3. **Batch requests**: If possible, combine related data fetches
4. **Monitor health**: Check `/actuator/health` regularly
5. **Check metrics**: Use `/actuator/metrics` to monitor performance

---

## 🔒 Security Reminders

- ✅ Change JWT secret in production
- ✅ Use HTTPS in production
- ✅ Restrict CORS origins
- ✅ Monitor rate limits
- ✅ Review logs regularly
- ✅ Keep credentials secure
- ✅ Update dependencies

---

**For detailed documentation, see README.md**

**Happy Coding! 🚀**
