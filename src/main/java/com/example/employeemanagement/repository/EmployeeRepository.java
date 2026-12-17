package com.example.employeemanagement.repository;

import com.example.employeemanagement.entity.Employee;
import com.example.employeemanagement.entity.EmployeeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    Page<Employee> findAllByStatus(EmployeeStatus status, Pageable pageable);

    Page<Employee> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Employee> findByDepartmentContainingIgnoreCase(String department, Pageable pageable);

    Page<Employee> findByDepartmentIgnoreCase(String department, Pageable pageable);

    @Query("SELECT e FROM Employee e WHERE "
            + "(:name IS NOT NULL AND LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%'))) OR "
            + "(:department IS NOT NULL AND LOWER(e.department) LIKE LOWER(CONCAT('%', :department, '%'))) ")
    Page<Employee> searchByNameOrDepartment(@Param("name") String name, @Param("department") String department,
                                            Pageable pageable);
}