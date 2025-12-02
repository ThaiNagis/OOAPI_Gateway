# =============================================================================
# UNIFIED OOAPI GATEWAY - API TEST SCRIPT
# =============================================================================
# This script tests all major endpoints of the Unified OOAPI Gateway
# =============================================================================

$BASE_URL = "http://localhost:8080"
$SUCCESS_COUNT = 0
$FAIL_COUNT = 0
$TOTAL_TESTS = 0

# Colors for output
function Write-Success {
    param($Message)
    Write-Host "✅ $Message" -ForegroundColor Green
}

function Write-Error-Custom {
    param($Message)
    Write-Host "❌ $Message" -ForegroundColor Red
}

function Write-Info {
    param($Message)
    Write-Host "ℹ️  $Message" -ForegroundColor Cyan
}

function Write-Section {
    param($Title)
    Write-Host "`n============================================" -ForegroundColor Yellow
    Write-Host "  $Title" -ForegroundColor Yellow
    Write-Host "============================================`n" -ForegroundColor Yellow
}

# Test function
function Test-Endpoint {
    param(
        [string]$Name,
        [string]$Url,
        [string]$Method = "GET",
        [hashtable]$Headers = @{},
        [string]$Body = $null
    )
    
    $global:TOTAL_TESTS++
    
    try {
        Write-Host "`n📡 Testing: $Name" -ForegroundColor White
        Write-Host "   URL: $Url" -ForegroundColor Gray
        
        $params = @{
            Uri = $Url
            Method = $Method
            Headers = $Headers
            TimeoutSec = 30
        }
        
        if ($Body) {
            $params.Body = $Body
            $params.ContentType = "application/json"
        }
        
        $response = Invoke-RestMethod @params -ErrorAction Stop
        
        Write-Success "$Name - PASSED"
        Write-Host "   Status: 200 OK" -ForegroundColor Gray
        
        $global:SUCCESS_COUNT++
        return $true
        
    } catch {
        $statusCode = $_.Exception.Response.StatusCode.value__
        
        if ($statusCode -eq 200 -or $statusCode -eq 201) {
            Write-Success "$Name - PASSED (Status: $statusCode)"
            $global:SUCCESS_COUNT++
            return $true
        } else {
            Write-Error-Custom "$Name - FAILED"
            Write-Host "   Error: $($_.Exception.Message)" -ForegroundColor Red
            Write-Host "   Status: $statusCode" -ForegroundColor Red
            $global:FAIL_COUNT++
            return $false
        }
    }
}

# =============================================================================
# START TESTING
# =============================================================================

Write-Host @"
╔══════════════════════════════════════════════════════════════╗
║                                                              ║
║       UNIFIED OOAPI GATEWAY - API TEST SUITE                ║
║                                                              ║
║  Testing all major endpoints...                             ║
║                                                              ║
╚══════════════════════════════════════════════════════════════╝
"@ -ForegroundColor Cyan

# =============================================================================
# 1. HEALTH & INFO CHECKS
# =============================================================================

Write-Section "1. HEALTH & INFO ENDPOINTS"

Test-Endpoint -Name "Health Check" `
              -Url "$BASE_URL/actuator/health"

Test-Endpoint -Name "Application Info" `
              -Url "$BASE_URL/actuator/info"

# =============================================================================
# 2. AUTHENTICATION
# =============================================================================

Write-Section "2. AUTHENTICATION"

$loginBody = @{
    username = "test@liferay.com"
    password = "admin"
} | ConvertTo-Json

$loginResponse = $null
try {
    $loginResponse = Invoke-RestMethod -Uri "$BASE_URL/auth/login" `
                                       -Method POST `
                                       -Body $loginBody `
                                       -ContentType "application/json" `
                                       -ErrorAction Stop
    
    $JWT_TOKEN = $loginResponse.token
    Write-Success "Authentication - PASSED"
    Write-Host "   Token obtained: $($JWT_TOKEN.Substring(0, 50))..." -ForegroundColor Gray
    $global:SUCCESS_COUNT++
    $global:TOTAL_TESTS++
} catch {
    Write-Error-Custom "Authentication - FAILED"
    Write-Host "   Error: $($_.Exception.Message)" -ForegroundColor Red
    $JWT_TOKEN = $null
    $global:FAIL_COUNT++
    $global:TOTAL_TESTS++
}

# Headers with JWT token
$authHeaders = @{
    "Authorization" = "Bearer $JWT_TOKEN"
}

# =============================================================================
# 3. ACADEMIC SESSIONS
# =============================================================================

Write-Section "3. ACADEMIC SESSIONS"

Test-Endpoint -Name "List Academic Sessions" `
              -Url "$BASE_URL/api/ooapi/academic-sessions?pageNumber=1&pageSize=10"

Test-Endpoint -Name "List Academic Sessions (Page 2)" `
              -Url "$BASE_URL/api/ooapi/academic-sessions?pageNumber=2&pageSize=5"

# =============================================================================
# 4. ASSOCIATIONS
# =============================================================================

