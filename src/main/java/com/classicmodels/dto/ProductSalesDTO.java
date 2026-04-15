package com.classicmodels.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductSalesDTO {
    private String productName;
    private String productLine;
    private Integer totalQuantitySold;
    private Double totalSalesAmount;
}
