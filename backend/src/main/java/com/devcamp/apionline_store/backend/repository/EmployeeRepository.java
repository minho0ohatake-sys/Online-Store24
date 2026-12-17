package com.devcamp.apionline_store.backend.repository;

import com.devcamp.apionline_store.backend.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
}
