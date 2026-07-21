package com.company.employee.specification;

import com.company.employee.entity.Employee;
import com.company.employee.enums.Department;
import com.company.employee.enums.EmploymentStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class EmployeeSpecification {

    public Specification<Employee> getEmployeesByCriteria(
            String name,
            String email,
            Department department,
            EmploymentStatus status,
            BigDecimal minSalary,
            BigDecimal maxSalary,
            LocalDate joiningDate,
            String city,
            String country,
            String managerName,
            String designation,
            Boolean deleted
    ) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (deleted != null) {
                predicates.add(criteriaBuilder.equal(root.get("deleted"), deleted));
            }

            if (name != null && !name.trim().isEmpty()) {
                String namePattern = "%" + name.toLowerCase() + "%";
                Predicate firstNamePredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("firstName")), namePattern);
                Predicate lastNamePredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("lastName")), namePattern);
                predicates.add(criteriaBuilder.or(firstNamePredicate, lastNamePredicate));
            }

            if (email != null && !email.trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), "%" + email.toLowerCase() + "%"));
            }

            if (department != null) {
                predicates.add(criteriaBuilder.equal(root.get("department"), department));
            }

            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("employmentStatus"), status));
            }

            if (minSalary != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("salary"), minSalary));
            }

            if (maxSalary != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("salary"), maxSalary));
            }

            if (joiningDate != null) {
                predicates.add(criteriaBuilder.equal(root.get("joiningDate"), joiningDate));
            }

            if (city != null && !city.trim().isEmpty()) {
                predicates.add(criteriaBuilder.equal(criteriaBuilder.lower(root.get("city")), city.toLowerCase()));
            }

            if (country != null && !country.trim().isEmpty()) {
                predicates.add(criteriaBuilder.equal(criteriaBuilder.lower(root.get("country")), country.toLowerCase()));
            }

            if (managerName != null && !managerName.trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("managerName")), "%" + managerName.toLowerCase() + "%"));
            }

            if (designation != null && !designation.trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("designation")), "%" + designation.toLowerCase() + "%"));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
