# Script kiểm tra Room data từ Liferay
param(
    [Parameter(Mandatory=$false)]
    [string]$RoomId = "41779"
)

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Check Room Data from Liferay         " -ForegroundColor Cyan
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

Write-Host "Fetching room $RoomId from Liferay..." -ForegroundColor Yellow
Write-Host "URL: $baseUrl/o/c/rooms/$RoomId" -ForegroundColor Gray
Write-Host ""

try {
    $room = Invoke-RestMethod -Uri "$baseUrl/o/c/rooms/$RoomId" -Headers $headers
    
    Write-Host "✓ Room found!" -ForegroundColor Green
    Write-Host ""
    Write-Host "Room Details:" -ForegroundColor Cyan
    Write-Host "  ID: $($room.id)" -ForegroundColor White
    Write-Host "  Name: $($room.name)" -ForegroundColor White
    Write-Host "  External Ref Code: $($room.externalReferenceCode)" -ForegroundColor White
    Write-Host ""
    
    Write-Host "Geolocation Fields:" -ForegroundColor Yellow
    Write-Host "  r_rooms_c_geolocationId: $($room.r_rooms_c_geolocationId)" -ForegroundColor White
    Write-Host "  r_rooms_c_geolocationERC: $($room.r_rooms_c_geolocationERC)" -ForegroundColor White
    Write-Host ""
    
    # Kiểm tra tất cả fields có chứa "geo"
    Write-Host "All fields containing 'geo' (case-insensitive):" -ForegroundColor Cyan
    $room.PSObject.Properties | Where-Object { $_.Name -like "*geo*" } | ForEach-Object {
        Write-Host "  $($_.Name): $($_.Value)" -ForegroundColor Gray
    }
    Write-Host ""
    
    # Kiểm tra tất cả relationship fields
    Write-Host "All relationship fields (r_*):" -ForegroundColor Cyan
    $room.PSObject.Properties | Where-Object { $_.Name -like "r_*" } | ForEach-Object {
        Write-Host "  $($_.Name): $($_.Value)" -ForegroundColor Gray
    }
    Write-Host ""
    
    if (-not $room.r_rooms_c_geolocationERC -and -not $room.r_rooms_c_geolocationId) {
        Write-Host "⚠ WARNING: Room does NOT have geolocation assigned!" -ForegroundColor Red
        Write-Host ""
        Write-Host "To assign geolocation:" -ForegroundColor Yellow
        Write-Host "  1. Create geolocation: .\create-geolocations.ps1" -ForegroundColor White
        Write-Host "  2. Assign to room: .\assign-geolocation.ps1 -RoomId $RoomId -GeolocationERC <ERC>" -ForegroundColor White
    } else {
        Write-Host "✓ Room has geolocation!" -ForegroundColor Green
        
        if ($room.r_rooms_c_geolocationERC) {
            Write-Host ""
            Write-Host "Fetching geolocation details..." -ForegroundColor Yellow
            
            try {
                $geo = Invoke-RestMethod -Uri "$baseUrl/o/c/geolocations/$($room.r_rooms_c_geolocationERC)" -Headers $headers
                Write-Host "✓ Geolocation found!" -ForegroundColor Green
                Write-Host ""
                Write-Host "Geolocation Details:" -ForegroundColor Cyan
                Write-Host "  ID: $($geo.id)" -ForegroundColor White
                Write-Host "  Name: $($geo.name)" -ForegroundColor White
                Write-Host "  Latitude: $($geo.latitude)" -ForegroundColor White
                Write-Host "  Longitude: $($geo.longitude)" -ForegroundColor White
                Write-Host ""
                Write-Host "✓ Geolocation data is VALID!" -ForegroundColor Green
            } catch {
                Write-Host "✗ Geolocation NOT found!" -ForegroundColor Red
                Write-Host "  Error: $($_.Exception.Message)" -ForegroundColor Red
            }
        }
    }
    
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "Full JSON Response:" -ForegroundColor Yellow
    Write-Host ($room | ConvertTo-Json -Depth 5) -ForegroundColor Gray
    
} catch {
    Write-Host "✗ Failed to fetch room!" -ForegroundColor Red
    Write-Host "  Error: $($_.Exception.Message)" -ForegroundColor Red
    
    if ($_.Exception.Response) {
        $statusCode = $_.Exception.Response.StatusCode.value__
        Write-Host "  Status Code: $statusCode" -ForegroundColor Red
    }
}

Write-Host ""
