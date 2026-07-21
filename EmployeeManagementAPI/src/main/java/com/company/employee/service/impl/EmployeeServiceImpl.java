package com.company.employee.service.impl;

import com.company.employee.dto.request.CreateEmployeeRequest;
import com.company.employee.dto.request.UpdateEmployeeRequest;
import com.company.employee.dto.response.EmployeeResponse;
import com.company.employee.dto.response.EmployeeSummaryResponse;
import com.company.employee.dto.response.PagedResponse;
import com.company.employee.entity.Employee;
import com.company.employee.enums.Department;
import com.company.employee.enums.EmploymentStatus;
import com.company.employee.exception.DuplicateEmployeeException;
import com.company.employee.exception.EmployeeNotFoundException;
import com.company.employee.mapper.EmployeeMapper;
import com.company.employee.pagination.PaginationUtils;
import com.company.employee.repository.EmployeeRepository;
import com.company.employee.service.EmployeeService;
import com.company.employee.specification.EmployeeSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;
    private final PaginationUtils paginationUtils;
    private final EmployeeSpecification employeeSpecification;

    public EmployeeServiceImpl(
            EmployeeRepository employeeRepository,
            EmployeeMapper employeeMapper,
            PaginationUtils paginationUtils,
            EmployeeSpecification employeeSpecification
    ) {
        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
        this.paginationUtils = paginationUtils;
        this.employeeSpecification = employeeSpecification;
    }

    @Override
    @Transactional
    public EmployeeResponse createEmployee(CreateEmployeeRequest request) {
        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmployeeException("Employee with email " + request.getEmail() + " already exists.");
        }

        String generatedCode = generateEmployeeCode();
        while (employeeRepository.existsByEmployeeCode(generatedCode)) {
            generatedCode = generateEmployeeCode();
        }

        Employee employee = employeeMapper.toEntity(request, generatedCode);
        Employee savedEmployee = employeeRepository.save(employee);
        
        return employeeMapper.toResponse(savedEmployee);
    }

    @Override
    @Transactional
    public EmployeeResponse updateEmployee(Long id, UpdateEmployeeRequest request) {
        Employee employee = getEmployeeEntityById(id);

        if (request.getEmail() != null && !request.getEmail().equals(employee.getEmail()) 
                && employeeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmployeeException("Employee with email " + request.getEmail() + " already exists.");
        }

        employeeMapper.updateEntityFromRequest(request, employee);
        Employee updatedEmployee = employeeRepository.save(employee);
        
        return employeeMapper.toResponse(updatedEmployee);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {
        Employee employee = getEmployeeEntityById(id);
        return employeeMapper.toResponse(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeByCode(String employeeCode) {
        Employee employee = employeeRepository.findByEmployeeCode(employeeCode)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with code: " + employeeCode));
        return employeeMapper.toResponse(employee);
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {
        Employee employee = getEmployeeEntityById(id);
        employeeRepository.delete(employee);
    }

    @Override
    @Transactional
    public void softDeleteEmployee(Long id) {
        Employee employee = getEmployeeEntityById(id);
        employee.setDeleted(true);
        employeeRepository.save(employee);
    }

    @Override
    @Transactional
    public void restoreEmployee(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with ID: " + id));
        employee.setDeleted(false);
        employeeRepository.save(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<EmployeeSummaryResponse> getAllEmployees(int page, int size, String sortBy, String sortDirection) {
        Pageable pageable = paginationUtils.createPageable(page, size, sortBy, sortDirection);
        Page<Employee> employeePage = employeeRepository.findAll(pageable);
        return createPagedResponse(employeePage);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<EmployeeSummaryResponse> searchAndFilterEmployees(
            String name, String email, Department department, EmploymentStatus status,
            BigDecimal minSalary, BigDecimal maxSalary, LocalDate joiningDate,
            String city, String country, String managerName, String designation,
            int page, int size, String sortBy, String sortDirection
    ) {
        Pageable pageable = paginationUtils.createPageable(page, size, sortBy, sortDirection);
        Specification<Employee> spec = employeeSpecification.getEmployeesByCriteria(
                name, email, department, status, minSalary, maxSalary, joiningDate, 
                city, country, managerName, designation, false
        );
        
        Page<Employee> employeePage = employeeRepository.findAll(spec, pageable);
        return createPagedResponse(employeePage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeSummaryResponse> getEmployeesByDepartment(Department department) {
        Specification<Employee> spec = employeeSpecification.getEmployeesByCriteria(
                null, null, department, null, null, null, null, null, null, null, null, false
        );
        return employeeRepository.findAll(spec).stream()
                .map(employeeMapper::toSummaryResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeSummaryResponse> getEmployeesByStatus(EmploymentStatus status) {
        Specification<Employee> spec = employeeSpecification.getEmployeesByCriteria(
                null, null, null, status, null, null, null, null, null, null, null, false
        );
        return employeeRepository.findAll(spec).stream()
                .map(employeeMapper::toSummaryResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeSummaryResponse> getEmployeesBySalaryRange(BigDecimal minSalary, BigDecimal maxSalary) {
        Specification<Employee> spec = employeeSpecification.getEmployeesByCriteria(
                null, null, null, null, minSalary, maxSalary, null, null, null, null, null, false
        );
        return employeeRepository.findAll(spec).stream()
                .map(employeeMapper::toSummaryResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeSummaryResponse> getEmployeesByManager(String managerName) {
        Specification<Employee> spec = employeeSpecification.getEmployeesByCriteria(
                null, null, null, null, null, null, null, null, null, managerName, null, false
        );
        return employeeRepository.findAll(spec).stream()
                .map(employeeMapper::toSummaryResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Department, Long> getDepartmentWiseEmployeeCount() {
        Specification<Employee> spec = employeeSpecification.getEmployeesByCriteria(
                null, null, null, null, null, null, null, null, null, null, null, false
        );
        List<Employee> allEmployees = employeeRepository.findAll(spec);
        return allEmployees.stream()
                .collect(Collectors.groupingBy(Employee::getDepartment, Collectors.counting()));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, BigDecimal> getSalaryAnalytics() {
        Specification<Employee> spec = employeeSpecification.getEmployeesByCriteria(
                null, null, null, null, null, null, null, null, null, null, null, false
        );
        List<Employee> allEmployees = employeeRepository.findAll(spec);
        
        if (allEmployees.isEmpty()) {
            return Map.of(
                    "min", BigDecimal.ZERO,
                    "max", BigDecimal.ZERO,
                    "average", BigDecimal.ZERO
            );
        }
        
        BigDecimal min = allEmployees.stream().map(Employee::getSalary).min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal max = allEmployees.stream().map(Employee::getSalary).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        
        BigDecimal sum = allEmployees.stream().map(Employee::getSalary).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal avg = sum.divide(BigDecimal.valueOf(allEmployees.size()), 2, RoundingMode.HALF_UP);
        
        return Map.of(
                "min", min,
                "max", max,
                "average", avg
        );
    }

    private Employee getEmployeeEntityById(Long id) {
        return employeeRepository.findById(id)
                .filter(emp -> !emp.isDeleted())
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with ID: " + id));
    }

    private String generateEmployeeCode() {
        return "EMP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private PagedResponse<EmployeeSummaryResponse> createPagedResponse(Page<Employee> employeePage) {
        List<EmployeeSummaryResponse> content = employeePage.getContent().stream()
                .map(employeeMapper::toSummaryResponse)
                .collect(Collectors.toList());

        return PagedResponse.<EmployeeSummaryResponse>builder()
                .content(content)
                .pageNumber(employeePage.getNumber())
                .pageSize(employeePage.getSize())
                .totalElements(employeePage.getTotalElements())
                .totalPages(employeePage.getTotalPages())
                .last(employeePage.isLast())
                .build();
    }
}
