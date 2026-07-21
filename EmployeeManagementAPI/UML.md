# UML Diagrams

## Class Diagram

```mermaid
classDiagram
    class Employee {
        +Long id
        +String employeeCode
        +String firstName
        +String lastName
        +String email
        +Department department
        +BigDecimal salary
    }

    class EmployeeController {
        +createEmployee()
        +getEmployeeById()
        +searchEmployees()
    }

    class EmployeeService {
        <<interface>>
        +createEmployee()
        +getEmployeeById()
    }

    class EmployeeServiceImpl {
        +createEmployee()
        +getEmployeeById()
    }

    class EmployeeRepository {
        <<interface>>
        +findByEmail()
    }

    EmployeeController --> EmployeeService
    EmployeeServiceImpl ..|> EmployeeService
    EmployeeServiceImpl --> EmployeeRepository
    EmployeeServiceImpl --> Employee
```

## Request Flow Diagram

```mermaid
sequenceDiagram
    participant Client
    participant Controller
    participant Service
    participant Repository
    participant Database

    Client->>Controller: POST /api/v1/employees (JSON)
    Controller->>Service: createEmployee(RequestDTO)
    Service->>Repository: existsByEmail()
    Repository-->>Service: false
    Service->>Repository: save(Entity)
    Repository->>Database: INSERT SQL
    Database-->>Repository: Saved Entity
    Repository-->>Service: Saved Entity
    Service-->>Controller: ResponseDTO
    Controller-->>Client: 201 Created (JSON)
```
