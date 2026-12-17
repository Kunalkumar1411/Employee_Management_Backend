package com.example.employeemanagement.repository;

import com.example.employeemanagement.entity.Employee;
import com.example.employeemanagement.entity.EmployeeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    List<Employee> findAllByStatus(EmployeeStatus status);

    List<Employee> findByNameContainingIgnoreCase(String name);

    List<Employee> findByDepartmentContainingIgnoreCase(String department);

    List<Employee> findByDepartmentIgnoreCase(String department);

    @Query("SELECT e FROM Employee e WHERE "
            + "(:name IS NOT NULL AND LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%'))) OR "
            + "(:department IS NOT NULL AND LOWER(e.department) LIKE LOWER(CONCAT('%', :department, '%'))) ")
    List<Employee> searchByNameOrDepartment(@Param("name") String name, @Param("department") String department);
}