# API Documentation

## Swagger UI
Fully interactive documentation is accessible via the Swagger UI after starting the application:
`http://localhost:8080/swagger-ui.html`

## Core Endpoints

### 1. Create Employee
**URL**: `/api/v1/employees`
**Method**: `POST`
**Validation Rules**: First name, last name, email, phone, department, designation, salary, joining date, status are required. Salary must be positive. Joining date must not be in the future.
**Success Response**: `201 Created`
**Failure Response**: `400 Bad Request` (Validation Failed), `409 Conflict` (Duplicate Email)

### 2. Get All Employees (Paginated)
**URL**: `/api/v1/employees`
**Method**: `GET`
**Query Parameters**: `page` (default 0), `size` (default 10), `sortBy` (default createdAt), `sortDirection` (default desc)
**Success Response**: `200 OK` (PagedResponse of EmployeeSummaryResponse)

### 3. Search Employees
**URL**: `/api/v1/employees/search`
**Method**: `GET`
**Query Parameters**: `name`, `email`, `page`, `size`, `sortBy`, `sortDirection`
**Success Response**: `200 OK`

### 4. Advanced Filter
**URL**: `/api/v1/employees/filter`
**Method**: `GET`
**Query Parameters**: `department`, `status`, `minSalary`, `maxSalary`, `joiningDate`, `city`, `country`, `managerName`, `designation`
**Success Response**: `200 OK`

### 5. Soft Delete Employee
**URL**: `/api/v1/employees/{id}/soft`
**Method**: `DELETE`
**Success Response**: `204 No Content`

### 6. Restore Employee
**URL**: `/api/v1/employees/{id}/restore`
**Method**: `PATCH`
**Success Response**: `204 No Content`

## Example CURL (Create Employee)
```bash
curl -X POST http://localhost:8080/api/v1/employees \
-H "Content-Type: application/json" \
-d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@company.com",
    "phone": "+1234567890",
    "department": "ENGINEERING",
    "designation": "Software Engineer",
    "salary": 95000.00,
    "joiningDate": "2023-01-15",
    "employmentStatus": "ACTIVE",
    "city": "New York"
}'
```
