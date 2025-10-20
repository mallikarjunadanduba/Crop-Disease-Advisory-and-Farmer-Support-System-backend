@echo off
echo Starting Crop Disease Advisory System Backend...
echo.

cd Crop-Disease-Advisory-and-Farmer-Support-System

echo Checking if Maven is installed...
mvn --version
if %errorlevel% neq 0 (
    echo Maven is not installed or not in PATH. Please install Maven first.
    pause
    exit /b 1
)

echo.
echo Building the project...
mvn clean compile

if %errorlevel% neq 0 (
    echo Build failed. Please check the errors above.
    pause
    exit /b 1
)

echo.
echo Starting the Spring Boot application...
echo The backend will be available at http://localhost:8080
echo Press Ctrl+C to stop the server
echo.

mvn spring-boot:run

pause
