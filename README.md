# Video Rental API

A RESTful API service for managing an online video rental system, built with Spring Boot and MySQL.

## Features

- **User Authentication & Authorization**
  - User registration with BCrypt password hashing
  - Basic Auth for login
  - Two roles: CUSTOMER and ADMIN
  - Role-based access control (RBAC)

- **User Management**
  - Registration endpoint for new users
  - Login with email and password verification
  - Default role assignment (CUSTOMER if not specified)

- **Video Management**
  - Browse all available videos
  - CRUD operations for videos (Admin only)
  - Availability status tracking
  - Video details: Title, Director, Genre

## Technologies Used

- **Framework**: Spring Boot 3.1.5
- **Language**: Java 17
- **Database**: MySQL 8.0
- **Security**: Spring Security with Basic Auth
- **ORM**: Spring Data JPA / Hibernate
- **Build Tool**: Maven
- **Testing**: JUnit 5, Mockito
- **Password Encoding**: BCrypt

## Project Structure

```
src/
├── main/
│   ├── java/com/rentsvideo/
│   │   ├── controller/      # REST Controllers
│   │   ├── entity/          # JPA Entities
│   │   ├── service/         # Business Logic
│   │   ├── repository/      # Data Access Layer
│   │   ├── security/        # Security Configuration
│   │   ├── exception/       # Custom Exceptions & Global Error Handler
│   │   ├── dto/             # Data Transfer Objects
│   │   └── VideoRentalApiApplication.java  # Main Application Class
│   └── resources/
│       ├── application.properties       # Main Configuration
│       └── application-test.properties  # Test Configuration
└── test/
    └── java/com/rentsvideo/            # Unit Tests
```

## Setup Instructions

### Prerequisites

- Java 17 or higher
- MySQL 8.0 or higher
- Maven 3.6+
- Git

### Database Setup

1. Create a MySQL database:
```sql
CREATE DATABASE video_rental_db;
```

2. Update `src/main/resources/application.properties` with your MySQL credentials:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/video_rental_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=your_password
```

### Build and Run

1. Clone the repository:
```bash
git clone <repository-url>
cd java_rental_apis
```

2. Build the project:
```bash
mvn clean install
```

3. Run the application:
```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`

## API Endpoints

### User Management (Public Endpoints)

#### Register User
```
POST /api/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe",
  "role": "CUSTOMER"  // Optional, defaults to CUSTOMER
}

Response: 201 Created
{
  "id": 1,
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "CUSTOMER",
  "message": "User registered successfully"
}
```

#### Login User
```
GET /api/auth/login?email=user@example.com&password=password123

Response: 200 OK
{
  "id": 1,
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "CUSTOMER",
  "message": "Login successful"
}
```

### Video Management

#### Get All Available Videos (Public)
```
GET /api/videos/available

Response: 200 OK
[
  {
    "id": 1,
    "title": "The Matrix",
    "director": "Lana Wachowski",
    "genre": "Sci-Fi",
    "availabilityStatus": true
  }
]
```

#### Get All Videos (Public)
```
GET /api/videos

Response: 200 OK
[
  {
    "id": 1,
    "title": "The Matrix",
    "director": "Lana Wachowski",
    "genre": "Sci-Fi",
    "availabilityStatus": true
  }
]
```

#### Get Video by ID (Public)
```
GET /api/videos/{id}

Response: 200 OK
{
  "id": 1,
  "title": "The Matrix",
  "director": "Lana Wachowski",
  "genre": "Sci-Fi",
  "availabilityStatus": true
}
```

#### Create Video (Admin Only)
```
POST /api/videos
Authorization: Basic auth_token
Content-Type: application/json

{
  "title": "Inception",
  "director": "Christopher Nolan",
  "genre": "Sci-Fi",
  "availabilityStatus": true
}

Response: 201 Created
{
  "id": 2,
  "title": "Inception",
  "director": "Christopher Nolan",
  "genre": "Sci-Fi",
  "availabilityStatus": true
}
```

#### Update Video (Admin Only)
```
PUT /api/videos/{id}
Authorization: Basic auth_token
Content-Type: application/json

{
  "title": "The Matrix Reloaded",
  "director": "Lana Wachowski",
  "genre": "Sci-Fi",
  "availabilityStatus": true
}

Response: 200 OK
{
  "id": 1,
  "title": "The Matrix Reloaded",
  "director": "Lana Wachowski",
  "genre": "Sci-Fi",
  "availabilityStatus": true
}
```

#### Delete Video (Admin Only)
```
DELETE /api/videos/{id}
Authorization: Basic auth_token

Response: 200 OK
{
  "message": "Video deleted successfully"
}
```

## Authentication

The API uses HTTP Basic Authentication for protected endpoints.

For Basic Auth, use:
- Username: user email
- Password: user password

Example using curl:
```bash
curl -u user@example.com:password123 http://localhost:8080/api/videos/1
```

## Error Handling

The API returns appropriate HTTP status codes:

- **200 OK**: Successful GET, PUT request
- **201 Created**: Successful POST request
- **400 Bad Request**: Invalid input
- **401 Unauthorized**: Authentication failed
- **404 Not Found**: Resource not found
- **409 Conflict**: Resource already exists (e.g., duplicate email)
- **500 Internal Server Error**: Server error

Example error response:
```json
{
  "error": "Not Found",
  "message": "Video not found with id: 999",
  "status": 404
}
```

## Unit Tests

Run the tests with:
```bash
mvn test
```

Test coverage includes:
- User registration and validation
- User login and password validation
- Video CRUD operations
- Exception handling

## Security Notes

- Passwords are hashed using BCrypt
- All sensitive operations require authentication
- Admin-only endpoints enforce role-based access control
- CSRF protection is disabled for API (stateless authentication)
- Session management is set to STATELESS

## Future Enhancements

- JWT token-based authentication
- Rental history tracking
- Video ratings and reviews
- Advanced search and filtering
- API documentation with Swagger/OpenAPI
- Docker containerization
- Integration tests with TestContainers

## License

This project is provided as an educational assignment.

## Support

For issues or questions, please refer to the project documentation or contact the development team.
