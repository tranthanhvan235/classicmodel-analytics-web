package com.classicmodels.repository;

import com.classicmodels.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    
    List<Customer> findByCustomerNameContainingIgnoreCase(String customerName);
    
    List<Customer> findByCity(String city);
    
    List<Customer> findByCountry(String country);
    
    @Query("SELECT c FROM Customer c WHERE c.creditLimit > :minLimit ORDER BY c.creditLimit DESC")
    List<Customer> findByMinCreditLimit(@Param("minLimit") Double minLimit);
}