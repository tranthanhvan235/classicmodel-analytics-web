package com.classicmodels.repository;

import com.classicmodels.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, String> {
    
    List<Product> findByProductNameContainingIgnoreCase(String productName);
    
    List<Product> findByProductLine(String productLine);
    
    @Query("SELECT p FROM Product p WHERE p.quantityInStock > 0 ORDER BY p.quantityInStock DESC")
    List<Product> findAvailableProducts();
    
    @Query("SELECT p FROM Product p WHERE p.quantityInStock < 100 ORDER BY p.quantityInStock ASC")
    List<Product> findLowStockProducts();
}