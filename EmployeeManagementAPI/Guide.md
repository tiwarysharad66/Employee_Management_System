# Complete Development & Interview Guide

## Architecture
The application uses a **Clean Layered Architecture**. The goal is separation of concerns. The Controller only handles HTTP routing. The Service handles all business rules. The Repository handles database communication.

## Spring Boot Flow & Dependency Injection
Spring Boot initializes via `@SpringBootApplication`. It scans the classpath for `@Component`, `@Service`, `@Repository`, and `@RestController` annotations.
Dependency Injection is handled via constructor injection, ensuring immutability and testability without relying on field injection (`@Autowired`).

## DTOs and Mappers
Directly exposing database Entities through REST APIs is an anti-pattern. Changes to the database schema would break API clients. We use Request and Response DTOs to encapsulate the incoming and outgoing data payloads. The `EmployeeMapper` manages the conversion manually to ensure no unexpected proxy behaviors and no hidden generated code complexity.

## Exceptions & Validations
We utilize `@RestControllerAdvice` for global exception handling. Any thrown runtime exceptions (like `EmployeeNotFoundException`) are caught here and transformed into a standardized `ErrorResponse` DTO structure. Jakarta Validation (`@Valid`) is used at the Controller layer to fail fast on malformed incoming data.

## Interview Questions & Answers

**Q: Why didn't you use field injection?**
A: Constructor injection ensures required dependencies are present at object creation time, making the class immutable and easily mockable in unit tests without reflection.

**Q: How do you handle pagination and filtering?**
A: I used Spring Data JPA's `JpaSpecificationExecutor` to build dynamic database queries programmatically based on the incoming request parameters, combining them with Spring's `Pageable` for efficient pagination at the database level.

**Q: Why use soft deletes?**
A: In an enterprise HR system, data is critical. Hard deleting records ruins historical analytics and auditing. Soft deletes simply toggle a boolean flag, preserving data integrity and foreign keys.
