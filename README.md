Accounts Receivable Management System

A production-grade Accounts Receivable Management System built with Spring Boot. It manages customers, invoices, and payments, supporting robust business rules, validation, and API documentation.

## Tech Stack
- Java 21
- Spring Boot 3.x
- Spring Data JPA (Hibernate)
- MySQL
- Gradle
- Lombok
- Swagger (SpringDoc OpenAPI)
- JUnit 5 & Mockito

## Features
- Customer, Invoice, and Payment management
- Business rule enforcement (overdue, partial/full payment, etc.)
- Centralized exception handling
- Scheduled job for overdue invoices
- API documentation with Swagger UI
- Unit tests for service layer

## Setup Instructions
1. **Clone the repository:**
   ```
   git clone <your-repo-url>
   cd ar
   ```
2. **Configure the database:**
   - Create a MySQL database (e.g., `ar_db`).
   - Update `src/main/resources/application.properties` with your DB credentials.
3. **Build the project:**
   ```
   ./gradlew build
   ```
   or on Windows:
   ```
   gradlew.bat build
   ```
4. **Run the application:**
   ```
   ./gradlew bootRun
   ```
   or
   ```
   gradlew.bat bootRun
   ```
   The app will start on [http://localhost:8080](http://localhost:8080)

## API Documentation
- Access Swagger UI at: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- Explore and test all endpoints interactively.

## Running Tests
Run all unit tests with:
```
./gradlew test
```
or
```
gradlew.bat test
```

## Project Structure
- `src/main/java/com/amex/ar/` — Main source code
  - `entity/` — JPA entities
  - `dto/` — Data Transfer Objects
  - `repository/` — Spring Data repositories
  - `service/` — Service interfaces and implementations
  - `controller/` — REST controllers
  - `exception/` — Custom exceptions & global handler
  - `config/` — Configuration (Swagger, etc.)
  - `enums/` — Enum types
  - `scheduler/` — Scheduled jobs
- `src/test/java/com/amex/ar/` — Unit tests
- `src/main/resources/` — Application properties

## Contributing & Support
- Pull requests welcome!
- For issues or questions, please open an issue or contact the maintainer.

---
© 2026 American Express. All rights reserved.
