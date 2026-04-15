package com.classicmodels.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SalesStatisticsDTO {
    private String customerName;
    private Integer orderCount;
    private Double totalAmount;
    private Double averageOrderValue;
}
