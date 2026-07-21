# Employee Management System REST API

## Project Overview
This is a production-ready Employee Management System REST API built using Spring Boot and Clean Architecture principles. The API allows for standard CRUD operations, soft deletion, and advanced searching, filtering, and pagination of employee records. 

## Architecture
The project strictly follows Clean Layered Architecture:
- **Client** -> **Controller** -> **Service** -> **Repository** -> **Database**

## Folder Structure
```
src/main/java/com/company/employee/
├── advice           # Global Exception Handling
├── config           # Application Configurations (Swagger, JPA Auditing)
├── constants        # Constants used across the app
├── controller       # REST API Endpoints
├── dto              # Data Transfer Objects (Requests/Responses)
├── entity           # JPA Entities
├── enums            # Enumerations
├── exception        # Custom Exceptions
├── mapper           # DTO to Entity and Entity to DTO mapping
├── pagination       # Pagination utilities
├── repository       # Data Access Layer
├── security         # Future Authentication Preparation
├── service          # Business Logic
└── specification    # Dynamic JPA Queries
```

## Tech Stack
- Java 21
- Spring Boot 3.3.x
- Spring Web
- Spring Data JPA
- MySQL
- Jakarta Validation
- Lombok
- Springdoc OpenAPI (Swagger)
- Docker

## Installation & Running

### Local Environment
1. Ensure Java 21 and MySQL are installed.
2. Update MySQL credentials in `src/main/resources/application-dev.yml`.
3. Run the application:
   ```bash
   ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
   ```

### Docker Environment
1. Ensure Docker and Docker Compose are installed.
2. Run the application via Docker Compose:
   ```bash
   docker-compose up --build -d
   ```

## API Overview
Swagger UI is available at:
`http://localhost:8080/swagger-ui.html`

OpenAPI specs:
`http://localhost:8080/v3/api-docs`

## Future Improvements
- Implement JWT Authentication inside the `security` package.
- Introduce Redis Caching for frequent department queries.
- Add Apache Kafka for async notifications on employee creation.
