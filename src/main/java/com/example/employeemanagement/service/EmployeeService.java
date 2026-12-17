package com.example.employeemanagement.service;

import com.example.employeemanagement.dto.EmployeeRequest;
import com.example.employeemanagement.dto.EmployeeResponse;
import com.example.employeemanagement.dto.PageResponse;
import com.example.employeemanagement.entity.Employee;
import com.example.employeemanagement.entity.EmployeeStatus;
import com.example.employeemanagement.exception.DuplicateEmailException;
import com.example.employeemanagement.exception.EmployeeNotFoundException;
import com.example.employeemanagement.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

@Service
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public EmployeeResponse create(EmployeeRequest request) {
        String email = normalizeEmail(request.email());
        if (employeeRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmailException(email);
        }

        Employee employee = new Employee(
                request.name().trim(),
                email,
                normalizeMobileNumber(request.mobileNumber()),
                request.department().trim(),
                request.designation().trim(),
                request.salary(),
                request.joiningDate(),
                request.status()
        );
        return EmployeeResponse.from(employeeRepository.save(employee));
    }

    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> findAll(Optional<EmployeeStatus> status, Pageable pageable) {
        Page<Employee> employees = status.map(value -> employeeRepository.findAllByStatus(value, pageable))
                .orElseGet(() -> employeeRepository.findAll(pageable));
        return toPageResponse(employees);
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) {
        return EmployeeResponse.from(getEmployee(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> search(String name, String department, Pageable pageable) {
        String normalizedName = normalizeSearchTerm(name);
        String normalizedDepartment = normalizeSearchTerm(department);
        if (normalizedName == null && normalizedDepartment == null) {
            throw new IllegalArgumentException("At least one of name or department must be provided");
        }

        Page<Employee> employees;
        if (normalizedName != null && normalizedDepartment != null) {
            employees = employeeRepository.searchByNameOrDepartment(normalizedName, normalizedDepartment, pageable);
        } else if (normalizedName != null) {
            employees = employeeRepository.findByNameContainingIgnoreCase(normalizedName, pageable);
        } else {
            employees = employeeRepository.findByDepartmentContainingIgnoreCase(normalizedDepartment, pageable);
        }
        return toPageResponse(employees);
    }

    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> findByDepartment(String department, Pageable pageable) {
        return toPageResponse(employeeRepository.findByDepartmentIgnoreCase(department.trim(), pageable));
    }

    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = getEmployee(id);
        String email = normalizeEmail(request.email());
        if (employeeRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateEmailException(email);
        }

        employee.setName(request.name().trim());
        employee.setEmail(email);
        employee.setMobileNumber(normalizeMobileNumber(request.mobileNumber()));
        employee.setDepartment(request.department().trim());
        employee.setDesignation(request.designation().trim());
        employee.setSalary(request.salary());
        employee.setJoiningDate(request.joiningDate());
        employee.setStatus(request.status());
        return EmployeeResponse.from(employeeRepository.save(employee));
    }

    public void delete(Long id) {
        Employee employee = getEmployee(id);
        employeeRepository.delete(employee);
    }

    private Employee getEmployee(Long id) {
        return employeeRepository.findById(id).orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeMobileNumber(String mobileNumber) {
        return mobileNumber.replaceAll("[\\s().-]", "");
    }

    private String normalizeSearchTerm(String term) {
        return term == null || term.isBlank() ? null : term.trim();
    }

    private PageResponse<EmployeeResponse> toPageResponse(Page<Employee> employees) {
        return PageResponse.from(employees.map(EmployeeResponse::from));
    }
}