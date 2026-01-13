# 🐳 DOCKER DEPLOYMENT GUIDE

Hướng dẫn deploy Unified OOAPI Gateway lên Docker.

---

## **📋 YÊU CẦU**

- ✅ Docker Desktop đã cài đặt và đang chạy
- ✅ Java 21 (để build local - optional nếu build trong Docker)
- ✅ Maven (để build local - optional nếu build trong Docker)

---

## **🚀 CÁCH 1: SỬ DỤNG DOCKER COMPOSE (KHUYẾN NGHỊ)**

### **Bước 1: Build và chạy**

```powershell
# Navigate to project directory
cd d:\LV\OOAPI\Bao_Cao\Tien_do_Tuan\Tuan_4\Main_Gateway_OOAPI\unified-ooapi-gateway

# Build image và start container
docker-compose up -d --build
```

### **Bước 2: Xem logs**

```powershell
# Follow logs in real-time
docker-compose logs -f gateway

# View last 100 lines
docker-compose logs --tail=100 gateway
```

### **Bước 3: Kiểm tra trạng thái**

```powershell
# Check container status
docker-compose ps

# Check health
curl http://localhost:8888/actuator/health
```

### **Bước 4: Dừng container**

```powershell
# Stop containers
docker-compose down

# Stop and remove volumes
docker-compose down -v
```

---

## **🚀 CÁCH 2: SỬ DỤNG DOCKER COMMANDS**

### **Bước 1: Build Docker image**

```powershell
# Build image with tag
docker build -t unified-ooapi-gateway:latest .
```

### **Bước 2: Chạy container**

```powershell
docker run -d \
  --name unified-ooapi-gateway \
  -p 8888:8888 \
  -e SPRING_PROFILES_ACTIVE=docker \
  -e LIFERAY_BASE_URL=http://host.docker.internal:8080 \
  -e LIFERAY_AUTH_USERNAME=test@liferay.com \
  -e LIFERAY_AUTH_PASSWORD=test \
  unified-ooapi-gateway:latest
```

### **Bước 3: Xem logs**

```powershell
# Follow logs
docker logs -f unified-ooapi-gateway

# View last 100 lines
docker logs --tail=100 unified-ooapi-gateway
```

### **Bước 4: Dừng và xóa container**

```powershell
# Stop container
docker stop unified-ooapi-gateway

# Remove container
docker rm unified-ooapi-gateway

# Remove image
docker rmi unified-ooapi-gateway:latest
```

---

## **⚙️ CẤU HÌNH ENVIRONMENT VARIABLES**

### **Cách 1: Sử dụng file .env**

```powershell
# Copy example file
cp .env.example .env

# Edit .env file với các giá trị thực tế
# Docker Compose sẽ tự động đọc file .env
```

### **Cách 2: Chỉnh sửa docker-compose.yml**

Mở file `docker-compose.yml` và cập nhật section `environment`:

```yaml
environment:
  LIFERAY_BASE_URL: http://192.168.1.23:8080  # Your Liferay URL
  LIFERAY_AUTH_USERNAME: your-username
  LIFERAY_AUTH_PASSWORD: your-password
```

---

## **🔍 KIỂM TRA & DEBUG**

### **1. Kiểm tra container đang chạy**

```powershell
# List running containers
docker ps

# Check specific container
docker ps -f name=unified-ooapi-gateway
```

### **2. Xem logs chi tiết**

```powershell
# View all logs
docker logs unified-ooapi-gateway

# Follow logs in real-time
docker logs -f unified-ooapi-gateway

# View with timestamps
docker logs -t unified-ooapi-gateway
```

### **3. Exec vào container**

```powershell
# Open shell in container
docker exec -it unified-ooapi-gateway sh

# View files
docker exec unified-ooapi-gateway ls -la /app

# Check Java version
docker exec unified-ooapi-gateway java -version

# View environment variables
docker exec unified-ooapi-gateway env
```

### **4. Kiểm tra health**

```powershell
# Health check endpoint
curl http://localhost:8888/actuator/health

# Info endpoint
curl http://localhost:8888/actuator/info

# Metrics endpoint
curl http://localhost:8888/actuator/metrics
```

### **5. Test API endpoints**

```powershell
# Test Academic Sessions
curl http://localhost:8888/api/ooapi/academic-sessions

# Test Programs
curl http://localhost:8888/api/ooapi/programs

# Test Rooms
curl http://localhost:8888/api/ooapi/rooms
```

