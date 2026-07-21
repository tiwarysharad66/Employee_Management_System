package com.company.employee.controller;

import com.company.employee.constants.AppConstants;
import com.company.employee.dto.request.CreateEmployeeRequest;
import com.company.employee.dto.request.UpdateEmployeeRequest;
import com.company.employee.dto.response.EmployeeResponse;
import com.company.employee.dto.response.EmployeeSummaryResponse;
import com.company.employee.dto.response.PagedResponse;
import com.company.employee.enums.Department;
import com.company.employee.enums.EmploymentStatus;
import com.company.employee.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/employees")
@Tag(name = "Employee Management", description = "APIs for managing employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping
    @Operation(summary = "Create a new employee", description = "Creates a new employee and returns the created employee data")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Employee created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "409", description = "Employee already exists")
    })
    public ResponseEntity<EmployeeResponse> createEmployee(@Valid @RequestBody CreateEmployeeRequest request) {
        EmployeeResponse response = employeeService.createEmployee(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Get all employees", description = "Retrieves a paginated list of all active employees")
    public ResponseEntity<PagedResponse<EmployeeSummaryResponse>> getAllEmployees(
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_DIRECTION) String sortDirection) {
        PagedResponse<EmployeeSummaryResponse> response = employeeService.getAllEmployees(page, size, sortBy, sortDirection);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get employee by ID", description = "Retrieves an employee by their unique ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Employee retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Employee not found")
    })
    public ResponseEntity<EmployeeResponse> getEmployeeById(
            @Parameter(description = "Employee ID") @PathVariable Long id) {
        EmployeeResponse response = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/code/{employeeCode}")
    @Operation(summary = "Get employee by Code", description = "Retrieves an employee by their unique employee code")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Employee retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Employee not found")
    })
    public ResponseEntity<EmployeeResponse> getEmployeeByCode(
            @Parameter(description = "Employee Code") @PathVariable String employeeCode) {
        EmployeeResponse response = employeeService.getEmployeeByCode(employeeCode);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update employee", description = "Updates an existing employee's data")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Employee updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "Employee not found"),
            @ApiResponse(responseCode = "409", description = "Conflict, email already exists")
    })
    public ResponseEntity<EmployeeResponse> updateEmployee(
            @Parameter(description = "Employee ID") @PathVariable Long id,
            @Valid @RequestBody UpdateEmployeeRequest request) {
        EmployeeResponse response = employeeService.updateEmployee(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete employee (Hard)", description = "Permanently deletes an employee from the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Employee deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Employee not found")
    })
    public ResponseEntity<Void> deleteEmployee(
            @Parameter(description = "Employee ID") @PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/soft")
    @Operation(summary = "Soft delete employee", description = "Marks an employee as deleted without removing them from the database")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Employee soft deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Employee not found")
    })
    public ResponseEntity<Void> softDeleteEmployee(
            @Parameter(description = "Employee ID") @PathVariable Long id) {
        employeeService.softDeleteEmployee(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/restore")
    @Operation(summary = "Restore employee", description = "Restores a previously soft-deleted employee")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Employee restored successfully"),
            @ApiResponse(responseCode = "404", description = "Employee not found")
    })
    public ResponseEntity<Void> restoreEmployee(
            @Parameter(description = "Employee ID") @PathVariable Long id) {
        employeeService.restoreEmployee(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @Operation(summary = "Search employees", description = "Search employees by name or email with pagination")
    public ResponseEntity<PagedResponse<EmployeeSummaryResponse>> searchEmployees(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_DIRECTION) String sortDirection) {
        PagedResponse<EmployeeSummaryResponse> response = employeeService.searchAndFilterEmployees(
                name, email, null, null, null, null, null, null, null, null, null, page, size, sortBy, sortDirection);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/filter")
    @Operation(summary = "Filter employees", description = "Filter employees based on multiple criteria with pagination")
    public ResponseEntity<PagedResponse<EmployeeSummaryResponse>> filterEmployees(
            @RequestParam(required = false) Department department,
            @RequestParam(required = false) EmploymentStatus status,
            @RequestParam(required = false) BigDecimal minSalary,
            @RequestParam(required = false) BigDecimal maxSalary,
            @RequestParam(required = false) LocalDate joiningDate,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String managerName,
            @RequestParam(required = false) String designation,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_DIRECTION) String sortDirection) {
        PagedResponse<EmployeeSummaryResponse> response = employeeService.searchAndFilterEmployees(
                null, null, department, status, minSalary, maxSalary, joiningDate, 
                city, country, managerName, designation, page, size, sortBy, sortDirection);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/department/{department}")
    @Operation(summary = "Get employees by department", description = "Retrieves a list of employees belonging to a specific department")
    public ResponseEntity<List<EmployeeSummaryResponse>> getEmployeesByDepartment(
            @Parameter(description = "Department name") @PathVariable Department department) {
        List<EmployeeSummaryResponse> response = employeeService.getEmployeesByDepartment(department);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get employees by status", description = "Retrieves a list of employees based on their employment status")
    public ResponseEntity<List<EmployeeSummaryResponse>> getEmployeesByStatus(
            @Parameter(description = "Employment status") @PathVariable EmploymentStatus status) {
        List<EmployeeSummaryResponse> response = employeeService.getEmployeesByStatus(status);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/salary-range")
    @Operation(summary = "Get employees by salary range", description = "Retrieves a list of employees within a specific salary range")
    public ResponseEntity<List<EmployeeSummaryResponse>> getEmployeesBySalaryRange(
            @RequestParam BigDecimal minSalary,
            @RequestParam BigDecimal maxSalary) {
        List<EmployeeSummaryResponse> response = employeeService.getEmployeesBySalaryRange(minSalary, maxSalary);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/manager/{managerName}")
    @Operation(summary = "Get employees by manager", description = "Retrieves a list of employees reporting to a specific manager")
    public ResponseEntity<List<EmployeeSummaryResponse>> getEmployeesByManager(
            @Parameter(description = "Manager's name") @PathVariable String managerName) {
        List<EmployeeSummaryResponse> response = employeeService.getEmployeesByManager(managerName);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/analytics/departments")
    @Operation(summary = "Get department statistics", description = "Retrieves the count of employees in each department")
    public ResponseEntity<Map<Department, Long>> getDepartmentWiseEmployeeCount() {
        Map<Department, Long> response = employeeService.getDepartmentWiseEmployeeCount();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/analytics/salary")
    @Operation(summary = "Get salary analytics", description = "Retrieves min, max, and average salary across the organization")
    public ResponseEntity<Map<String, BigDecimal>> getSalaryAnalytics() {
        Map<String, BigDecimal> response = employeeService.getSalaryAnalytics();
        return ResponseEntity.ok(response);
    }
}
