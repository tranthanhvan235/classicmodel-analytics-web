package com.classicmodels.repository;

import com.classicmodels.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
    
    @Query("SELECT e FROM Employee e WHERE e.office.officeCode = :officeCode")
    List<Employee> findByOfficeCode(@Param("officeCode") String officeCode);
    
    List<Employee> findByJobTitle(String jobTitle);
}