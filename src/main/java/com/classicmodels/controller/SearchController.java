package com.classicmodels.controller;

import com.classicmodels.entity.Customer;
import com.classicmodels.entity.Order;
import com.classicmodels.entity.Product;
import com.classicmodels.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/search")
@Tag(name = "Search", description = "API for searching customers, products, and orders")
public class SearchController {

    private final SearchService searchService;

    @Autowired
    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    // Customer Search
    @GetMapping("/customers/by-name")
    @Operation(summary = "Search customers by name")
    public ResponseEntity<List<Customer>> searchCustomerByName(
            @RequestParam String customerName) {
        return ResponseEntity.ok(searchService.searchCustomerByName(customerName));
    }

    @GetMapping("/customers/by-city")
    @Operation(summary = "Search customers by city")
    public ResponseEntity<List<Customer>> searchCustomerByCity(
            @RequestParam String city) {
        return ResponseEntity.ok(searchService.searchCustomerByCity(city));
    }

    @GetMapping("/customers/by-country")
    @Operation(summary = "Search customers by country")
    public ResponseEntity<List<Customer>> searchCustomerByCountry(
            @RequestParam String country) {
        return ResponseEntity.ok(searchService.searchCustomerByCountry(country));
    }

    // Product Search
    @GetMapping("/products/by-name")
    @Operation(summary = "Search products by name")
    public ResponseEntity<List<Product>> searchProductByName(
            @RequestParam String productName) {
        return ResponseEntity.ok(searchService.searchProductByName(productName));
    }

    @GetMapping("/products/by-line")
    @Operation(summary = "Search products by product line")
    public ResponseEntity<List<Product>> searchProductByLine(
            @RequestParam String productLine) {
        return ResponseEntity.ok(searchService.searchProductByLine(productLine));
    }

    @GetMapping("/products/available")
    @Operation(summary = "Get available products (in stock)")
    public ResponseEntity<List<Product>> getAvailableProducts() {
        return ResponseEntity.ok(searchService.getAvailableProducts());
    }

    @GetMapping("/products/low-stock")
    @Operation(summary = "Get low stock products")
    public ResponseEntity<List<Product>> getLowStockProducts() {
        return ResponseEntity.ok(searchService.getLowStockProducts());
    }

    // Order Search
    @GetMapping("/orders/by-customer")
    @Operation(summary = "Search orders by customer number")
    public ResponseEntity<List<Order>> searchOrdersByCustomer(
            @RequestParam Integer customerNumber) {
        return ResponseEntity.ok(searchService.searchOrdersByCustomer(customerNumber));
    }

    @GetMapping("/orders/by-status")
    @Operation(summary = "Search orders by status")
    public ResponseEntity<List<Order>> searchOrdersByStatus(
            @RequestParam String status) {
        return ResponseEntity.ok(searchService.searchOrdersByStatus(status));
    }

    @GetMapping("/orders/by-date-range")
    @Operation(summary = "Search orders by date range")
    public ResponseEntity<List<Order>> searchOrdersByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(searchService.searchOrdersByDateRange(startDate, endDate));
    }
}
