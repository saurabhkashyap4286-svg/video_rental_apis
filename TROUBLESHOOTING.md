# Troubleshooting Guide

This guide covers common issues and their solutions.

## Database Issues

### Problem: "Connection refused" or "Cannot connect to MySQL"

**Causes:**
- MySQL service not running
- Wrong hostname/port
- Wrong credentials
- Database doesn't exist

**Solutions:**

1. **Check if MySQL is running:**
   ```bash
   # Windows
   sc query MySQL80
   
   # Linux
   sudo systemctl status mysql
   
   # macOS
   brew services list
   ```

2. **Start MySQL service:**
   ```bash
   # Windows
   net start MySQL80
   
   # Linux
   sudo systemctl start mysql
   
   # macOS
   brew services start mysql
   ```

3. **Verify MySQL is listening:**
   ```bash
   mysql -u root -p
   ```

4. **Check connection string in application.properties:**
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/video_rental_db
   spring.datasource.username=root
   spring.datasource.password=your_password
   ```

5. **Create database if missing:**
   ```sql
   CREATE DATABASE video_rental_db;
   ```

### Problem: "Access denied for user 'root'@'localhost'"

**Solution:**
1. Verify the password is correct
2. Reset MySQL root password:
   ```bash
   # Windows (run as Administrator)
   mysqld --skip-grant-tables
   
   # In another terminal
   mysql -u root
   FLUSH PRIVILEGES;
   ALTER USER 'root'@'localhost' IDENTIFIED BY 'newpassword';
   ```

3. Update `application.properties` with correct password

### Problem: "Table 'video_rental_db.users' doesn't exist"

**Causes:**
- Database not created
- JPA/Hibernate DDL not executed
- Wrong database name

**Solutions:**
1. Create database manually:
   ```sql
   CREATE DATABASE video_rental_db;
   ```

2. Check `application.properties`:
   ```properties
   spring.jpa.hibernate.ddl-auto=update
   ```
   Should be `create`, `create-drop`, or `update`

3. Restart application:
   ```bash
   mvn spring-boot:run
   ```

## Build Issues

### Problem: "BUILD FAILURE" with Maven

**Check:**
1. Java version is 17 or higher:
   ```bash
   java -version
   ```

2. Maven is 3.6+:
   ```bash
   mvn -version
   ```

3. Clear Maven cache:
   ```bash
   mvn clean
   ```

4. Download dependencies:
   ```bash
   mvn install
   ```

### Problem: "Cannot find symbol" compilation errors

**Solutions:**
1. Ensure all imports are correct
2. Check Java version compatibility
3. Run Maven clean:
   ```bash
   mvn clean compile
   ```

4. Reload project in IDE

### Problem: "Cannot resolve symbol 'BCryptPasswordEncoder'"

**Solution:**
- Add Spring Security to pom.xml (already included):
  ```xml
  <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-security</artifactId>
  </dependency>
  ```

## Runtime Issues

### Problem: "Port 8080 already in use"

**Solutions:**
1. Change port in `application.properties`:
   ```properties
   server.port=8090
   ```

2. Kill process using port 8080:
   ```bash
   # Windows
   netstat -ano | findstr :8080
   taskkill /PID <PID> /F
   
   # Linux/macOS
   lsof -ti:8080 | xargs kill -9
   ```

### Problem: Application starts but API not responding

**Check:**
1. Application is fully started:
   ```
   Started VideoRentalApiApplication
   ```
   should appear in console

2. Verify correct URL:
   ```bash
   curl http://localhost:8080/api/videos
   ```

3. Check logs for errors:
   - Look for `ERROR` or `Exception` in console
   - File: Check `spring.log` if configured

### Problem: "404 Not Found" on valid endpoints

**Causes:**
- Wrong URL or port
- Application not running
- Typo in endpoint path

**Solutions:**
1. Verify application is running:
   ```bash
   curl http://localhost:8080/api/videos
   ```

2. Check the exact endpoint path (case-sensitive)

3. Verify in controller that endpoint is mapped correctly

### Problem: "401 Unauthorized" on protected endpoint

**Causes:**
- Missing or invalid credentials
- Invalid email/password combination
- User doesn't exist

**Solutions:**
1. Register a user first:
   ```bash
   curl -X POST http://localhost:8080/api/auth/register \
     -H "Content-Type: application/json" \
     -d '{"email":"test@example.com","password":"password123","firstName":"Test","lastName":"User"}'
   ```

2. Use correct credentials:
   ```bash
   curl -u test@example.com:password123 http://localhost:8080/api/videos
   ```

3. Verify user exists in database:
   ```bash
   curl -X GET "http://localhost:8080/api/auth/login?email=test@example.com&password=password123"
   ```

### Problem: "403 Forbidden" when trying to create video

**Cause:** User doesn't have ADMIN role

**Solution:**
1. Register as ADMIN:
   ```bash
   curl -X POST http://localhost:8080/api/auth/register \
     -H "Content-Type: application/json" \
     -d '{"email":"admin@example.com","password":"password123","firstName":"Admin","lastName":"User","role":"ADMIN"}'
   ```

2. Use ADMIN credentials:
   ```bash
   curl -X POST http://localhost:8080/api/videos \
     -H "Content-Type: application/json" \
     -u admin@example.com:password123 \
     -d '{"title":"Test","director":"Director","genre":"Action"}'
   ```

## Test Issues

### Problem: Tests fail with "Cannot connect to database"

**Cause:** Tests trying to connect to MySQL instead of H2

**Solution:**
1. Ensure test profile is active:
   ```bash
   mvn test -Dspring.profiles.active=test
   ```

2. Check `application-test.properties` exists and is correct

3. Run specific test:
   ```bash
   mvn test -Dtest=UserServiceTest
   ```

### Problem: "Table doesn't exist" in tests

**Solution:**
- Check `application-test.properties`:
  ```properties
  spring.jpa.hibernate.ddl-auto=create-drop
  ```

- H2 should auto-create tables from entities

### Problem: Tests pass locally but fail in CI/CD

**Causes:**
- Environment differences
- Missing dependencies
- Different Java version

**Solutions:**
1. Check Java version:
   ```bash
   java -version
   ```

2. Run clean build:
   ```bash
   mvn clean install
   ```

3. Check test output for specific errors

## Docker Issues

### Problem: "Cannot connect to Docker daemon"

**Solution:**
1. Start Docker service:
   ```bash
   # Windows (PowerShell as Administrator)
   [Environment]::SetEnvironmentVariable("DOCKER_HOST", "npipe:////./pipe/docker_engine", "User")
   
   # Linux
   sudo systemctl start docker
   ```

### Problem: "MySQL container won't start"

**Solutions:**
1. Check logs:
   ```bash
   docker-compose logs mysql
   ```

2. Verify port 3306 is free:
   ```bash
   netstat -ano | findstr :3306
   ```

3. Remove old container:
   ```bash
   docker-compose down
   docker-compose up -d
   ```

### Problem: "Cannot find image mysql:8.0"

**Solution:**
Docker will download it automatically, but you can pre-pull:
```bash
docker pull mysql:8.0
```

## IDE Issues

### IntelliJ IDEA

**Problem: "Project SDK not configured"**
- Go to: File → Project Structure → Project
- Select Project SDK: Java 17+

**Problem: "Tomcat not configured"**
- Spring Boot doesn't need Tomcat configuration
- Just run `VideoRentalApiApplication` as Spring Boot app

### Visual Studio Code

**Problem: "Java extension not working"**
1. Install Extension Pack for Java
2. Reload window: Ctrl+Shift+P → Developer: Reload Window

**Problem: "Can't debug application"**
- Click Debug (Ctrl+Shift+D)
- Select "Java" as environment
- Run as "Debug Java"

### Eclipse

**Problem: "Project has errors"**
- Right-click project → Maven → Update Project
- Project → Clean

## Performance Issues

### Problem: Application slow on startup

**Cause:** Slow disk I/O, many dependencies

**Solutions:**
1. Increase heap size:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xmx512m"
   ```

