package com.classicmodels.service;

import com.classicmodels.entity.Customer;
import com.classicmodels.entity.Order;
import com.classicmodels.entity.Product;
import com.classicmodels.repository.CustomerRepository;
import com.classicmodels.repository.OrderRepository;
import com.classicmodels.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class SearchService {

    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    @Autowired
    public SearchService(CustomerRepository customerRepository,
                        ProductRepository productRepository,
                        OrderRepository orderRepository) {
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    // Search customers by name
    public List<Customer> searchCustomerByName(String customerName) {
        return customerRepository.findByCustomerNameContainingIgnoreCase(customerName);
    }

    // Search customers by city
    public List<Customer> searchCustomerByCity(String city) {
        return customerRepository.findByCity(city);
    }

    // Search customers by country
    public List<Customer> searchCustomerByCountry(String country) {
        return customerRepository.findByCountry(country);
    }

    // Search products by name
    public List<Product> searchProductByName(String productName) {
        return productRepository.findByProductNameContainingIgnoreCase(productName);
    }

    // Search products by product line
    public List<Product> searchProductByLine(String productLine) {
        return productRepository.findByProductLine(productLine);
    }

    // Get available products (stock > 0)
    public List<Product> getAvailableProducts() {
        return productRepository.findAvailableProducts();
    }

    // Get low stock products (stock < 100)
    public List<Product> getLowStockProducts() {
        return productRepository.findLowStockProducts();
    }

    // Search orders by customer number
    public List<Order> searchOrdersByCustomer(Integer customerNumber) {
        return orderRepository.findByCustomerNumber(customerNumber);
    }

    // Search orders by status
    public List<Order> searchOrdersByStatus(String status) {
        return orderRepository.findByStatus(status);
    }

    // Search orders by date range
    public List<Order> searchOrdersByDateRange(LocalDate startDate, LocalDate endDate) {
        return orderRepository.findOrdersByDateRange(startDate, endDate);
    }
}
