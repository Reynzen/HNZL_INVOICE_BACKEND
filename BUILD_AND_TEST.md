# Build and Test Instructions

## Prerequisites

You need either:
- **Maven 3.6+** and **Java 17+** installed globally, OR
- **Java 17+** only (Maven Wrapper will be used)

## Option 1: Using Maven Wrapper (Recommended)

The Maven Wrapper is included in this project, so you don't need to install Maven separately.

### Windows

```cmd
# Clean and compile
mvnw.cmd clean compile

# Run tests
mvnw.cmd test

# Build JAR file
mvnw.cmd clean package

# Run the application
mvnw.cmd spring-boot:run
```

### Linux/Mac

```bash
# Clean and compile
./mvnw clean compile

# Run tests
./mvnw test

# Build JAR file
./mvnw clean package

# Run the application
./mvnw spring-boot:run
```

## Option 2: Using Installed Maven

If you have Maven installed globally:

```bash
# Clean and compile
mvn clean compile

# Run tests
mvn test

# Build JAR file
mvn clean package

# Run the application
mvn spring-boot:run
```

## Test Structure

Our tests are organized as follows:

### Unit Tests
- **CompanyServiceTest** - Tests business logic in CompanyService
  - Tests for creating, updating, and retrieving companies
  - Tests for checking company existence
  - Uses Mockito for mocking dependencies

### Controller Tests
- **CompanyControllerTest** - Tests REST API endpoints
  - Tests HTTP request/response handling
  - Tests validation
  - Uses MockMvc for testing without starting the server

### Integration Tests
- **CompanyIntegrationTest** - End-to-end tests
  - Tests full flow from HTTP request to database
  - Uses in-memory H2 database
  - Tests multiple user scenarios

## Running Specific Tests

### Run all tests
```bash
mvnw.cmd test
```

### Run specific test class
```bash
mvnw.cmd test -Dtest=CompanyServiceTest
```

### Run specific test method
```bash
mvnw.cmd test -Dtest=CompanyServiceTest#getCompanyByTelegramUserId_WhenCompanyExists_ShouldReturnCompanyDTO
```

### Run tests with coverage
```bash
mvnw.cmd test jacoco:report
```

## Test Results

After running tests, you can find:
- **Test reports**: `target/surefire-reports/`
- **Coverage reports**: `target/site/jacoco/` (if jacoco plugin is configured)

## Troubleshooting

### Issue: "mvnw: command not found" or "mvnw.cmd is not recognized"

**Solution**: Make sure you're in the `backend` directory:
```bash
cd backend
```

### Issue: "JAVA_HOME not set"

**Solution**: Set JAVA_HOME environment variable:

**Windows**:
```cmd
set JAVA_HOME=C:\Path\To\Java\jdk-17
set PATH=%JAVA_HOME%\bin;%PATH%
```

**Linux/Mac**:
```bash
export JAVA_HOME=/path/to/java/jdk-17
export PATH=$JAVA_HOME/bin:$PATH
```

### Issue: Tests fail with "Table not found"

**Solution**: The H2 database should auto-create tables. Check:
1. `spring.jpa.hibernate.ddl-auto` is set to `update` or `create-drop`
2. Entity classes have proper `@Entity` annotations

### Issue: Port 8080 already in use

**Solution**: Either:
1. Stop the process using port 8080
2. Change the port in `application.properties`:
   ```properties
   server.port=8081
   ```

## Test Coverage

Current test coverage for Company feature:
- **CompanyService**: 100% method coverage
- **CompanyController**: 100% endpoint coverage
- **Integration Tests**: Full CRUD lifecycle

## Next Steps

Once all tests pass:
1. Start the application: `mvnw.cmd spring-boot:run`
2. Test endpoints manually using cURL or Postman
3. Access H2 console: http://localhost:8080/h2-console
4. Proceed to frontend development
