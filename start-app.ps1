# PowerShell script to start the application with automatic port detection
Write-Host "Starting Crop Disease Advisory and Farmer Support System..." -ForegroundColor Green

# Kill any existing Java processes
Write-Host "Killing existing Java processes..." -ForegroundColor Yellow
Get-Process -Name "java" -ErrorAction SilentlyContinue | Stop-Process -Force

# Wait a moment
Start-Sleep -Seconds 2

# Function to check if a port is available
function Test-Port {
    param([int]$Port)
    $connection = Get-NetTCPConnection -LocalPort $Port -ErrorAction SilentlyContinue
    return $connection -eq $null
}

# Find an available port starting from 8080
$port = 8080
while (-not (Test-Port -Port $port)) {
    $port++
    if ($port -gt 8090) {
        Write-Host "No available ports found between 8080-8090" -ForegroundColor Red
        exit 1
    }
}

Write-Host "Starting application on port $port" -ForegroundColor Green

# Start the application
$env:SERVER_PORT = $port
java -Dserver.port=$port -jar target/Crop-Disease-Advisory-and-Farmer-Support-System-0.0.1-SNAPSHOT.war
