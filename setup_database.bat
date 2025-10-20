@echo off
echo Setting up Crop Disease Advisory and Farmer Support System Database...
echo.

echo Step 1: Creating database 'cdafss_db'...
psql -U postgres -c "CREATE DATABASE cdafss_db;"

if %errorlevel% neq 0 (
    echo Error: Failed to create database. Make sure PostgreSQL is running and you have proper permissions.
    echo Please run this command manually: psql -U postgres -c "CREATE DATABASE cdafss_db;"
    pause
    exit /b 1
)

echo Step 2: Setting up database schema and sample data...
psql -U postgres -d cdafss_db -f database_setup.sql

if %errorlevel% neq 0 (
    echo Error: Failed to run database setup script.
    echo Please run this command manually: psql -U postgres -d cdafss_db -f database_setup.sql
    pause
    exit /b 1
)

echo.
echo Database setup completed successfully!
echo.
echo You can now start the application with: mvn spring-boot:run
echo Then access Swagger UI at: http://localhost:8080/swagger-ui.html
echo.
pause
