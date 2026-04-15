package com.classicmodels.controller;

import com.classicmodels.dto.MonthlySalesDTO;
import com.classicmodels.dto.ProductSalesDTO;
import com.classicmodels.dto.SalesStatisticsDTO;
import com.classicmodels.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@Tag(name = "Reports", description = "API for generating sales reports and statistics")
public class ReportController {

    private final ReportService reportService;

    @Autowired
    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/customer-statistics")
    @Operation(summary = "Get sales statistics by customer")
    public ResponseEntity<List<SalesStatisticsDTO>> getCustomerStatistics() {
        return ResponseEntity.ok(reportService.getCustomerSalesStatistics());
    }

    @GetMapping("/product-statistics")
    @Operation(summary = "Get sales statistics by product")
    public ResponseEntity<List<ProductSalesDTO>> getProductStatistics() {
        return ResponseEntity.ok(reportService.getProductSalesStatistics());
    }

    @GetMapping("/monthly-sales")
    @Operation(summary = "Get monthly sales report")
    public ResponseEntity<List<MonthlySalesDTO>> getMonthlySalesReport() {
        return ResponseEntity.ok(reportService.getMonthlySalesReport());
    }

    @GetMapping("/sales-amount")
    @Operation(summary = "Get sales amount for a date range")
    public ResponseEntity<Double> getSalesAmount(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(reportService.getSalesAmount(startDate, endDate));
    }

    @GetMapping("/top-customers")
    @Operation(summary = "Get top customers by sales amount")
    public ResponseEntity<List<SalesStatisticsDTO>> getTopCustomers(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(reportService.getTopCustomers(limit));
    }

    @GetMapping("/top-products")
    @Operation(summary = "Get top products by sales amount")
    public ResponseEntity<List<ProductSalesDTO>> getTopProducts(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(reportService.getTopProducts(limit));
    }
}