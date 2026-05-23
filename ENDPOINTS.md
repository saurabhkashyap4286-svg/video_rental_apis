# Video Rental API - Endpoints Reference

## Quick Reference Guide

### Base URL
```
http://localhost:8080
```

## Public Endpoints (No Authentication Required)

### User Management

| Method | Endpoint | Description | Request | Response |
|--------|----------|-------------|---------|----------|
| POST | `/api/auth/register` | Register new user | UserRegistrationRequest | UserRegistrationResponse (201) |
| GET | `/api/auth/login` | Login user | Query params: email, password | UserLoginResponse (200) |

### Video Browsing

| Method | Endpoint | Description | Response |
|--------|----------|-------------|----------|
| GET | `/api/videos` | Get all videos | List<VideoResponse> (200) |
| GET | `/api/videos/available` | Get available videos | List<VideoResponse> (200) |
| GET | `/api/videos/{id}` | Get video by ID | VideoResponse (200) |

---

## Protected Endpoints (Authentication Required - Admin Only)

### Video Management (Admin)

| Method | Endpoint | Description | Auth | Request | Response |
|--------|----------|-------------|------|---------|----------|
| POST | `/api/videos` | Create new video | Basic Auth + ADMIN role | VideoRequest | VideoResponse (201) |
| PUT | `/api/videos/{id}` | Update video | Basic Auth + ADMIN role | VideoRequest | VideoResponse (200) |
| DELETE | `/api/videos/{id}` | Delete video | Basic Auth + ADMIN role | N/A | Success message (200) |

---

## Request/Response Schemas

### UserRegistrationRequest
```json
{
  "email": "string (required)",
  "password": "string (required)",
  "firstName": "string (required)",
  "lastName": "string (required)",
  "role": "CUSTOMER|ADMIN (optional, defaults to CUSTOMER)"
}
```

### UserRegistrationResponse
```json
{
  "id": "long",
  "email": "string",
  "firstName": "string",
  "lastName": "string",
  "role": "CUSTOMER|ADMIN",
  "message": "User registered successfully"
}
```

### UserLoginResponse
```json
{
  "id": "long",
  "email": "string",
  "firstName": "string",
  "lastName": "string",
  "role": "CUSTOMER|ADMIN",
  "message": "Login successful"
}
```

### VideoRequest
```json
{
  "title": "string (required)",
  "director": "string (required)",
  "genre": "string (required)",
  "availabilityStatus": "boolean (optional, defaults to true)"
}
```

### VideoResponse
```json
{
  "id": "long",
  "title": "string",
  "director": "string",
  "genre": "string",
  "availabilityStatus": "boolean"
}
```

### Error Response
```json
{
  "error": "string",
  "message": "string",
  "status": "integer"
}
```

---

## HTTP Status Codes

| Code | Description | Common Scenarios |
|------|-------------|------------------|
| 200 | OK | Successful GET, PUT, or login |
| 201 | Created | Successful POST (resource created) |
| 400 | Bad Request | Invalid input, missing required fields |
| 401 | Unauthorized | Invalid credentials, missing auth |
| 403 | Forbidden | Authenticated but insufficient permissions |
| 404 | Not Found | Resource does not exist |
| 409 | Conflict | Duplicate email during registration |
| 500 | Internal Server Error | Server-side error |

---

## Authentication Methods

### HTTP Basic Auth
Used for protected endpoints.

**Format**: `Authorization: Basic base64(email:password)`

**Example**:
```bash
curl -u admin@example.com:password123 http://localhost:8080/api/videos
```

---

## Complete Endpoint Summary

### Total Endpoints: 10

#### Public Endpoints: 5
1. `POST /api/auth/register` - User registration
2. `GET /api/auth/login` - User login
3. `GET /api/videos` - List all videos
4. `GET /api/videos/available` - List available videos
5. `GET /api/videos/{id}` - Get video details

#### Protected Endpoints (Admin): 5
6. `POST /api/videos` - Create video
7. `PUT /api/videos/{id}` - Update video
8. `DELETE /api/videos/{id}` - Delete video

---

## Roles and Permissions

### CUSTOMER Role
- Can register
- Can login
- Can view all videos
- Can view available videos
- Can view video details

### ADMIN Role
- Can register (if registration allows)
- Can login
- Can view all videos
- Can view available videos
- Can view video details
- **Can create videos** ✓
- **Can update videos** ✓
- **Can delete videos** ✓

---

## Example Workflows

### Register and Login
```bash
# 1. Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe"
  }'

# 2. Login
curl -X GET "http://localhost:8080/api/auth/login?email=user@example.com&password=password123"

# 3. View videos (no auth needed)
curl http://localhost:8080/api/videos
```

### Admin: Create and Manage Videos
```bash
# 1. Register as admin
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@example.com",
    "password": "admin123",
    "firstName": "Admin",
    "lastName": "User",
    "role": "ADMIN"
  }'

# 2. Create video (admin only)
curl -X POST http://localhost:8080/api/videos \
  -H "Content-Type: application/json" \
  -u admin@example.com:admin123 \
  -d '{
    "title": "Avatar",
    "director": "James Cameron",
    "genre": "Sci-Fi"
  }'

# 3. Update video (admin only)
curl -X PUT http://localhost:8080/api/videos/1 \
  -H "Content-Type: application/json" \
  -u admin@example.com:admin123 \
  -d '{
    "title": "Avatar Extended",
    "director": "James Cameron",
    "genre": "Sci-Fi",
    "availabilityStatus": true
  }'

# 4. Delete video (admin only)
curl -X DELETE http://localhost:8080/api/videos/1 \
  -u admin@example.com:admin123
```

---

## Request Validation

### User Registration Validation
- ✓ Email is required and must be unique
- ✓ Password is required and non-empty
- ✓ First name is required and non-empty
- ✓ Last name is required and non-empty
- ✓ Role defaults to CUSTOMER

### Video Request Validation
- ✓ Title is required and non-empty
- ✓ Director is required and non-empty
- ✓ Genre is required and non-empty
- ✓ Availability status defaults to true

---

## Notes

1. **Basic Auth Format**: Email and password are sent as base64-encoded string
2. **Password Security**: Passwords are hashed with BCrypt (strength 10), never stored in plain text
3. **Stateless API**: No sessions, each request is independent
4. **CORS**: Not configured by default, add if frontend is on different domain
5. **Rate Limiting**: Not implemented, add for production
6. **Pagination**: Not implemented for large datasets
7. **Sorting/Filtering**: Limited, can be enhanced

---

## Testing the API

### Using Postman
1. Set request type to GET/POST/PUT/DELETE
2. Enter the URL
3. For protected endpoints, go to "Authorization" tab
4. Select "Basic Auth"
5. Enter email as username and password as password
6. Send the request

### Using curl
```bash
# Public endpoint
curl http://localhost:8080/api/videos

# Protected endpoint
curl -u email@example.com:password123 http://localhost:8080/api/videos/1
```

### Using REST Client (VSCode)
Create a file `.http` or `.rest`:
```http
### Register
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "email": "test@example.com",
  "password": "password123",
  "firstName": "Test",
  "lastName": "User"
}

### Login
GET http://localhost:8080/api/auth/login?email=test@example.com&password=password123

### Get All Videos
GET http://localhost:8080/api/videos

### Create Video (Admin)
POST http://localhost:8080/api/videos
Authorization: Basic admin@example.com:password123
Content-Type: application/json

{
  "title": "New Movie",
  "director": "Director Name",
  "genre": "Genre"
}
```
