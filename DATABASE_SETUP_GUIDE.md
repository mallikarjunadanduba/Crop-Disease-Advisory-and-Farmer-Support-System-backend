# Database Setup Guide for Swagger UI Testing

## Prerequisites
- PostgreSQL installed and running
- Access to PostgreSQL as a superuser (usually `postgres` user)

## Step 1: Create the Database

### Option A: Using psql command line
```bash
# Connect to PostgreSQL as superuser
psql -U postgres

# Create the database
CREATE DATABASE cdafss_db;

# Connect to the new database
\c cdafss_db;

# Run the database setup script
\i database_setup.sql
```

### Option B: Using pgAdmin (GUI)
1. Open pgAdmin
2. Connect to your PostgreSQL server
3. Right-click on "Databases" → "Create" → "Database"
4. Name: `cdafss_db`
5. Click "Save"
6. Right-click on the new database → "Query Tool"
7. Copy and paste the contents of `database_setup.sql`
8. Execute the script

## Step 2: Verify Database Setup

Connect to the database and verify tables were created:
```sql
\c cdafss_db;
\dt
```

You should see these tables:
- users
- crops
- diseases
- queries
- query_responses
- government_schemes
- notifications
- discussion_posts
- discussion_comments

## Step 3: Test Sample Data

Check if sample data was inserted:
```sql
SELECT COUNT(*) FROM crops;
SELECT COUNT(*) FROM diseases;
SELECT COUNT(*) FROM government_schemes;
```

## Step 4: Update Application Properties (if needed)

Make sure your `application.properties` has the correct database configuration:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/cdafss_db
spring.datasource.username=postgres
spring.datasource.password=root
```

## Step 5: Start the Application

Once the database is set up, start the application:
```bash
mvn spring-boot:run
```

## Step 6: Access Swagger UI

After successful startup, access:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api-docs

## Troubleshooting

### Database Connection Issues
- Ensure PostgreSQL is running: `pg_ctl status`
- Check if the database exists: `psql -U postgres -l`
- Verify credentials in `application.properties`

### Permission Issues
If you get permission errors, grant necessary privileges:
```sql
GRANT ALL PRIVILEGES ON DATABASE cdafss_db TO postgres;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO postgres;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO postgres;
```

### Port Conflicts
If port 8080 is in use, change it in `application.properties`:
```properties
server.port=8081
```

Then access Swagger UI at: http://localhost:8081/swagger-ui.html
