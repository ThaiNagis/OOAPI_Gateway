# =============================================================================
# UNIFIED OOAPI GATEWAY - DEPLOYMENT GUIDE
# =============================================================================

## 🐳 Docker Deployment

### 1. Build Docker Image

```bash
docker build -t ctu/unified-ooapi-gateway:1.0.0 .
```

### 2. Run with Docker Compose

```bash
docker-compose up -d
```

### 3. Check Logs

```bash
docker-compose logs -f unified-ooapi-gateway
```

### 4. Stop Service

```bash
docker-compose down
```

---

## 🚀 Manual Deployment (Without Docker)

### Prerequisites
- Java 21+
- Maven 3.8+
- Liferay server running

### 1. Build Application

```bash
mvn clean package -DskipTests
```

### 2. Run Application

```bash
java -jar target/unified-ooapi-gateway-1.0.0.jar
```

Or with custom configuration:

```bash
java -jar target/unified-ooapi-gateway-1.0.0.jar \
  --server.port=8080 \
  --liferay.base-url=http://172.16.40.186:8080 \
  --liferay.auth.username=test@liferay.com \
  --liferay.auth.password=admin
```

---

## 🔧 Configuration

### Environment Variables

```bash
# Server
SERVER_PORT=8080

# Liferay
LIFERAY_BASE_URL=http://172.16.40.186:8080
LIFERAY_AUTH_USERNAME=test@liferay.com
LIFERAY_AUTH_PASSWORD=admin

# JWT
JWT_SECRET=YourSecretKey...
JWT_EXPIRATION=86400000

# Security
SECURITY_RATE_LIMIT_CAPACITY=100
SECURITY_RATE_LIMIT_REFILL_TOKENS=100
SECURITY_RATE_LIMIT_REFILL_DURATION=60
```

### application.yml

Located at: `src/main/resources/application.yml`

You can override any configuration using:
- Environment variables
- Command line arguments
- External application.yml file

---

## 📊 Monitoring

### Health Check

```bash
curl http://localhost:8080/actuator/health
```

### Application Info

```bash
curl http://localhost:8080/actuator/info
```

### Metrics

```bash
curl http://localhost:8080/actuator/metrics
```

---

## 🔍 Testing

### 1. Test Health

```bash
curl http://localhost:8080/actuator/health
```

Expected: `{"status":"UP"}`

### 2. Test Authentication

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "test@liferay.com",
    "password": "admin"
  }'
```

Expected: JWT token

### 3. Test OOAPI Endpoint

```bash
curl http://localhost:8080/api/ooapi/academic-sessions?pageNumber=1&pageSize=10
```

### 4. Test with JWT Token

```bash
# First, get token
TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test@liferay.com","password":"admin"}' \
  | jq -r '.token')

# Then use token
curl http://localhost:8080/api/admin/some-endpoint \
  -H "Authorization: Bearer $TOKEN"
```

---

## 🛡️ Security Considerations

### Production Deployment

1. **Change JWT Secret**
   - Generate a strong random secret (min 64 characters)
   - Never commit secrets to Git

2. **Enable HTTPS**
   - Use reverse proxy (Nginx, Apache)
   - Configure SSL/TLS certificates

3. **Configure CORS**
   - Restrict `allowed-origins` to production domains
   - Remove localhost origins

4. **Rate Limiting**
   - Adjust based on expected traffic
   - Consider implementing IP whitelisting

5. **Logging**
   - Change log level to INFO in production
   - Configure log rotation
   - Use centralized logging (ELK, Splunk)

---

## 📈 Performance Tuning

### JVM Options

```bash
java -jar app.jar \
  -XX:+UseG1GC \
  -XX:MaxRAMPercentage=75.0 \
  -XX:+UseStringDeduplication \
  -Xlog:gc*:file=/var/log/gc.log \
  -Djava.security.egd=file:/dev/./urandom
```

### Docker Resource Limits

```yaml
services:
  unified-ooapi-gateway:
    deploy:
      resources:
        limits:
          cpus: '2'
          memory: 2G
        reservations:
          cpus: '1'
          memory: 1G
```

---

## 🔄 Updating

### 1. Pull Latest Code

```bash
git pull origin master
```

### 2. Rebuild

```bash
mvn clean package -DskipTests
```

### 3. Restart Service

```bash
# Docker
docker-compose down
docker-compose up -d --build

# Manual
# Stop running process
# Start new process
java -jar target/unified-ooapi-gateway-1.0.0.jar
```

---

## 🐛 Troubleshooting

### Check Application Logs

```bash
# Docker
docker-compose logs -f

# Manual
tail -f logs/application.log
```

### Check Health

```bash
curl http://localhost:8080/actuator/health
```

### Check Environment

```bash
curl http://localhost:8080/actuator/env
```

### Common Issues

1. **Port already in use**
   ```bash
   # Find process using port 8080
   netstat -ano | findstr :8080
   # Kill process
   taskkill /PID <process_id> /F
   ```

2. **Liferay connection failed**
   - Check Liferay is running
   - Verify `liferay.base-url` in config
   - Check network connectivity

3. **JWT errors**
   - Verify `jwt.secret` is set correctly
   - Check token hasn't expired
   - Ensure correct Authorization header format

---

## 📦 Backup & Recovery

### Backup Configuration

```bash
# Backup application.yml
cp src/main/resources/application.yml application.yml.backup

# Backup entire project
tar -czf unified-gateway-backup-$(date +%Y%m%d).tar.gz .
```

### Recovery

```bash
# Restore from backup
tar -xzf unified-gateway-backup-YYYYMMDD.tar.gz
```

---

## 🎯 Next Steps

After successful deployment:

1. ✅ Test all OOAPI endpoints
2. ✅ Configure monitoring and alerting
3. ✅ Set up log aggregation
4. ✅ Document API for frontend team
5. ✅ Implement CI/CD pipeline
6. ✅ Set up staging environment
7. ✅ Load testing
8. ✅ Security audit

---

## 📞 Support

For deployment issues, contact:
- **Email:** support@ctu.edu.vn
- **Team:** CTU Development Team

---

**Happy Deploying! 🚀**
