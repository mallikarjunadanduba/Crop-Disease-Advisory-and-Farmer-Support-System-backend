@echo off
echo Starting Crop Disease Advisory and Farmer Support System...

REM Kill any existing Java processes
echo Killing existing Java processes...
taskkill /IM java.exe /F >nul 2>&1

REM Wait a moment
timeout /t 2 /nobreak >nul

REM Check if port 8080 is available
netstat -an | findstr :8080 >nul
if %errorlevel% == 0 (
    echo Port 8080 is busy, trying port 8081...
    set SERVER_PORT=8081
) else (
    echo Port 8080 is available
    set SERVER_PORT=8080
)

REM Check if port 8081 is available if 8080 is busy
if "%SERVER_PORT%" == "8081" (
    netstat -an | findstr :8081 >nul
    if %errorlevel% == 0 (
        echo Port 8081 is also busy, trying port 8082...
        set SERVER_PORT=8082
    )
)

echo Starting application on port %SERVER_PORT%...

REM Start the application with the determined port
java -Dserver.port=%SERVER_PORT% -jar target/Crop-Disease-Advisory-and-Farmer-Support-System-0.0.1-SNAPSHOT.war

pause
