# Developer Checklist

Use this checklist to ensure the project is properly set up and all components are working correctly.

## Pre-Requisites ✓

- [ ] Java 17 or higher installed
  ```bash
  java -version
  ```

- [ ] Maven 3.6 or higher installed
  ```bash
  mvn -version
  ```

- [ ] MySQL 8.0 or Docker installed
  ```bash
  mysql --version
  # OR
  docker --version
  ```

- [ ] Git installed (for version control)
  ```bash
  git --version
  ```

## Project Setup ✓

### Database Setup

- [ ] Database created or Docker container running
  ```bash
  # Manual: CREATE DATABASE video_rental_db;
  # OR Docker: docker-compose up -d
  ```

- [ ] Database credentials verified in `application.properties`
  - [ ] URL: `jdbc:mysql://localhost:3306/video_rental_db`
  - [ ] Username: `root` (or your user)
  - [ ] Password: verified

- [ ] Tables created (auto-created by Hibernate)
  - [ ] `users` table exists
  - [ ] `videos` table exists

### Project Build

- [ ] Project cloned or files copied to workspace
  ```bash
  cd java_rental_apis
  ```

- [ ] All dependencies resolved
  ```bash
  mvn clean install
  ```

- [ ] No compilation errors
  - [ ] Check Maven build success: `BUILD SUCCESS`

## Application Startup ✓

- [ ] Application starts without errors
  ```bash
  mvn spring-boot:run
  ```

- [ ] Check for startup messages:
  - [ ] "Started VideoRentalApiApplication"
  - [ ] "Exposing 8080"
  - [ ] No ERROR messages

- [ ] Application is accessible
  ```bash
  curl http://localhost:8080/api/videos
  ```

- [ ] Receives valid response (empty array or existing videos)
  ```json
  []
  ```

## Core Functionality Tests ✓

### User Registration

- [ ] Can register new user
  ```bash
  curl -X POST http://localhost:8080/api/auth/register \
    -H "Content-Type: application/json" \
    -d '{"email":"test@example.com","password":"password123","firstName":"Test","lastName":"User"}'
  ```

- [ ] Response is 201 Created
- [ ] Response contains user details with correct fields
  - [ ] id
  - [ ] email
  - [ ] firstName
  - [ ] lastName
  - [ ] role: "CUSTOMER" (default)

- [ ] Cannot register duplicate email
  ```bash
  # Try registering same email again
  ```
  - [ ] Response is 409 Conflict

- [ ] Cannot register with empty fields
  - [ ] Empty email: 400 Bad Request
  - [ ] Empty password: 400 Bad Request
  - [ ] Empty firstName: 400 Bad Request
  - [ ] Empty lastName: 400 Bad Request

### User Login

- [ ] Can login with valid credentials
  ```bash
  curl -X GET "http://localhost:8080/api/auth/login?email=test@example.com&password=password123"
  ```

- [ ] Response is 200 OK
- [ ] Response contains user details
  - [ ] id
  - [ ] email
  - [ ] firstName
  - [ ] lastName
  - [ ] role

- [ ] Cannot login with invalid password
  ```bash
  curl -X GET "http://localhost:8080/api/auth/login?email=test@example.com&password=wrongpassword"
  ```
  - [ ] Response is 401 Unauthorized

- [ ] Cannot login non-existent user
  - [ ] Response is 404 Not Found

### Video Browsing (Public)

- [ ] Can view all videos (public endpoint)
  ```bash
  curl http://localhost:8080/api/videos
  ```
  - [ ] Response is 200 OK
  - [ ] Response is array (empty initially)

- [ ] Can view available videos (public endpoint)
  ```bash
  curl http://localhost:8080/api/videos/available
  ```
  - [ ] Response is 200 OK

- [ ] Can view video by ID (public endpoint)
  ```bash
  curl http://localhost:8080/api/videos/1
  ```
  - [ ] If video exists: 200 OK
  - [ ] If video doesn't exist: 404 Not Found

### Video Management (Admin Only)

- [ ] Registered admin user
  ```bash
  curl -X POST http://localhost:8080/api/auth/register \
    -H "Content-Type: application/json" \
    -d '{"email":"admin@example.com","password":"password123","firstName":"Admin","lastName":"User","role":"ADMIN"}'
  ```

- [ ] Can create video as admin
  ```bash
  curl -X POST http://localhost:8080/api/videos \
    -H "Content-Type: application/json" \
    -u admin@example.com:password123 \
    -d '{"title":"Test Movie","director":"Test Director","genre":"Action"}'
  ```
  - [ ] Response is 201 Created
  - [ ] Video appears in videos list

- [ ] Cannot create video as customer
  ```bash
  curl -X POST http://localhost:8080/api/videos \
    -H "Content-Type: application/json" \
    -u test@example.com:password123 \
    -d '{"title":"Test","director":"Test","genre":"Action"}'
  ```
  - [ ] Response is 403 Forbidden

- [ ] Can update video as admin
  ```bash
  curl -X PUT http://localhost:8080/api/videos/1 \
    -H "Content-Type: application/json" \
    -u admin@example.com:password123 \
    -d '{"title":"Updated Title","director":"Test","genre":"Action"}'
  ```
  - [ ] Response is 200 OK
  - [ ] Video updated in database

- [ ] Can delete video as admin
  ```bash
  curl -X DELETE http://localhost:8080/api/videos/1 \
    -u admin@example.com:password123
  ```
  - [ ] Response is 200 OK
  - [ ] Video removed from database

## Authentication & Security ✓

- [ ] Passwords are hashed (BCrypt)
  - [ ] Check database: passwords should be long hashed strings
  - [ ] NOT plain text

