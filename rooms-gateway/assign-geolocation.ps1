# Script gán Geolocation cho Room
param(
    [Parameter(Mandatory=$false)]
    [string]$RoomId,
    
    [Parameter(Mandatory=$false)]
    [string]$GeolocationERC
)

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Assign Geolocation to Room           " -ForegroundColor Cyan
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

# Nếu không có tham số, lấy danh sách
if (-not $RoomId -or -not $GeolocationERC) {
    Write-Host "Usage Examples:" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "# Assign by ERC:" -ForegroundColor Gray
    Write-Host '.\assign-geolocation.ps1 -RoomId "41779" -GeolocationERC "abc-123-xyz"' -ForegroundColor White
    Write-Host ""
    Write-Host "# Or assign interactively:" -ForegroundColor Gray
    Write-Host '.\assign-geolocation.ps1' -ForegroundColor White
    Write-Host ""
    
    # Lấy danh sách rooms
    Write-Host "Fetching rooms..." -ForegroundColor Yellow
    try {
        $roomsResponse = Invoke-RestMethod -Uri "$baseUrl/o/c/rooms/" -Headers $headers
        Write-Host "Found $($roomsResponse.totalCount) rooms" -ForegroundColor Green
        Write-Host ""
        
        # Hiển thị 5 room đầu
        $rooms = $roomsResponse.items | Select-Object -First 5
        Write-Host "Available Rooms (showing first 5):" -ForegroundColor Cyan
        foreach ($room in $rooms) {
            Write-Host "  ID: $($room.id) - $($room.name) ($($room.abbreviation))" -ForegroundColor White
            if ($room.r_geolocation_c_geolocationERC) {
                Write-Host "    Current Geolocation: $($room.r_geolocation_c_geolocationERC)" -ForegroundColor Gray
            }
        }
        Write-Host ""
    } catch {
        Write-Host "Error fetching rooms: $($_.Exception.Message)" -ForegroundColor Red
    }
    
    # Lấy danh sách geolocations
    Write-Host "Fetching geolocations..." -ForegroundColor Yellow
    try {
        $geoResponse = Invoke-RestMethod -Uri "$baseUrl/o/c/geolocations/" -Headers $headers
        Write-Host "Found $($geoResponse.totalCount) geolocations" -ForegroundColor Green
        Write-Host ""
        
        Write-Host "Available Geolocations:" -ForegroundColor Cyan
        foreach ($geo in $geoResponse.items) {
            Write-Host "  ERC: $($geo.externalReferenceCode)" -ForegroundColor White
            Write-Host "    Name: $($geo.name)" -ForegroundColor Gray
            Write-Host "    Coords: $($geo.latitude), $($geo.longitude)" -ForegroundColor Gray
            Write-Host ""
        }
    } catch {
        Write-Host "Error fetching geolocations: $($_.Exception.Message)" -ForegroundColor Red
    }
    
    # Hỏi user
    Write-Host "========================================" -ForegroundColor Cyan
    $RoomId = Read-Host "Enter Room ID"
    $GeolocationERC = Read-Host "Enter Geolocation ERC"
}

if (-not $RoomId -or -not $GeolocationERC) {
    Write-Host "Error: Both RoomId and GeolocationERC are required!" -ForegroundColor Red
    exit 1
}

# Gán geolocation
Write-Host ""
Write-Host "Assigning geolocation to room..." -ForegroundColor Yellow
Write-Host "  Room ID: $RoomId" -ForegroundColor White
Write-Host "  Geolocation ERC: $GeolocationERC" -ForegroundColor White
Write-Host ""

$body = @{
    r_geolocation_c_geolocationERC = $GeolocationERC
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/o/c/rooms/$RoomId" `
        -Method Patch `
        -Headers $headers `
        -Body $body `
        -ErrorAction Stop
    
    Write-Host "✓ SUCCESS!" -ForegroundColor Green
    Write-Host ""
    Write-Host "Updated Room:" -ForegroundColor Cyan
    Write-Host "  ID: $($response.id)" -ForegroundColor White
    Write-Host "  Name: $($response.name)" -ForegroundColor White
    Write-Host "  Geolocation ERC: $($response.r_geolocation_c_geolocationERC)" -ForegroundColor White
    Write-Host ""
    Write-Host "Test OOAPI:" -ForegroundColor Yellow
    Write-Host "  http://localhost:9091/api/ooapi/rooms/$RoomId" -ForegroundColor Cyan
    
} catch {
    Write-Host "✗ FAILED!" -ForegroundColor Red
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
    
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $reader.BaseStream.Position = 0
        $reader.DiscardBufferedData()
        $responseBody = $reader.ReadToEnd()
        Write-Host "Response: $responseBody" -ForegroundColor Gray
    }
}

Write-Host ""