---

## **🛠️ TROUBLESHOOTING**

### **Lỗi 1: Port 8888 đã được sử dụng**

```powershell
# Tìm process đang dùng port 8888
netstat -ano | findstr :8888

# Kill process (thay <PID> bằng process ID thực tế)
taskkill /PID <PID> /F

# Hoặc đổi port trong docker-compose.yml
ports:
  - "8889:8888"  # Dùng port khác
```

### **Lỗi 2: Không kết nối được Liferay**

Kiểm tra `LIFERAY_BASE_URL`:

```yaml
# Nếu Liferay chạy trên host machine
LIFERAY_BASE_URL: http://host.docker.internal:8080

# Nếu Liferay chạy trên máy khác
LIFERAY_BASE_URL: http://192.168.1.23:8080

# Test connection từ container
docker exec unified-ooapi-gateway wget -O- http://host.docker.internal:8080
```

### **Lỗi 3: Build failed**

```powershell
# Clean Maven cache
mvn clean

# Rebuild image without cache
docker-compose build --no-cache

# Or with Docker command
docker build --no-cache -t unified-ooapi-gateway:latest .
```

### **Lỗi 4: Container unhealthy**

```powershell
# Check health status
docker inspect --format='{{.State.Health.Status}}' unified-ooapi-gateway

# View health check logs
docker inspect --format='{{json .State.Health}}' unified-ooapi-gateway

# Check application logs
docker logs unified-ooapi-gateway
```

---

## **📊 MONITORING**

### **1. Xem resource usage**

```powershell
# View stats for all containers
docker stats

# View stats for specific container
docker stats unified-ooapi-gateway
```

### **2. Docker Desktop GUI**

1. Mở **Docker Desktop**
2. Click tab **Containers**
3. Click vào `unified-ooapi-gateway`
4. Xem **Logs**, **Stats**, **Inspect**

---

## **🔒 SECURITY BEST PRACTICES**

1. **Không commit passwords vào Git:**
   - Sử dụng `.env` file
   - Thêm `.env` vào `.gitignore`

2. **Sử dụng secrets trong production:**
   ```yaml
   secrets:
     jwt_secret:
       external: true
   ```

3. **Update JWT secret:**
   - Generate strong secret key
   - Minimum 256 bits (32 characters)

4. **Limit container resources:**
   ```yaml
   deploy:
     resources:
       limits:
         cpus: '1'
         memory: 512M
   ```

---

## **🚢 PRODUCTION DEPLOYMENT**

### **1. Build production image**

```powershell
# Build with version tag
docker build -t unified-ooapi-gateway:1.0.0 .

# Tag for Docker Hub
docker tag unified-ooapi-gateway:1.0.0 yourusername/unified-ooapi-gateway:1.0.0
```

### **2. Push to Docker Hub**

```powershell
# Login to Docker Hub
docker login

# Push image
docker push yourusername/unified-ooapi-gateway:1.0.0
```

### **3. Pull and run on production server**

```powershell
# Pull image
docker pull yourusername/unified-ooapi-gateway:1.0.0

# Run container
docker run -d \
  --name unified-ooapi-gateway \
  -p 8888:8888 \
  --env-file .env \
  --restart unless-stopped \
  yourusername/unified-ooapi-gateway:1.0.0
```

---

## **📝 USEFUL COMMANDS**

```powershell
# Start containers
docker-compose start

# Stop containers
docker-compose stop

# Restart containers
docker-compose restart

# View logs
docker-compose logs -f

# Rebuild and restart
docker-compose up -d --build

# Remove everything
docker-compose down -v

# Prune unused resources
docker system prune -a
```

---

## **✅ CHECKLIST**

- [ ] Docker Desktop đã cài và chạy
- [ ] Files đã tạo: `Dockerfile`, `.dockerignore`, `docker-compose.yml`
- [ ] Đã cấu hình environment variables
- [ ] Build thành công: `docker-compose build`
- [ ] Container chạy: `docker-compose up -d`
- [ ] Health check OK: `curl http://localhost:8888/actuator/health`
- [ ] APIs hoạt động: Test endpoints
- [ ] Logs không có errors

---

**🎉 DEPLOYMENT THÀNH CÔNG!**

Gateway đang chạy tại: **http://localhost:8888**
