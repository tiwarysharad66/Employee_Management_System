package com.company.employee.dto.response;

import com.company.employee.enums.Department;
import com.company.employee.enums.EmploymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeSummaryResponse {
    private Long id;
    private String employeeCode;
    private String firstName;
    private String lastName;
    private String email;
    private Department department;
    private String designation;
    private EmploymentStatus employmentStatus;
}
