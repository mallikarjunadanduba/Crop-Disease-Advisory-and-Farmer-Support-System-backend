# Quick Start Guide

## Prerequisites
- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+
- Git

## 🚀 Quick Setup (5 minutes)

### 1. Clone and Navigate
```bash
git clone <repository-url>
cd Crop-Disease-Advisory-and-Farmer-Support-System
```

### 2. Set Up Database
**Option A: Automated Setup (Windows)**
```bash
# Run the database setup script
setup_database.bat
```

**Option B: Manual Setup**
```bash
# Connect to PostgreSQL
psql -U postgres

# Create database
CREATE DATABASE cdafss_db;
\c cdafss_db;

# Run setup script
\i database_setup.sql
```

### 3. Start Application
```bash
mvn spring-boot:run
```

### 4. Access Swagger UI
Open your browser and go to:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api-docs

## 🧪 Test the API

### 1. Register a New User
1. Go to Swagger UI
2. Find **Authentication** section
3. Use `POST /api/auth/register` endpoint
4. Try it out with sample data:
   ```json
   {
     "name": "John Doe",
     "email": "farmer@example.com",
     "password": "password123",
     "mobileNumber": "+1234567890",
     "role": "FARMER"
   }
   ```

### 2. Login and Get Token
1. Use `POST /api/auth/login` endpoint
2. Enter your credentials
3. Copy the JWT token from response

### 3. Authorize in Swagger UI
1. Click the **Authorize** button (🔒) at the top
2. Enter: `Bearer <your-jwt-token>`
3. Click **Authorize**

### 4. Test Protected Endpoints
Now you can test any protected endpoint like:
- `GET /api/crops` - Get all crops
- `GET /api/crops/search?name=wheat` - Search crops
- `POST /api/discussion/comments` - Create a comment

## 🔧 Troubleshooting

### Database Connection Issues
- Ensure PostgreSQL is running: `pg_ctl status`
- Check database exists: `psql -U postgres -l`
- Verify credentials in `application.properties`

### Port Already in Use
Change port in `application.properties`:
```properties
server.port=8081
```
Then access: http://localhost:8081/swagger-ui.html

### Permission Denied
Grant database permissions:
```sql
GRANT ALL PRIVILEGES ON DATABASE cdafss_db TO postgres;
```

## 📚 Next Steps

1. **Explore APIs**: Use Swagger UI to test all endpoints
2. **Read Documentation**: Check [SWAGGER_DOCUMENTATION.md](SWAGGER_DOCUMENTATION.md)
3. **Frontend Integration**: Use the API endpoints in your frontend
4. **Customization**: Modify the code to fit your needs

## 🆘 Need Help?

- Check the [README.md](README.md) for detailed documentation
- Review [DATABASE_SETUP_GUIDE.md](DATABASE_SETUP_GUIDE.md) for database issues
- See [SWAGGER_DOCUMENTATION.md](SWAGGER_DOCUMENTATION.md) for API details
