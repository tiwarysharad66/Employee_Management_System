# Request Execution Pipeline

## System Flow
The following explains the complete execution flow from start to finish when an API request is received.

### 1. Application Startup (`EmployeeApplication.java`)
- The main method runs `SpringApplication.run()`.
- Spring Boot loads configurations from `application.yml`.
- Beans are instantiated and wired into the application context based on `@Component`, `@Service`, `@Repository`, and `@Configuration` annotations.
- The `AuditConfig` activates JPA Auditing to automatically inject timestamps into the `createdAt` and `updatedAt` entity fields.

### 2. Client Request (HTTP)
- The client sends a JSON payload to the exposed endpoint, e.g., `POST /api/v1/employees`.

### 3. Controller Layer (`EmployeeController`)
- Intercepts the HTTP request.
- `@Valid` triggers Jakarta validation on the `CreateEmployeeRequest` DTO.
- If validation fails, `MethodArgumentNotValidException` is thrown and intercepted by the `GlobalExceptionHandler`, which formats a standardized error response.
- If valid, the DTO is passed to the `EmployeeService`.

### 4. Service Layer (`EmployeeServiceImpl`)
- Business rules are applied. It checks if the email already exists using the `EmployeeRepository`.
- If a duplicate exists, a `DuplicateEmployeeException` is thrown.
- A unique `employeeCode` is generated.
- The service delegates to `EmployeeMapper` to transform the Request DTO into an `Employee` entity.

### 5. Data Access Layer (`EmployeeRepository`)
- The Service calls `employeeRepository.save(employee)`.
- Spring Data JPA proxies the call to Hibernate.
- Hibernate translates the Entity into an SQL `INSERT` statement.

### 6. Database (MySQL)
- The SQL statement is executed against the MySQL `employees` table.
- The database persists the record and returns the auto-generated ID.

### 7. Response Flow
- The Service receives the saved `Employee` entity.
- The `EmployeeMapper` transforms the Entity into an `EmployeeResponse` DTO to prevent exposing database internals (like the `deleted` flag or other internal variables).
- The Controller returns a `ResponseEntity` with the JSON payload and HTTP 201 Created status.
