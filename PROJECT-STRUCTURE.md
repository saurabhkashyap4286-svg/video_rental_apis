# Project Structure

## Overview

This document describes the structure and organization of the Video Rental API project.

## Directory Layout

```
java_rental_apis/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/rentsvideo/
│   │   │       ├── VideoRentalApiApplication.java    # Main Spring Boot Application
│   │   │       ├── controller/                        # REST Controllers
│   │   │       │   ├── UserController.java           # User registration & login
│   │   │       │   └── VideoController.java          # Video CRUD operations
│   │   │       ├── entity/                           # JPA Entity Classes
│   │   │       │   ├── User.java                     # User entity with roles
│   │   │       │   └── Video.java                    # Video entity
│   │   │       ├── repository/                       # Spring Data JPA Repositories
│   │   │       │   ├── UserRepository.java           # User data access
│   │   │       │   └── VideoRepository.java          # Video data access
│   │   │       ├── service/                          # Business Logic Services
│   │   │       │   ├── UserService.java              # User registration, login, validation
│   │   │       │   └── VideoService.java             # Video CRUD operations
│   │   │       ├── security/                         # Spring Security Configuration
│   │   │       │   ├── SecurityConfig.java           # Security configuration with Basic Auth
│   │   │       │   └── CustomUserDetailsService.java # Custom user details loader
│   │   │       ├── exception/                        # Exception Handling
│   │   │       │   ├── ResourceNotFoundException.java  # 404 errors
│   │   │       │   ├── UserAlreadyExistsException.java # Duplicate user
│   │   │       │   ├── UnauthorizedException.java     # Authentication failures
│   │   │       │   ├── InvalidInputException.java      # Validation errors
│   │   │       │   └── GlobalExceptionHandler.java     # Centralized error handling
│   │   │       └── dto/                              # Data Transfer Objects
│   │   │           ├── UserRegistrationRequest.java   # Register user input
│   │   │           ├── UserRegistrationResponse.java  # Register user output
│   │   │           ├── UserLoginResponse.java         # Login output
│   │   │           ├── VideoRequest.java              # Create/update video input
│   │   │           └── VideoResponse.java             # Video output
│   │   └── resources/
│   │       ├── application.properties                # Main configuration (MySQL)
│   │       └── application-test.properties           # Test configuration (H2)
│   └── test/
│       └── java/
│           └── com/rentsvideo/
│               └── service/                          # Unit Tests
│                   ├── UserServiceTest.java          # User service tests
│                   └── VideoServiceTest.java         # Video service tests
│
├── pom.xml                                           # Maven dependencies & build config
├── README.md                                         # Project documentation
├── SETUP.md                                          # Quick start guide
├── API-USAGE.md                                      # API examples with curl
├── PROJECT-STRUCTURE.md                              # This file
├── Dockerfile                                        # Docker image configuration
├── docker-compose.yml                                # MySQL + Spring Boot setup
├── .gitignore                                        # Git ignore patterns
└── sample-data.sql                                   # Sample data for testing
```

## Layer-wise Organization

### 1. **Entity Layer** (`entity/`)
- **User.java**: Represents a user in the system
  - Fields: id, email, password, firstName, lastName, role
  - Role Enum: CUSTOMER, ADMIN
  - Relationships: One user can perform multiple actions

- **Video.java**: Represents a video in the rental system
  - Fields: id, title, director, genre, availabilityStatus, createdAt
  - No relationships (simplified version)

### 2. **Repository Layer** (`repository/`)
- **UserRepository.java**: JPA Repository for User entity
  - Methods: findByEmail, existsByEmail
  - Extends JpaRepository for standard CRUD operations

- **VideoRepository.java**: JPA Repository for Video entity
  - Methods: findByAvailabilityStatus
  - Extends JpaRepository for standard CRUD operations

### 3. **Service Layer** (`service/`)
- **UserService.java**: Business logic for user operations
  - registerUser: Create new user with validation
  - getUserByEmail: Retrieve user by email
  - validatePassword: Check password against BCrypt hash
  - Methods handle validation and throw custom exceptions

- **VideoService.java**: Business logic for video operations
  - createVideo: Add new video with validation
  - updateVideo: Modify existing video
  - deleteVideo: Remove video
  - getVideoById: Retrieve single video
  - getAllVideos: Retrieve all videos
  - getAvailableVideos: Filter available videos
  - Includes input validation

### 4. **Controller Layer** (`controller/`)
- **UserController.java**: REST endpoints for user management
  - POST /api/auth/register: Public endpoint for registration
  - GET /api/auth/login: Public endpoint for login
  - Maps requests to UserService
  - Returns appropriate HTTP status codes (201, 200, 401, 409)

- **VideoController.java**: REST endpoints for video management
  - GET /api/videos: List all videos (public)
  - GET /api/videos/available: List available videos (public)
  - GET /api/videos/{id}: Get single video (public)
  - POST /api/videos: Create video (admin only)
  - PUT /api/videos/{id}: Update video (admin only)
  - DELETE /api/videos/{id}: Delete video (admin only)
  - Uses @PreAuthorize for role-based access control

### 5. **Security Layer** (`security/`)
- **SecurityConfig.java**: Spring Security configuration
  - Configures HTTP Basic Authentication
  - Sets STATELESS session policy for REST API
  - Defines public and protected endpoints
  - Enables method-level security with @PreAuthorize
  - Registers custom authentication provider

- **CustomUserDetailsService.java**: Custom UserDetailsService
  - Loads user from database by email
  - Converts User entity to Spring Security UserDetails
  - Assigns authorities based on role (ROLE_ADMIN, ROLE_CUSTOMER)

