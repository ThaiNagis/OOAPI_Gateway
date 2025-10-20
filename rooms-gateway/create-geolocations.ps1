# Script tạo Geolocation trong Liferay
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Create Geolocations in Liferay       " -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Configuration
$baseUrl = "http://localhost:8080"
$username = "test@liferay.com"
$password = "123"

# Tạo Basic Auth header
$auth = "$username`:$password"
$encodedAuth = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes($auth))
$headers = @{
    "Authorization" = "Basic $encodedAuth"
    "Content-Type" = "application/json"
}

# Danh sách geolocation cho CTU
$geolocations = @(
    @{
        name = "CTU Khu II - Tòa C"
        latitude = 10.029933
        longitude = 105.768632
        description = "Trường Đại học Cần Thơ - Khu II - Tòa C"
    },
    @{
        name = "CTU Khu II - Tòa B"
        latitude = 10.030200
        longitude = 105.768400
        description = "Trường Đại học Cần Thơ - Khu II - Tòa B"
    },
    @{
        name = "CTU Khu II - Tòa D"
        latitude = 10.029700
        longitude = 105.768900
        description = "Trường Đại học Cần Thơ - Khu II - Tòa D"
    },
    @{
        name = "CTU Khu I - Tòa chính"
        latitude = 10.031531
        longitude = 105.769164
        description = "Trường Đại học Cần Thơ - Khu I"
    }
)

Write-Host "Creating $($geolocations.Count) geolocations..." -ForegroundColor Yellow
Write-Host ""

$created = @()
$failed = @()

foreach ($geo in $geolocations) {
    $body = @{
        name = $geo.name
        latitude = $geo.latitude
        longitude = $geo.longitude
        description = $geo.description
    } | ConvertTo-Json

    Write-Host "Creating: $($geo.name)" -ForegroundColor Gray
    Write-Host "  Lat: $($geo.latitude), Lng: $($geo.longitude)" -ForegroundColor Gray

    try {
        $response = Invoke-RestMethod -Uri "$baseUrl/o/c/geolocations/" `
            -Method Post `
            -Headers $headers `
            -Body $body `
            -ErrorAction Stop
        
        Write-Host "  ✓ SUCCESS!" -ForegroundColor Green
        Write-Host "    ID: $($response.id)" -ForegroundColor White
        Write-Host "    ERC: $($response.externalReferenceCode)" -ForegroundColor White
        
        $created += @{
            name = $geo.name
            id = $response.id
            erc = $response.externalReferenceCode
        }
        
    } catch {
        Write-Host "  ✗ FAILED!" -ForegroundColor Red
        Write-Host "    Error: $($_.Exception.Message)" -ForegroundColor Red
        $failed += $geo.name
    }
    
    Write-Host ""
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Summary:" -ForegroundColor Yellow
Write-Host "  Created: $($created.Count)" -ForegroundColor Green
Write-Host "  Failed: $($failed.Count)" -ForegroundColor Red
Write-Host "========================================" -ForegroundColor Cyan

if ($created.Count -gt 0) {
    Write-Host ""
    Write-Host "Created Geolocations:" -ForegroundColor Green
    foreach ($item in $created) {
        Write-Host "  - $($item.name)" -ForegroundColor White
        Write-Host "    ERC: $($item.erc)" -ForegroundColor Gray
    }
    
    Write-Host ""
    Write-Host "To assign geolocation to a room:" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "PATCH $baseUrl/o/c/rooms/{roomId}" -ForegroundColor White
    Write-Host '{' -ForegroundColor Gray
    Write-Host '  "r_geolocation_c_geolocationERC": "' -NoNewline -ForegroundColor Gray
    Write-Host $created[0].erc -NoNewline -ForegroundColor Yellow
    Write-Host '"' -ForegroundColor Gray
    Write-Host '}' -ForegroundColor Gray
}

if ($failed.Count -gt 0) {
    Write-Host ""
    Write-Host "Failed:" -ForegroundColor Red
    foreach ($name in $failed) {
        Write-Host "  - $name" -ForegroundColor White
    }
}

Write-Host ""
