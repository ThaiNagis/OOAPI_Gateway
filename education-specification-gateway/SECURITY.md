# Security Configuration

## Tổng quan

Gateway sử dụng JWT (JSON Web Token) để xác thực và phân quyền. Bao gồm:

- **JWT Authentication**: Token-based authentication
- **Role-based Authorization**: ADMIN và USER roles
- **Rate Limiting**: Giới hạn 100 requests/phút mỗi IP/User

## Architecture

```
Client Request
    ↓
RateLimitingFilter (Check rate limit)
    ↓
JwtAuthenticationFilter (Validate JWT & Set SecurityContext)
    ↓
SecurityFilterChain (Check authorization)
    ↓
Controller
```

## Endpoints

### Public Endpoints (Không cần authentication)

- `POST /auth/login` - Login và nhận JWT token
- `POST /auth/validate` - Validate JWT token
- `GET /api/ooapi/**` - OOAPI endpoints (public access)
- `GET /actuator/health` - Health check
- `GET /actuator/info` - Application info

### Protected Endpoints

#### USER hoặc ADMIN
- `GET /api/**` - Các API endpoints khác

#### Chỉ ADMIN
- `GET /actuator/**` - Actuator endpoints (monitoring)
- `POST /api/admin/**` - Admin endpoints

## Authentication

### 1. Login

**Request:**
```bash
POST /auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "admin",
  "role": "ADMIN",
  "expiresIn": 86400000
}
```

### 2. Sử dụng JWT Token

Thêm token vào header của mỗi request:

```bash
GET /api/education-specifications
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### 3. Validate Token

**Request:**
```bash
POST /auth/validate
Content-Type: application/json

{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Response:**
```json
{
  "valid": true,
  "username": "admin",
  "role": "ADMIN"
}
```

## Demo Users

**Admin User:**
- Username: `admin`
- Password: `admin123`
- Role: `ADMIN`

**Regular User:**
- Username: `user`
- Password: `user123`
- Role: `USER`

> ⚠️ **Production**: Thay thế hard-coded users bằng database authentication

## JWT Configuration

File `application.yml`:

```yaml
jwt:
  secret: your-very-secure-secret-key-at-least-256-bits-long
  expiration: 86400000 # 24 hours in milliseconds
```

> ⚠️ **Security**: Đổi JWT secret trong production và lưu trong environment variables

## Rate Limiting

- **Limit**: 100 requests/phút
- **Scope**: Per IP (unauthenticated) hoặc Per User (authenticated)
- **Response**: HTTP 429 Too Many Requests

**Example:**
```json
{
  "error": "Too many requests. Please try again later."
}
```

## Testing với cURL

### 1. Login
```bash
curl -X POST http://localhost:9092/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

### 2. Access Protected Endpoint
```bash
# Save token from login response
TOKEN="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."

curl -X GET http://localhost:9092/api/education-specifications \
  -H "Authorization: Bearer $TOKEN"
```

### 3. Access Public OOAPI Endpoint (No token needed)
```bash
curl -X GET http://localhost:9092/api/ooapi/educationspecifications
```

### 4. Validate Token
```bash
curl -X POST http://localhost:9092/auth/validate \
  -H "Content-Type: application/json" \
  -d '{
    "token": "'"$TOKEN"'"
  }'
```

## Error Responses

### 401 Unauthorized
```json
{
  "timestamp": "2025-10-26T15:00:00.000+00:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Full authentication is required",
  "path": "/api/education-specifications"
}
```

### 403 Forbidden
```json
{
  "timestamp": "2025-10-26T15:00:00.000+00:00",
  "status": 403,
  "error": "Forbidden",
  "message": "Access Denied",
  "path": "/actuator/metrics"
}
```

### 429 Too Many Requests
```json
{
  "error": "Too many requests. Please try again later."
}
```

## Security Best Practices

### Development
- ✅ JWT secret trong `application.yml`
- ✅ Hard-coded demo users
- ✅ Logging enabled

### Production
- ⚠️ JWT secret trong environment variables
- ⚠️ Database authentication với bcrypt passwords
- ⚠️ HTTPS required
- ⚠️ Rate limiting có thể tăng/giảm tùy nhu cầu
- ⚠️ Disable detailed error messages
- ⚠️ Enable CORS configuration
- ⚠️ Add request logging và monitoring

## Configuration Files

### SecurityConfig.java
- Cấu hình Spring Security
- Define authorization rules
- Register filters

### JwtService.java
- Generate JWT tokens
- Validate tokens
- Extract claims (username, role)

### JwtAuthenticationFilter.java
- Intercept requests
- Validate JWT from Authorization header
- Set SecurityContext

### RateLimitingFilter.java
- Bucket4j implementation
- 100 requests/minute limit
- Per IP/User tracking

## Dependencies

```xml
<!-- Spring Security -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

<!-- JWT -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.6</version>
</dependency>

<!-- Rate Limiting -->
<dependency>
    <groupId>com.bucket4j</groupId>
    <artifactId>bucket4j-core</artifactId>
    <version>8.10.1</version>
</dependency>
```

## Migration to Database Authentication

Để chuyển sang database authentication:

1. **Tạo User entity và repository**
2. **Implement UserDetailsService**
3. **Update AuthController để sử dụng AuthenticationManager**
4. **Hash passwords với BCryptPasswordEncoder**
5. **Add user registration endpoint**

Example:
```java
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    private UserRepository userRepository;
    
    @Override
    public UserDetails loadUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return new org.springframework.security.core.userdetails.User(
            user.getUsername(),
            user.getPassword(),
            Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole()))
        );
    }
}
```

## Monitoring

Access actuator endpoints (requires ADMIN role):

```bash
# Health check (public)
curl http://localhost:9092/actuator/health

# Metrics (requires ADMIN)
curl http://localhost:9092/actuator/metrics \
  -H "Authorization: Bearer $ADMIN_TOKEN"
```

## Troubleshooting

### Token không valid
- Check token expiration
- Verify JWT secret matches
- Check token format (Bearer prefix)

### 403 Forbidden
- Check user role
- Verify endpoint authorization rules
- Check SecurityConfig matchers

### Rate limit exceeded
- Wait 1 minute
- Check if cache is working
- Adjust CAPACITY và REFILL_DURATION nếu cần
