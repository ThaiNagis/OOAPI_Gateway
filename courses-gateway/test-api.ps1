# PowerShell script để test API

Write-Host "======================================" -ForegroundColor Cyan
Write-Host "Testing Courses Gateway API" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "1. Testing GET /api/ooapi/courses..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:9096/api/ooapi/courses?pageNumber=1&pageSize=5" `
        -Method GET `
        -ContentType "application/json" `
        -TimeoutSec 30 `
        -UseBasicParsing
    
    Write-Host "Status Code: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "Response:" -ForegroundColor Green
    $response.Content | ConvertFrom-Json | ConvertTo-Json -Depth 10
} catch {
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "======================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "2. Testing GET /api/ooapi/courses/43371..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:9096/api/ooapi/courses/43371" `
        -Method GET `
        -ContentType "application/json" `
        -TimeoutSec 30 `
        -UseBasicParsing
    
    Write-Host "Status Code: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "Response:" -ForegroundColor Green
    $response.Content | ConvertFrom-Json | ConvertTo-Json -Depth 10
} catch {
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "======================================" -ForegroundColor Cyan
Write-Host "Tests completed!" -ForegroundColor Cyan
