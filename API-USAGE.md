# Video Rental API - cURL Usage Examples

This document provides examples of how to test the Video Rental API using curl commands.

## Base URL
```
http://localhost:8080
```

## 1. User Registration

### Register a new customer user
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "newuser@example.com",
    "password": "password123",
    "firstName": "Jane",
    "lastName": "Doe"
  }'
```

### Register a new admin user
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@example.com",
    "password": "password123",
    "firstName": "Admin",
    "lastName": "User",
    "role": "ADMIN"
  }'
```

## 2. User Login

### Login with valid credentials
```bash
curl -X GET "http://localhost:8080/api/auth/login?email=newuser@example.com&password=password123" \
  -H "Content-Type: application/json"
```

### Login with invalid credentials
```bash
curl -X GET "http://localhost:8080/api/auth/login?email=newuser@example.com&password=wrongpassword" \
  -H "Content-Type: application/json"
```

## 3. Video Management - Public Endpoints

### Get all available videos
```bash
curl -X GET http://localhost:8080/api/videos/available \
  -H "Content-Type: application/json"
```

### Get all videos (including unavailable)
```bash
curl -X GET http://localhost:8080/api/videos \
  -H "Content-Type: application/json"
```

### Get a specific video by ID
```bash
curl -X GET http://localhost:8080/api/videos/1 \
  -H "Content-Type: application/json"
```

## 4. Video Management - Admin Only Endpoints

### Create a new video (Admin only)
```bash
curl -X POST http://localhost:8080/api/videos \
  -H "Content-Type: application/json" \
  -u admin@example.com:password123 \
  -d '{
    "title": "Avatar",
    "director": "James Cameron",
    "genre": "Sci-Fi",
    "availabilityStatus": true
  }'
```

### Update a video (Admin only)
```bash
curl -X PUT http://localhost:8080/api/videos/1 \
  -H "Content-Type: application/json" \
  -u admin@example.com:password123 \
  -d '{
    "title": "The Matrix Reloaded",
    "director": "Lana Wachowski",
    "genre": "Sci-Fi",
    "availabilityStatus": true
  }'
```

### Delete a video (Admin only)
```bash
curl -X DELETE http://localhost:8080/api/videos/1 \
  -u admin@example.com:password123
```

### Try to create a video as a customer (should fail with 403)
```bash
curl -X POST http://localhost:8080/api/videos \
  -H "Content-Type: application/json" \
  -u customer1@example.com:password123 \
  -d '{
    "title": "New Movie",
    "director": "Test Director",
    "genre": "Drama",
    "availabilityStatus": true
  }'
```

## Error Cases

### Register with duplicate email
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "existing@example.com",
    "password": "password123",
    "firstName": "Test",
    "lastName": "User"
  }'
# Should return 409 Conflict
```

### Get non-existent video
```bash
curl -X GET http://localhost:8080/api/videos/9999 \
  -H "Content-Type: application/json"
# Should return 404 Not Found
```

### Create video with missing required field
```bash
curl -X POST http://localhost:8080/api/videos \
  -H "Content-Type: application/json" \
  -u admin@example.com:password123 \
  -d '{
    "title": "Test Movie",
    "director": "Test Director"
    # Genre is missing
  }'
# Should return 400 Bad Request
```

### Access admin endpoint without authentication
```bash
curl -X POST http://localhost:8080/api/videos \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Test Movie",
    "director": "Test Director",
    "genre": "Drama"
  }'
# Should return 401 Unauthorized
```

## HTTP Status Codes

- **200 OK**: Successful GET/PUT request
- **201 Created**: Successful POST request (resource created)
- **400 Bad Request**: Invalid input data
- **401 Unauthorized**: Missing or invalid authentication
- **403 Forbidden**: Authenticated but user lacks required role
- **404 Not Found**: Resource not found
- **409 Conflict**: Duplicate resource (e.g., duplicate email)
- **500 Internal Server Error**: Server-side error

## Authentication

The API uses HTTP Basic Authentication. Format:
```
-u username:password
```

For example:
```bash
-u admin@example.com:password123
```

This automatically adds the Authorization header with Base64 encoded credentials.

## Tips

1. Install `jq` for better JSON formatting:
   ```bash
   curl ... | jq
   ```

2. Save a response to a file:
   ```bash
   curl -X GET http://localhost:8080/api/videos > videos.json
   ```

3. Use variables in curl:
   ```bash
   USER_EMAIL="admin@example.com"
   PASSWORD="password123"
   curl -u $USER_EMAIL:$PASSWORD http://localhost:8080/api/videos
   ```

4. View response headers:
   ```bash
   curl -i http://localhost:8080/api/videos
   ```

5. Send raw data:
   ```bash
   curl -X POST http://localhost:8080/api/auth/register \
     -H "Content-Type: application/json" \
     -d @request.json
   ```
