# Invoice Generator Backend

Spring Boot backend for the Invoice Generator Telegram Mini App.

## Prerequisites

- Java 17 or higher
- Maven 3.6+

## Getting Started

### 1. Configure Application

Update `src/main/resources/application.properties` with your settings:

```properties
# Mail Configuration (for Gmail)
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password

# Telegram Bot Token
telegram.bot.token=your-bot-token

# CORS (add your frontend URL)
cors.allowed-origins=http://localhost:5173
```

### 2. Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The API will be available at: `http://localhost:8080`

### 3. Access H2 Database Console

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:file:./data/invoicedb`
- Username: `sa`
- Password: (leave empty)

## API Endpoints

### Company Management

#### Get Company Details
```
GET /api/company
Headers: X-Telegram-User-Id: {userId}
```

#### Create/Update Company
```
POST /api/company
Headers: X-Telegram-User-Id: {userId}
Body: {
  "companyName": "My Company",
  "address": "123 Main St",
  "city": "New York",
  "state": "NY",
  "zipCode": "10001",
  "country": "USA",
  "email": "company@example.com",
  "phone": "+1234567890",
  "taxId": "12-3456789",
  "registrationNumber": "REG123",
  "invoicePrefix": "INV"
}
```

#### Check if Company Exists
```
GET /api/company/exists
Headers: X-Telegram-User-Id: {userId}
```

## Testing with cURL

### Create a Company
```bash
curl -X POST http://localhost:8080/api/company \
  -H "Content-Type: application/json" \
  -H "X-Telegram-User-Id: 123456789" \
  -d '{
    "companyName": "Test Company",
    "address": "123 Test Street",
    "city": "Test City",
    "email": "test@company.com",
    "invoicePrefix": "TST"
  }'
```

### Get Company Details
```bash
curl -X GET http://localhost:8080/api/company \
  -H "X-Telegram-User-Id: 123456789"
```

## Database Schema

The application uses H2 database in file mode. Data is persisted in `./data/invoicedb.mv.db`.

## Technologies Used

- Spring Boot 3.2.1
- Spring Data JPA
- H2 Database (development)
- MapStruct (object mapping)
- Lombok
- Bean Validation

## Next Steps

1. Test the company endpoints
2. Set up the frontend
3. Implement invoice management
4. Add PDF generation
5. Add email functionality
