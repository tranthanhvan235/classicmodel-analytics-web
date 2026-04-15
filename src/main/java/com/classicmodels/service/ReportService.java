package com.classicmodels.service;

import com.classicmodels.dto.MonthlySalesDTO;
import com.classicmodels.dto.ProductSalesDTO;
import com.classicmodels.dto.SalesStatisticsDTO;
import com.classicmodels.entity.*;
import com.classicmodels.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final PaymentRepository paymentRepository;

    @Autowired
    public ReportService(OrderRepository orderRepository, 
                        CustomerRepository customerRepository,
                        ProductRepository productRepository,
                        OrderDetailRepository orderDetailRepository,
                        PaymentRepository paymentRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.orderDetailRepository = orderDetailRepository;
        this.paymentRepository = paymentRepository;
    }

    // Sales Statistics by Customer
    public List<SalesStatisticsDTO> getCustomerSalesStatistics() {
        List<Order> allOrders = orderRepository.findAll();
        
        Map<Integer, List<Order>> ordersByCustomer = allOrders.stream()
                .collect(Collectors.groupingBy(order -> order.getCustomer().getCustomerNumber()));
        
        List<SalesStatisticsDTO> stats = new ArrayList<>();
        
        for (Map.Entry<Integer, List<Order>> entry : ordersByCustomer.entrySet()) {
            Integer customerNumber = entry.getKey();
            List<Order> customerOrders = entry.getValue();
            Customer customer = customerRepository.findById(customerNumber).orElse(null);
            
            if (customer != null) {
                double totalAmount = 0;
                for (Order order : customerOrders) {
                    List<OrderDetail> details = orderDetailRepository.findByOrderNumber(order.getOrderNumber());
                    for (OrderDetail detail : details) {
                        totalAmount += detail.getPriceEach() * detail.getQuantityOrdered();
                    }
                }
                
                SalesStatisticsDTO stat = new SalesStatisticsDTO();
                stat.setCustomerName(customer.getCustomerName());
                stat.setOrderCount(customerOrders.size());
                stat.setTotalAmount(totalAmount);
                stat.setAverageOrderValue(customerOrders.isEmpty() ? 0 : totalAmount / customerOrders.size());
                
                stats.add(stat);
            }
        }
        
        return stats.stream()
                .sorted((a, b) -> Double.compare(b.getTotalAmount(), a.getTotalAmount()))
                .collect(Collectors.toList());
    }

    // Product Sales Statistics
    public List<ProductSalesDTO> getProductSalesStatistics() {
        List<OrderDetail> allDetails = orderDetailRepository.findAll();
        
        Map<String, List<OrderDetail>> detailsByProduct = allDetails.stream()
                .collect(Collectors.groupingBy(detail -> detail.getProduct().getProductCode()));
        
        List<ProductSalesDTO> stats = new ArrayList<>();
        
        for (Map.Entry<String, List<OrderDetail>> entry : detailsByProduct.entrySet()) {
            String productCode = entry.getKey();
            List<OrderDetail> productDetails = entry.getValue();
            Product product = productRepository.findById(productCode).orElse(null);
            
            if (product != null) {
                int totalQuantity = productDetails.stream()
                        .mapToInt(OrderDetail::getQuantityOrdered)
                        .sum();
                
                double totalSalesAmount = productDetails.stream()
                        .mapToDouble(detail -> detail.getPriceEach() * detail.getQuantityOrdered())
                        .sum();
                
                ProductSalesDTO stat = new ProductSalesDTO();
                stat.setProductName(product.getProductName());
                stat.setProductLine(product.getProductLine());
                stat.setTotalQuantitySold(totalQuantity);
                stat.setTotalSalesAmount(totalSalesAmount);
                
                stats.add(stat);
            }
        }
        
        return stats.stream()
                .sorted((a, b) -> Double.compare(b.getTotalSalesAmount(), a.getTotalSalesAmount()))
                .collect(Collectors.toList());
    }

    // Monthly Sales Report
    public List<MonthlySalesDTO> getMonthlySalesReport() {
        List<Order> allOrders = orderRepository.findAll();
        
        Map<YearMonth, List<Order>> ordersByMonth = allOrders.stream()
                .collect(Collectors.groupingBy(order -> 
                        YearMonth.from(order.getOrderDate())));
        
        List<MonthlySalesDTO> monthlySales = new ArrayList<>();
        
        for (Map.Entry<YearMonth, List<Order>> entry : ordersByMonth.entrySet()) {
            YearMonth month = entry.getKey();
            List<Order> monthOrders = entry.getValue();
            
            double monthlyRevenue = 0;
            for (Order order : monthOrders) {
                List<OrderDetail> details = orderDetailRepository.findByOrderNumber(order.getOrderNumber());
                for (OrderDetail detail : details) {
                    monthlyRevenue += detail.getPriceEach() * detail.getQuantityOrdered();
                }
            }
            
            MonthlySalesDTO monthData = new MonthlySalesDTO();
            monthData.setMonth(month.toString());
            monthData.setRevenue(monthlyRevenue);
            monthData.setOrderCount(monthOrders.size());
            
            monthlySales.add(monthData);
        }
        
        return monthlySales.stream()
                .sorted(Comparator.comparing(MonthlySalesDTO::getMonth))
                .collect(Collectors.toList());
    }

    // Sales by Date Range
    public double getSalesAmount(LocalDate startDate, LocalDate endDate) {
        List<Order> orders = orderRepository.findOrdersByDateRange(startDate, endDate);
        
        double totalAmount = 0;
        for (Order order : orders) {
            List<OrderDetail> details = orderDetailRepository.findByOrderNumber(order.getOrderNumber());
            for (OrderDetail detail : details) {
                totalAmount += detail.getPriceEach() * detail.getQuantityOrdered();
            }
        }
        
        return totalAmount;
    }

    // Top Customers by Sales Amount
    public List<SalesStatisticsDTO> getTopCustomers(int limit) {
        return getCustomerSalesStatistics().stream()
                .limit(limit)
                .collect(Collectors.toList());
    }

    // Top Products by Sales Amount
    public List<ProductSalesDTO> getTopProducts(int limit) {
        return getProductSalesStatistics().stream()
                .limit(limit)
                .collect(Collectors.toList());
    }
}