### 6. **Exception Handling** (`exception/`)
- **ResourceNotFoundException**: Thrown when entity not found (404)
- **UserAlreadyExistsException**: Thrown for duplicate users (409)
- **UnauthorizedException**: Thrown for invalid credentials (401)
- **InvalidInputException**: Thrown for validation failures (400)
- **GlobalExceptionHandler**: @RestControllerAdvice for centralized error handling
  - Catches all custom exceptions
  - Returns consistent error response format
  - Includes appropriate HTTP status codes

### 7. **DTO Layer** (`dto/`)
- **UserRegistrationRequest**: Input DTO for user registration
  - Contains: email, password, firstName, lastName, role
- **UserRegistrationResponse**: Output DTO for registration response
  - Contains: id, email, firstName, lastName, role, message
- **UserLoginResponse**: Output DTO for login response
  - Similar to registration response
- **VideoRequest**: Input DTO for video creation/update
  - Contains: title, director, genre, availabilityStatus
- **VideoResponse**: Output DTO for video response
  - Contains: id, title, director, genre, availabilityStatus

### 8. **Configuration** (`resources/`)
- **application.properties**: Main configuration
  - MySQL connection details
  - JPA/Hibernate settings
  - Server port
  - Logging configuration
  
- **application-test.properties**: Test configuration
  - H2 in-memory database
  - Test-specific JPA settings

## Request-Response Flow

### User Registration Flow
```
Client Request (POST /api/auth/register)
    ↓
UserController.register()
    ↓
UserService.registerUser()
    ↓
- Validate input
- Check if email exists (UserRepository)
- Encode password (BCryptPasswordEncoder)
- Save user (UserRepository)
    ↓
UserRegistrationResponse
    ↓
Client Response (201 Created)
```

### Video Creation Flow (Admin)
```
Client Request (POST /api/videos, with Basic Auth)
    ↓
SecurityConfig (validates credentials)
    ↓
CustomUserDetailsService (loads user and authorities)
    ↓
VideoController.createVideo() [@PreAuthorize("hasRole('ADMIN')")]
    ↓
VideoService.createVideo()
    ↓
- Validate input
- Create Video entity
- Save video (VideoRepository)
    ↓
VideoResponse
    ↓
Client Response (201 Created)
```

## Database Schema

### users table
```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    role ENUM('CUSTOMER', 'ADMIN') NOT NULL DEFAULT 'CUSTOMER'
);
```

### videos table
```sql
CREATE TABLE videos (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    director VARCHAR(255) NOT NULL,
    genre VARCHAR(255) NOT NULL,
    availability_status BOOLEAN NOT NULL DEFAULT true,
    created_at BIGINT NOT NULL
);
```

## Dependencies

### Core Framework
- Spring Boot 3.1.5
- Spring Web
- Spring Data JPA
- Spring Security

### Database
- MySQL Connector/J
- Hibernate (via Spring Data JPA)

### Utilities
- Lombok (annotation processing)
- BCrypt (password encryption)

### Testing
- JUnit 5
- Mockito
- Spring Security Test
- H2 Database (in-memory for tests)

## Code Patterns

### Repository Pattern
```java
userRepository.findByEmail(email)  // Custom query
userRepository.findAll()           // Standard CRUD
userRepository.save(user)          // Create/Update
```

### Service Pattern
- Business logic encapsulation
- Input validation
- Exception handling
- DTO conversion

### Dependency Injection
```java
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
}
```

### Exception Handling
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handle(...) { ... }
}
```

## Testing Strategy

### Unit Tests
- Test service layer business logic
- Use Mockito for repository mocking
- Test happy path and error scenarios
- Coverage for UserService and VideoService

### Integration Tests (Optional Enhancement)
- Test controller endpoints
- Test database integration
- Test security configuration

### Test Database
- Uses H2 in-memory database
- Configured in application-test.properties
- Auto-creates schema
- Drops schema after tests (create-drop)

## Security Architecture

### Authentication
- HTTP Basic Auth over HTTPS (in production)
- Email/password credentials
- BCrypt password hashing (strength 10)

### Authorization
- Role-based access control (RBAC)
- Two roles: CUSTOMER and ADMIN
- Method-level security with @PreAuthorize
- Endpoint-level security in SecurityConfig

### Protection Mechanisms
- CSRF disabled (stateless API)
- Stateless sessions
- Password never exposed in responses
- Role information from database

## Deployment Considerations

### Production Readiness
- Change database credentials in application.properties
- Enable HTTPS for Basic Auth
- Add CORS configuration if needed
- Configure proper logging levels
- Add API rate limiting
- Set up monitoring and alerts

### Scalability
- Currently single-instance
- Stateless design allows horizontal scaling
- Database can be scaled separately
- Consider caching for video listings

### Database Backups
- Regular MySQL backups recommended
- Use Docker volumes for data persistence
- Consider database replication for HA

## Future Enhancements

1. **JWT Authentication**: Replace Basic Auth with JWT tokens
2. **Rental Records**: Track video rentals and returns
3. **User Reviews**: Add rating and review system
4. **Search and Filtering**: Advanced video search
5. **Pagination**: For large video lists
6. **Swagger/OpenAPI**: API documentation
7. **Integration Tests**: Comprehensive integration test suite
8. **API Versioning**: Support for multiple API versions
9. **Caching**: Redis for frequently accessed data
10. **Message Queue**: Async processing with RabbitMQ/Kafka
