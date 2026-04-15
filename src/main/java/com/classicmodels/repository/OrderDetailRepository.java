package com.classicmodels.repository;

import com.classicmodels.entity.OrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {
    
    @Query("SELECT od FROM OrderDetail od WHERE od.order.orderNumber = :orderNumber")
    List<OrderDetail> findByOrderNumber(@Param("orderNumber") Integer orderNumber);
    
    @Query("SELECT od FROM OrderDetail od WHERE od.product.productCode = :productCode")
    List<OrderDetail> findByProductCode(@Param("productCode") String productCode);
}