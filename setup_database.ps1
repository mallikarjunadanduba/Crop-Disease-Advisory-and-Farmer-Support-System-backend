Write-Host "Setting up Crop Disease Advisory and Farmer Support System Database..." -ForegroundColor Green
Write-Host ""

Write-Host "Step 1: Creating database 'cdafss_db'..." -ForegroundColor Yellow
try {
    psql -U postgres -c "CREATE DATABASE cdafss_db;"
    Write-Host "Database created successfully!" -ForegroundColor Green
}
catch {
    Write-Host "Error: Failed to create database. Make sure PostgreSQL is running and you have proper permissions." -ForegroundColor Red
    Write-Host "Please run this command manually: psql -U postgres -c `"CREATE DATABASE cdafss_db;`"" -ForegroundColor Yellow
    Read-Host "Press Enter to continue"
    exit 1
}

Write-Host "Step 2: Setting up database schema and sample data..." -ForegroundColor Yellow
try {
    psql -U postgres -d cdafss_db -f database_setup.sql
    Write-Host "Database schema and sample data created successfully!" -ForegroundColor Green
}
catch {
    Write-Host "Error: Failed to run database setup script." -ForegroundColor Red
    Write-Host "Please run this command manually: psql -U postgres -d cdafss_db -f database_setup.sql" -ForegroundColor Yellow
    Read-Host "Press Enter to continue"
    exit 1
}

Write-Host ""
Write-Host "Database setup completed successfully!" -ForegroundColor Green
Write-Host ""
Write-Host "You can now start the application with: mvn spring-boot:run" -ForegroundColor Cyan
Write-Host "Then access Swagger UI at: http://localhost:8080/swagger-ui.html" -ForegroundColor Cyan
Write-Host ""
Read-Host "Press Enter to continue"
