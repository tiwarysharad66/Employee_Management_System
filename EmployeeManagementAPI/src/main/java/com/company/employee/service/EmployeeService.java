package com.company.employee.service;

import com.company.employee.dto.request.CreateEmployeeRequest;
import com.company.employee.dto.request.UpdateEmployeeRequest;
import com.company.employee.dto.response.EmployeeResponse;
import com.company.employee.dto.response.EmployeeSummaryResponse;
import com.company.employee.dto.response.PagedResponse;
import com.company.employee.enums.Department;
import com.company.employee.enums.EmploymentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface EmployeeService {
    
    EmployeeResponse createEmployee(CreateEmployeeRequest request);
    
    EmployeeResponse updateEmployee(Long id, UpdateEmployeeRequest request);
    
    EmployeeResponse getEmployeeById(Long id);
    
    EmployeeResponse getEmployeeByCode(String employeeCode);
    
    void deleteEmployee(Long id);
    
    void softDeleteEmployee(Long id);
    
    void restoreEmployee(Long id);
    
    PagedResponse<EmployeeSummaryResponse> getAllEmployees(int page, int size, String sortBy, String sortDirection);
    
    PagedResponse<EmployeeSummaryResponse> searchAndFilterEmployees(
            String name, String email, Department department, EmploymentStatus status,
            BigDecimal minSalary, BigDecimal maxSalary, LocalDate joiningDate,
            String city, String country, String managerName, String designation,
            int page, int size, String sortBy, String sortDirection
    );

    List<EmployeeSummaryResponse> getEmployeesByDepartment(Department department);

    List<EmployeeSummaryResponse> getEmployeesByStatus(EmploymentStatus status);

    List<EmployeeSummaryResponse> getEmployeesBySalaryRange(BigDecimal minSalary, BigDecimal maxSalary);

    List<EmployeeSummaryResponse> getEmployeesByManager(String managerName);

    Map<Department, Long> getDepartmentWiseEmployeeCount();

    Map<String, BigDecimal> getSalaryAnalytics();
}
