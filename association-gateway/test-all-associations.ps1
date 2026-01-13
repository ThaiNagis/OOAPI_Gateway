# Script để test cả 3 loại association

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Testing POST /association endpoints" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Test 1: Program Offering Association
Write-Host "1. Creating Program Offering Association..." -ForegroundColor Yellow
try {
    $json1 = Get-Content "test-program-association.json" -Raw
    $response1 = Invoke-RestMethod -Uri "http://localhost:9091/association" -Method POST -Body $json1 -ContentType "application/json"
    Write-Host "✓ SUCCESS - Program Association Created" -ForegroundColor Green
    Write-Host "  - Association ID: $($response1.associationId)" -ForegroundColor Gray
    Write-Host "  - Type: $($response1.associationType)" -ForegroundColor Gray
    Write-Host "  - Result Study Load: $($response1.result.studyLoad)" -ForegroundColor Gray
    Write-Host ""
} catch {
    Write-Host "✗ FAILED - Program Association" -ForegroundColor Red
    Write-Host "  Error: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host ""
}

# Test 2: Course Offering Association
Write-Host "2. Creating Course Offering Association..." -ForegroundColor Yellow
try {
    $json2 = Get-Content "test-course-association.json" -Raw
    $response2 = Invoke-RestMethod -Uri "http://localhost:9091/association" -Method POST -Body $json2 -ContentType "application/json"
    Write-Host "✓ SUCCESS - Course Association Created" -ForegroundColor Green
    Write-Host "  - Association ID: $($response2.associationId)" -ForegroundColor Gray
    Write-Host "  - Type: $($response2.associationType)" -ForegroundColor Gray
    Write-Host "  - Result Study Load: $($response2.result.studyLoad)" -ForegroundColor Gray
    Write-Host ""
} catch {
    Write-Host "✗ FAILED - Course Association" -ForegroundColor Red
    Write-Host "  Error: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host ""
}

# Test 3: Component Offering Association
Write-Host "3. Creating Component Offering Association..." -ForegroundColor Yellow
try {
    $json3 = Get-Content "test-component-association.json" -Raw
    $response3 = Invoke-RestMethod -Uri "http://localhost:9091/association" -Method POST -Body $json3 -ContentType "application/json"
    Write-Host "✓ SUCCESS - Component Association Created" -ForegroundColor Green
    Write-Host "  - Association ID: $($response3.associationId)" -ForegroundColor Gray
    Write-Host "  - Type: $($response3.associationType)" -ForegroundColor Gray
    Write-Host "  - Result Weight: $($response3.result.weight)" -ForegroundColor Gray
    Write-Host ""
} catch {
    Write-Host "✗ FAILED - Component Association" -ForegroundColor Red
    Write-Host "  Error: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host ""
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Testing Complete!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