Write-Section "4. ASSOCIATIONS"

Test-Endpoint -Name "List Associations" `
              -Url "$BASE_URL/association"

# =============================================================================
# 5. BUILDINGS
# =============================================================================

Write-Section "5. BUILDINGS"

Test-Endpoint -Name "List Buildings" `
              -Url "$BASE_URL/api/ooapi/buildings?pageNumber=1&pageSize=10"

Test-Endpoint -Name "List Buildings (Filtered)" `
              -Url "$BASE_URL/api/ooapi/buildings?pageNumber=1&pageSize=10&name=A"

# =============================================================================
# 6. COURSES
# =============================================================================

Write-Section "6. COURSES"

Test-Endpoint -Name "List Courses" `
              -Url "$BASE_URL/api/ooapi/courses?pageNumber=1&pageSize=10"

Test-Endpoint -Name "List Courses (Page 2)" `
              -Url "$BASE_URL/api/ooapi/courses?pageNumber=2&pageSize=5"

# =============================================================================
# 7. EDUCATION SPECIFICATIONS
# =============================================================================

Write-Section "7. EDUCATION SPECIFICATIONS"

Test-Endpoint -Name "List Education Specifications (Legacy)" `
              -Url "$BASE_URL/api/ooapi/educationspecifications?pageNumber=1&pageSize=10"

# =============================================================================
# 8. GROUPS
# =============================================================================

Write-Section "8. GROUPS"

Test-Endpoint -Name "List Groups" `
              -Url "$BASE_URL/api/ooapi/groups?pageNumber=1&pageSize=10"

# =============================================================================
# 9. NEWS FEEDS
# =============================================================================

Write-Section "9. NEWS FEEDS"

Test-Endpoint -Name "List News Feeds" `
              -Url "$BASE_URL/api/ooapi/news-feeds?pageNumber=1&pageSize=10"

# =============================================================================
# 10. ORGANIZATIONS
# =============================================================================

Write-Section "10. ORGANIZATIONS"

Test-Endpoint -Name "List Organizations" `
              -Url "$BASE_URL/api/ooapi/organizations?pageNumber=1&pageSize=10"

# =============================================================================
# 11. PERSONS
# =============================================================================

Write-Section "11. PERSONS"

Test-Endpoint -Name "List Persons" `
              -Url "$BASE_URL/api/ooapi/persons?pageNumber=1&pageSize=10"

Test-Endpoint -Name "List Persons (Filtered)" `
              -Url "$BASE_URL/api/ooapi/persons?pageNumber=1&pageSize=5&givenName=John"

# =============================================================================
# 12. PROGRAMS
# =============================================================================

Write-Section "12. PROGRAMS"

Test-Endpoint -Name "List Programs" `
              -Url "$BASE_URL/api/ooapi/programs?pageNumber=1&pageSize=10"

# =============================================================================
# 13. ROOMS
# =============================================================================

Write-Section "13. ROOMS"

Test-Endpoint -Name "List Rooms" `
              -Url "$BASE_URL/api/ooapi/rooms?pageNumber=1&pageSize=10"

Test-Endpoint -Name "List Rooms (Filtered)" `
              -Url "$BASE_URL/api/ooapi/rooms?pageNumber=1&pageSize=5&name=A"

# =============================================================================
# 14. DEBUG ENDPOINTS
# =============================================================================

Write-Section "14. DEBUG ENDPOINTS (Optional)"

Test-Endpoint -Name "Debug Liferay Buildings" `
              -Url "$BASE_URL/debug/liferay"

Test-Endpoint -Name "Debug Liferay Academic Sessions" `
              -Url "$BASE_URL/debug/liferay-academic-sessions"

# =============================================================================
# SUMMARY
# =============================================================================

Write-Host "`n" -NoNewline
Write-Host "╔══════════════════════════════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║                                                              ║" -ForegroundColor Cyan
Write-Host "║                     TEST SUMMARY                             ║" -ForegroundColor Cyan
Write-Host "║                                                              ║" -ForegroundColor Cyan
Write-Host "╚══════════════════════════════════════════════════════════════╝" -ForegroundColor Cyan
Write-Host ""

Write-Host "📊 Total Tests:    $TOTAL_TESTS" -ForegroundColor White
Write-Host "✅ Passed:         $SUCCESS_COUNT" -ForegroundColor Green
Write-Host "❌ Failed:         $FAIL_COUNT" -ForegroundColor Red

$successRate = [math]::Round(($SUCCESS_COUNT / $TOTAL_TESTS) * 100, 2)
Write-Host "📈 Success Rate:   $successRate%" -ForegroundColor $(if ($successRate -ge 80) { "Green" } else { "Yellow" })

Write-Host "`n"

if ($FAIL_COUNT -eq 0) {
    Write-Host "🎉 ALL TESTS PASSED! Gateway is working perfectly!" -ForegroundColor Green
    exit 0
} else {
    Write-Host "⚠️  Some tests failed. Please check the logs above." -ForegroundColor Yellow
    exit 1
}