2. Profile startup:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Dspring.jmx.enabled=true"
   ```

### Problem: Slow API responses

**Causes:**
- Database query slow
- Missing indexes
- Too much data

**Solutions:**
1. Check database logs
2. Add indexes if needed
3. Implement pagination/filtering

## Security Issues

### Problem: Password not being hashed

**Cause:** BCryptPasswordEncoder not being used

**Verify:**
1. Check UserService.registerUser() uses passwordEncoder.encode()
2. Verify SecurityConfig creates BCryptPasswordEncoder bean
3. Check database stores hashed password (long string)

### Problem: CORS errors when accessing from frontend

**Solution:**
Add CORS configuration to SecurityConfig:
```java
@Bean
public WebMvcConfigurer corsConfigurer() {
    return new WebMvcConfigurer() {
        @Override
        public void addCorsMappings(CorsRegistry registry) {
            registry.addMapping("/**")
                .allowedOrigins("http://localhost:3000")
                .allowedMethods("*");
        }
    };
}
```

## Common Error Messages

### "Duplicate entry 'email' for key 'users.email'"
- Email already registered
- User must use unique email

### "BadCredentialsException"
- Wrong password
- User entered incorrect password

### "UsernameNotFoundException"
- User email not found
- User hasn't registered yet

### "AccessDeniedException"
- User doesn't have required role
- CUSTOMER trying to create video (needs ADMIN)

## Getting Help

1. **Check logs**: Look for ERROR or Exception messages
2. **Review documentation**: Check README.md, SETUP.md
3. **Search stack trace**: Copy error message and search online
4. **Verify configuration**: Check application.properties
5. **Test endpoints**: Use curl or Postman to isolate issues
6. **Debug in IDE**: Set breakpoints and step through code

## Useful Commands

```bash
# View Maven version
mvn -version

# View Java version
java -version

# Check port usage (Windows)
netstat -ano | findstr :8080

# Check port usage (Linux/macOS)
lsof -i :8080

# View database
mysql -u root -p video_rental_db

# View all users
SELECT * FROM users;

# View all videos
SELECT * FROM videos;

# Clear Maven cache
mvn clean

# Build without tests
mvn clean install -DskipTests

# Run specific test
mvn test -Dtest=UserServiceTest

# View debug logs
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Ddebug"
```

## Still Having Issues?

1. Review the full error message
2. Check the implementation in PROJECT-STRUCTURE.md
3. Review the relevant source code
4. Check if the issue matches known solutions above
5. Try a clean build: `mvn clean install`
6. Restart the application
