# Crop Disease Advisory and Farmer Support System

A comprehensive web-based platform that connects farmers, agricultural experts, and administrators to provide crop disease information, preventive measures, and government scheme updates efficiently.

## 🚀 Features

### For Farmers
- **Crop Database**: Browse and search through comprehensive crop information
- **Disease Lookup**: Find diseases affecting specific crops with detailed symptoms and treatments
- **Expert Queries**: Ask questions to agricultural experts and get personalized advice
- **Government Schemes**: Access information about available agricultural schemes and subsidies
- **Discussion Forum**: Share experiences and learn from other farmers
- **Notifications**: Receive alerts about disease outbreaks, weather conditions, and scheme updates

### For Experts
- **Query Management**: View and respond to farmer queries
- **Disease Management**: Add and update disease information
- **Content Moderation**: Moderate discussion forum content
- **Analytics**: View query statistics and response rates

### For Administrators
- **User Management**: Approve expert registrations and manage user accounts
- **Content Management**: Manage crops, diseases, and government schemes
- **System Monitoring**: View system statistics and performance metrics
- **Notification Management**: Send alerts and notifications to users

## 🛠️ Technology Stack

### Backend
- **Java 17**
- **Spring Boot 3.5.6**
- **Spring Security** with JWT authentication
- **Spring Data JPA** for database operations
- **PostgreSQL** database
- **Maven** for dependency management
- **Lombok** for reducing boilerplate code

### API
- **RESTful API** design
- **JWT Authentication** for secure access
- **CORS** configuration for cross-origin requests
- **Swagger/OpenAPI 3.0** documentation with interactive UI

## 📁 Project Structure

```
Crop-Disease-Advisory-and-Farmer-Support-System/
├── src/main/java/com/systemminds/Crop/Disease/Advisory/and/Farmer/Support/System/
│   ├── entity/          # JPA entities
│   ├── repository/      # Data access layer
│   ├── service/         # Business logic layer
│   ├── controller/      # REST API controllers
│   ├── dto/            # Data transfer objects
│   ├── security/       # Security configuration
│   └── util/           # Utility classes
├── src/main/resources/
│   └── application.properties
├── database_setup.sql   # Database schema and sample data
├── start_backend.bat    # Windows script to start backend
├── pom.xml             # Maven dependencies
└── README.md
```

## 🗄️ Database Schema

### Core Entities
- **User**: Farmers, Experts, and Admins with role-based access
- **Crop**: Comprehensive crop information including growing requirements
- **Disease**: Disease details with symptoms, causes, and treatments
- **Query**: Farmer questions and expert responses
- **GovernmentScheme**: Government agricultural schemes and subsidies
- **Notification**: System notifications and alerts
- **DiscussionPost**: Forum posts and comments

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- PostgreSQL 12 or higher
- Maven 3.6 or higher

### Backend Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd Crop-Disease-Advisory-and-Farmer-Support-System
   ```

2. **Configure Database**
   - Install PostgreSQL
   - Create a database named `cdafss_db`
   - Update database credentials in `src/main/resources/application.properties`

3. **Run the Backend**
   ```bash
   cd Crop-Disease-Advisory-and-Farmer-Support-System
   mvn spring-boot:run
   ```
   The backend will be available at `http://localhost:8080`

### API Testing

1. **Start the backend server** (as described above)
2. **Access Swagger UI** at `http://localhost:8080/swagger-ui.html`
3. **Test API endpoints** using the interactive Swagger UI or tools like Postman
4. **API Base URL**: `http://localhost:8080/api`

## 📚 Swagger UI Documentation

This project includes comprehensive Swagger UI documentation for all REST APIs.

### Accessing Swagger UI

Once the application is running, you can access:

- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/api-docs`

### Features

- **🔐 JWT Authentication**: Secure token-based authentication with easy testing
- **📚 Comprehensive Documentation**: Detailed API descriptions, examples, and schemas
- **🏷️ Organized by Tags**: APIs grouped logically (Authentication, Crop Management, etc.)
- **💡 Interactive Testing**: Test endpoints directly from the browser
- **📝 Request/Response Examples**: Real-world examples for all endpoints
- **⚠️ Error Documentation**: Complete error response documentation

### Using Swagger UI

1. **Authentication**:
   - Use `/api/auth/register` to create a new account
   - Use `/api/auth/login` to get a JWT token
   - Click the **Authorize** button (🔒) and enter your token

2. **Testing Endpoints**:
   - Select any endpoint from the list
   - Click **Try it out** to enable testing
   - Fill in required parameters and click **Execute**

3. **API Categories**:
   - **Authentication**: Login, registration, user management
   - **Crop Management**: CRUD operations, search, categorization
   - **Disease Management**: Disease identification and advisory
   - **Discussion Comments**: Community discussions and interactions
   - **Query System**: Farmer questions and expert responses
   - **Government Schemes**: Agricultural schemes and subsidies
   - **Notifications**: Real-time notifications

For detailed Swagger documentation, see [SWAGGER_DOCUMENTATION.md](SWAGGER_DOCUMENTATION.md)

## 🔧 Configuration

### Backend Configuration
Update `src/main/resources/application.properties`:

```properties
# Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/cdafss_db
spring.datasource.username=your_username
spring.datasource.password=your_password

# JWT Configuration
jwt.secret=your_secret_key
jwt.expiration=86400000

# Mail Configuration
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your_email@gmail.com
spring.mail.password=your_app_password
```

### Database Configuration
Ensure PostgreSQL is running and create the database:

```sql
CREATE DATABASE cdafss_db;
```

## 📱 API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/register` - User registration
- `GET /api/auth/me` - Get current user

### Crops
- `GET /api/crops` - Get all crops
- `GET /api/crops/{id}` - Get crop by ID
- `GET /api/crops/search?name={name}` - Search crops
- `POST /api/crops` - Create crop (Admin/Expert)

### Diseases
- `GET /api/diseases` - Get all diseases
- `GET /api/diseases/{id}` - Get disease by ID
- `GET /api/diseases/crop/{cropId}` - Get diseases by crop
- `GET /api/diseases/search?name={name}` - Search diseases

### Queries
- `GET /api/queries` - Get all queries
- `POST /api/queries` - Create query
- `POST /api/queries/{id}/responses` - Add response
- `GET /api/queries/farmer` - Get farmer queries

### Government Schemes
- `GET /api/schemes` - Get all schemes
- `GET /api/schemes/active` - Get active schemes
- `POST /api/schemes` - Create scheme (Admin/Expert)

## 🔐 Security Features

- **JWT Authentication**: Secure token-based authentication
- **Role-based Access Control**: Different access levels for Farmers, Experts, and Admins
- **CORS Configuration**: Secure cross-origin resource sharing
- **Input Validation**: Server-side validation for all inputs
- **Password Encryption**: BCrypt password hashing

## 🧪 Testing

### Backend Testing
```bash
cd Crop-Disease-Advisory-and-Farmer-Support-System
mvn test
```

### API Testing
```bash
# Test using curl
curl -X GET http://localhost:8080/api/crops
```

## 📦 Deployment

### Backend Deployment
1. Build the JAR file:
   ```bash
   mvn clean package
   ```

2. Run the JAR file:
   ```bash
   java -jar target/Crop-Disease-Advisory-and-Farmer-Support-System-0.0.1-SNAPSHOT.jar
   ```

### Database Deployment
1. Run the database setup script:
   ```bash
   psql -U username -d cdafss_db -f database_setup.sql
   ```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 📞 Support

For support, email support@cropadvisory.com or create an issue in the repository.

## 🙏 Acknowledgments

- Spring Boot team for the excellent framework
- PostgreSQL team for the robust database
- All contributors who helped build this system
#   C r o p - D i s e a s e - A d v i s o r y - a n d - F a r m e r - S u p p o r t - S y s t e m - b a c k e n d  
 