# =============================================================================
# QUICK START SCRIPT - UNIFIED OOAPI GATEWAY
# =============================================================================

Write-Host @"
╔══════════════════════════════════════════════════════════════╗
║                                                              ║
║       UNIFIED OOAPI GATEWAY - QUICK START                   ║
║                                                              ║
╚══════════════════════════════════════════════════════════════╝
"@ -ForegroundColor Cyan

Write-Host "`n📝 This script will help you get started with Unified OOAPI Gateway`n" -ForegroundColor White

# =============================================================================
# 1. CHECK PREREQUISITES
# =============================================================================

Write-Host "1️⃣  Checking prerequisites..." -ForegroundColor Yellow

# Check Java
try {
    $javaVersion = java -version 2>&1 | Select-String "version" | ForEach-Object { $_ -replace '.*version "([^"]*)".*', '$1' }
    Write-Host "   ✅ Java found: $javaVersion" -ForegroundColor Green
} catch {
    Write-Host "   ❌ Java not found! Please install Java 21+" -ForegroundColor Red
    exit 1
}

# Check Maven
try {
    $mavenVersion = mvn -version 2>&1 | Select-String "Apache Maven" | Select-Object -First 1
    Write-Host "   ✅ Maven found: $mavenVersion" -ForegroundColor Green
} catch {
    Write-Host "   ❌ Maven not found! Please install Maven 3.8+" -ForegroundColor Red
    exit 1
}

# =============================================================================
# 2. BUILD APPLICATION
# =============================================================================

Write-Host "`n2️⃣  Building application..." -ForegroundColor Yellow

try {
    Write-Host "   Running: mvn clean package -DskipTests" -ForegroundColor Gray
    mvn clean package -DskipTests
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "   ✅ Build successful!" -ForegroundColor Green
    } else {
        Write-Host "   ❌ Build failed!" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "   ❌ Build error: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# =============================================================================
# 3. START APPLICATION
# =============================================================================

Write-Host "`n3️⃣  Starting application..." -ForegroundColor Yellow
Write-Host "   This may take a minute..." -ForegroundColor Gray

# Find the JAR file
$jarFile = Get-ChildItem -Path "target" -Filter "*.jar" | Where-Object { $_.Name -notlike "*-sources.jar" -and $_.Name -notlike "*-javadoc.jar" } | Select-Object -First 1

if ($jarFile) {
    Write-Host "   Found JAR: $($jarFile.Name)" -ForegroundColor Gray
    Write-Host "`n   🚀 Starting Unified OOAPI Gateway..." -ForegroundColor Cyan
    Write-Host "   📍 URL: http://localhost:8080" -ForegroundColor Cyan
    Write-Host "   📊 Health: http://localhost:8080/actuator/health" -ForegroundColor Cyan
    Write-Host "   📖 Info: http://localhost:8080/actuator/info" -ForegroundColor Cyan
    Write-Host "`n   Press Ctrl+C to stop the gateway`n" -ForegroundColor Yellow
    
    # Start the application
    java -jar "target/$($jarFile.Name)"
} else {
    Write-Host "   ❌ JAR file not found in target directory!" -ForegroundColor Red
    exit 1
}
