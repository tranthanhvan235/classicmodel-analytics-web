package com.classicmodels.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @Column(name = "orderNumber")
    private Integer orderNumber;

    @ManyToOne
    @JoinColumn(name = "customerNumber", nullable = false)
    private Customer customer;

    @Column(name = "orderDate")
    private LocalDate orderDate;

    @Column(name = "requiredDate")
    private LocalDate requiredDate;

    @Column(name = "shippedDate")
    private LocalDate shippedDate;

    @Column(name = "status")
    private String status;

    @Column(name = "comments", columnDefinition = "LONGTEXT")
    private String comments;

    @OneToMany(mappedBy = "order")
    private List<OrderDetail> orderDetails;
}