- [ ] Basic Auth works with valid credentials
  ```bash
  curl -u admin@example.com:password123 http://localhost:8080/api/videos
  ```
  - [ ] Response is 200 OK

- [ ] Basic Auth fails with invalid credentials
  ```bash
  curl -u admin@example.com:wrongpassword http://localhost:8080/api/videos
  ```
  - [ ] Response is 401 Unauthorized

- [ ] Public endpoints don't require authentication
  ```bash
  curl http://localhost:8080/api/auth/register
  ```
  - [ ] Response is 400 (bad request) or 201 (with valid data)
  - [ ] NOT 401 Unauthorized

- [ ] Protected endpoints require authentication
  ```bash
  curl http://localhost:8080/api/videos/create
  ```
  - [ ] Response should indicate missing auth

## Error Handling ✓

- [ ] 400 Bad Request for invalid input
  ```bash
  curl -X POST http://localhost:8080/api/auth/register \
    -d '{"email":"test@example.com"}'  # Missing required fields
  ```

- [ ] 401 Unauthorized for invalid credentials
- [ ] 403 Forbidden for insufficient permissions
- [ ] 404 Not Found for non-existent resources
- [ ] 409 Conflict for duplicate emails
- [ ] 500 Internal Server Error for server issues

- [ ] Error responses are consistent format
  ```json
  {
    "error": "...",
    "message": "...",
    "status": 400
  }
  ```

## Unit Tests ✓

- [ ] Tests exist
  - [ ] `UserServiceTest.java` exists
  - [ ] `VideoServiceTest.java` exists

- [ ] All tests pass
  ```bash
  mvn test
  ```
  - [ ] Output shows: `Tests run: X, Failures: 0, Errors: 0`

- [ ] Test coverage includes
  - [ ] User registration
  - [ ] User login
  - [ ] Password validation
  - [ ] Video CRUD operations
  - [ ] Error handling

## Code Quality ✓

### Code Organization

- [ ] Files are in correct packages
  - [ ] Controllers in `com.rentsvideo.controller`
  - [ ] Services in `com.rentsvideo.service`
  - [ ] Entities in `com.rentsvideo.entity`
  - [ ] Repositories in `com.rentsvideo.repository`
  - [ ] Security in `com.rentsvideo.security`
  - [ ] Exceptions in `com.rentsvideo.exception`
  - [ ] DTOs in `com.rentsvideo.dto`

- [ ] Each class has single responsibility
- [ ] No circular dependencies

### Configuration

- [ ] `application.properties` configured correctly
  - [ ] Database URL correct
  - [ ] Username and password set
  - [ ] Port 8080
  - [ ] JPA DDL: update or create

- [ ] `application-test.properties` configured for testing
  - [ ] Uses H2 database
  - [ ] DDL: create-drop

### Dependencies

- [ ] `pom.xml` has all required dependencies
  - [ ] Spring Boot Starter Web
  - [ ] Spring Data JPA
  - [ ] Spring Security
  - [ ] MySQL Connector
  - [ ] Lombok
  - [ ] JUnit 5
  - [ ] Mockito

## Documentation ✓

- [ ] README.md exists and describes project
- [ ] SETUP.md has quick start instructions
- [ ] API-USAGE.md has curl examples
- [ ] ENDPOINTS.md lists all endpoints
- [ ] PROJECT-STRUCTURE.md explains architecture
- [ ] IMPLEMENTATION-SUMMARY.md documents requirements
- [ ] TROUBLESHOOTING.md provides solutions

## Docker (Optional) ✓

- [ ] Dockerfile exists
- [ ] docker-compose.yml exists
- [ ] Can build Docker image
  ```bash
  docker build -t video-rental-api .
  ```

- [ ] Can run with Docker
  ```bash
  docker-compose up -d
  ```

- [ ] MySQL container is healthy
  ```bash
  docker-compose ps
  ```

## Version Control ✓

- [ ] .gitignore is configured
  - [ ] Excludes target/
  - [ ] Excludes .idea/
  - [ ] Excludes *.class
  - [ ] Excludes application.properties (optional)

- [ ] README is in repository root
- [ ] Project can be committed to GitHub
  ```bash
  git init
  git add .
  git commit -m "Initial commit"
  ```

## Verification Workflow

### Quick Verification (5 minutes)

```bash
# 1. Start application
mvn clean spring-boot:run

# 2. In another terminal, verify APIs work
curl http://localhost:8080/api/videos

# 3. Register user
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"test123","firstName":"Test","lastName":"User"}'

# 4. Check tests pass
mvn test
```

### Full Verification (15 minutes)

1. [ ] Complete all items in "Core Functionality Tests"
2. [ ] Complete all items in "Authentication & Security"
3. [ ] Complete all items in "Error Handling"
4. [ ] Run: `mvn test`
5. [ ] Check database tables have data

### Pre-Submission Checklist

- [ ] All tests pass: `mvn test`
- [ ] Build succeeds: `mvn clean install`
- [ ] Application starts: `mvn spring-boot:run`
- [ ] No compiler warnings
- [ ] No runtime errors
- [ ] Database set up and accessible
- [ ] All endpoints working
- [ ] Authentication working
- [ ] Authorization working
- [ ] Error handling working
- [ ] Documentation complete
- [ ] Code committed to GitHub
- [ ] README includes setup instructions

## Sign-Off

- [ ] **Developer**: All checklist items completed
- [ ] **Code Review**: Code reviewed and approved
- [ ] **Testing**: All tests passed
- [ ] **Documentation**: Complete and accurate
- [ ] **Ready for Submission**: Yes

---

## Notes Section

Use this space to document any issues encountered or special setup steps:

```
[Notes go here]
```

---

**Last Updated**: [Date]
**Verified By**: [Name]
