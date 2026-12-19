
package com.greenhaven.backend.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.greenhaven.backend.repository.OrderRepository;
import com.greenhaven.backend.repository.ProductRepository;
import com.greenhaven.backend.service.UserService;

@RestController
@RequestMapping("/api/admin/dashboard")
@CrossOrigin(origins = "http://localhost:5173")
public class AdminDashboardController {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final UserService userService;

    public AdminDashboardController(
            ProductRepository productRepository,
            OrderRepository orderRepository,
            UserService userService) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.userService = userService;
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Long>> getStatistics() {

        Map<String, Long> statistics = new HashMap<>();

        statistics.put("totalProducts", productRepository.count());
        statistics.put("totalOrders", orderRepository.count());
        statistics.put("totalCustomers", userService.getTotalCustomers());

        return ResponseEntity.ok(statistics);
    }
}
