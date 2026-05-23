# Quick Start Guide

## Option 1: Using Docker (Recommended)

### Prerequisites
- Docker and Docker Compose installed
- Java 17+ installed
- Maven 3.6+ installed

### Steps

1. **Start MySQL using Docker Compose**
```bash
docker-compose up -d
```

2. **Wait for MySQL to be ready** (usually takes 10-15 seconds)
```bash
docker-compose ps
# Wait until STATUS shows "healthy"
```

3. **Build the application**
```bash
mvn clean install
```

4. **Run the application**
```bash
mvn spring-boot:run
```

The API will start on `http://localhost:8080`

5. **Stop MySQL when done**
```bash
docker-compose down
```

## Option 2: Manual MySQL Setup

### Prerequisites
- MySQL 8.0 or higher installed and running
- Java 17+ installed
- Maven 3.6+ installed

### Steps

1. **Create the database**
```sql
CREATE DATABASE video_rental_db;
```

2. **Create database user (optional but recommended)**
```sql
CREATE USER 'rental_user'@'localhost' IDENTIFIED BY 'rental_password';
GRANT ALL PRIVILEGES ON video_rental_db.* TO 'rental_user'@'localhost';
FLUSH PRIVILEGES;
```

3. **Update application.properties** (if using custom credentials)
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/video_rental_db
spring.datasource.username=rental_user
spring.datasource.password=rental_password
```

4. **Build the application**
```bash
mvn clean install
```

5. **Run the application**
```bash
mvn spring-boot:run
```

The API will start on `http://localhost:8080`

## Verify Installation

### Check if API is running
```bash
curl http://localhost:8080/api/videos
```

You should get an empty array or existing videos:
```json
[]
```

### Register a test user
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "password123",
    "firstName": "Test",
    "lastName": "User"
  }'
```

Expected response (201 Created):
```json
{
  "id": 1,
  "email": "test@example.com",
  "firstName": "Test",
  "lastName": "User",
  "role": "CUSTOMER",
  "message": "User registered successfully"
}
```

### Login with the test user
```bash
curl -X GET "http://localhost:8080/api/auth/login?email=test@example.com&password=password123"
```

Expected response (200 OK):
```json
{
  "id": 1,
  "email": "test@example.com",
  "firstName": "Test",
  "lastName": "User",
  "role": "CUSTOMER",
  "message": "Login successful"
}
```

## Run Tests

### Run all tests
```bash
mvn test
```

### Run tests for a specific class
```bash
mvn test -Dtest=UserServiceTest
```

### Run tests with coverage
```bash
mvn test jacoco:report
```

Coverage report will be available at `target/site/jacoco/index.html`

## Build JAR for Deployment

```bash
mvn clean package
```

This creates an executable JAR file at `target/rent-video-api-1.0.0.jar`

Run it with:
```bash
java -jar target/rent-video-api-1.0.0.jar
```

## Troubleshooting

### MySQL Connection Error
- Ensure MySQL is running
- Verify database name, username, and password
- Check MySQL is listening on port 3306

### Port 8080 Already in Use
Change the port in `application.properties`:
```properties
server.port=8090
```

### Build Failure
- Ensure Java 17+ is installed: `java -version`
- Ensure Maven 3.6+ is installed: `mvn -version`
- Clear Maven cache: `mvn clean`

### Tests Failing
- Make sure MySQL is stopped or a test database is configured
- Run: `mvn clean test`

## Next Steps

1. Read [API-USAGE.md](API-USAGE.md) for API examples
2. Check [README.md](README.md) for detailed documentation
3. Review the source code in `src/main/java/com/rentsvideo/`
4. Examine the test files in `src/test/java/com/rentsvideo/`

## IDE Setup

### IntelliJ IDEA
1. Open the project folder
2. Right-click on `pom.xml` → Add as Maven Project
3. Wait for dependencies to download
4. Run `VideoRentalApiApplication` from the IDE

### Visual Studio Code
1. Install Java Extension Pack
2. Open the project folder
3. Maven dependencies will auto-load
4. Debug using the Debug tab

### Eclipse
1. File → Import → Existing Maven Projects
2. Select the project folder
3. Right-click project → Maven → Update Project
4. Run as Spring Boot App

## Default Credentials (if using sample data)

After running `sample-data.sql`:

**Admin User**
- Email: admin@example.com
- Password: password123
- Role: ADMIN

**Customer Users**
- Email: customer1@example.com
- Password: password123
- Email: customer2@example.com
- Password: password123
- Role: CUSTOMER
