package com.example.employeemanagement.controller;

import com.example.employeemanagement.dto.EmployeeRequest;
import com.example.employeemanagement.dto.EmployeeResponse;
import com.example.employeemanagement.dto.PageResponse;
import com.example.employeemanagement.entity.EmployeeStatus;
import com.example.employeemanagement.service.EmployeeService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Optional;
import java.util.Set;

@RestController
@Validated
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/employees")
public class EmployeeController {

    private static final Set<String> SORTABLE_FIELDS = Set.of(
            "id", "name", "email", "mobileNumber", "department", "designation", "salary", "joiningDate", "status"
    );

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping
    public ResponseEntity<EmployeeResponse> create(@Valid @RequestBody EmployeeRequest request) {
        EmployeeResponse created = employeeService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public PageResponse<EmployeeResponse> findAll(@RequestParam(required = false) EmployeeStatus status,
                                                  @RequestParam(defaultValue = "0") @Min(0) int page,
                                                  @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
                                                  @RequestParam(defaultValue = "id,asc") String sort) {
        return employeeService.findAll(Optional.ofNullable(status), pageable(page, size, sort));
    }

    @GetMapping("/{id}")
    public EmployeeResponse findById(@PathVariable Long id) {
        return employeeService.findById(id);
    }

    @GetMapping("/search")
    public PageResponse<EmployeeResponse> search(@RequestParam(required = false) String name,
                                                 @RequestParam(required = false) String department,
                                                 @RequestParam(defaultValue = "0") @Min(0) int page,
                                                 @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
                                                 @RequestParam(defaultValue = "id,asc") String sort) {
        return employeeService.search(name, department, pageable(page, size, sort));
    }

    @GetMapping("/department/{department}")
    public PageResponse<EmployeeResponse> findByDepartment(@PathVariable String department,
                                                           @RequestParam(defaultValue = "0") @Min(0) int page,
                                                           @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
                                                           @RequestParam(defaultValue = "id,asc") String sort) {
        return employeeService.findByDepartment(department, pageable(page, size, sort));
    }

    @GetMapping("/status/{status}")
    public PageResponse<EmployeeResponse> findByStatus(@PathVariable EmployeeStatus status,
                                                       @RequestParam(defaultValue = "0") @Min(0) int page,
                                                       @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
                                                       @RequestParam(defaultValue = "id,asc") String sort) {
        return employeeService.findAll(Optional.of(status), pageable(page, size, sort));
    }

    @PutMapping("/{id}")
    public EmployeeResponse update(@PathVariable Long id, @Valid @RequestBody EmployeeRequest request) {
        return employeeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        employeeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Pageable pageable(int page, int size, String sort) {
        String[] parts = sort.split(",", -1);
        if (parts.length > 2 || !SORTABLE_FIELDS.contains(parts[0])) {
            throw new IllegalArgumentException("Sort must use an allowed employee field and optional asc or desc direction");
        }
        Sort.Direction direction = parts.length == 1 ? Sort.Direction.ASC : Sort.Direction.fromString(parts[1]);
        return PageRequest.of(page, size, Sort.by(direction, parts[0]));
    }
}