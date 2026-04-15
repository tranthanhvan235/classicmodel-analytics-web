package com.classicmodels.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "customerNumber", nullable = false)
    private Customer customer;

    @Column(name = "checkNumber")
    private String checkNumber;

    @Column(name = "paymentDate")
    private LocalDate paymentDate;

    @Column(name = "amount")
    private Double amount;
}