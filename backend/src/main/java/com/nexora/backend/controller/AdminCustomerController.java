package com.nexora.backend.controller;


import com.nexora.backend.dto.CustomerResponse;
import com.nexora.backend.service.AdminCustomerService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/customers")
public class AdminCustomerController {

    private final AdminCustomerService customerService;

    // Constructor Dependency Injection
    public AdminCustomerController(
            AdminCustomerService customerService) {

        this.customerService = customerService;
    }

    // Get all registered customers
    @GetMapping
    public List<CustomerResponse> getAllCustomers() {

        return customerService.getAllCustomers();
    }

    // Get total customer count
    @GetMapping("/count")
    public Map<String, Long> getTotalCustomers() {

        return Map.of(
                "totalCustomers",
                customerService.getTotalCustomers()
        );
    }

    // Search customers by name or email
    @GetMapping("/search")
    public List<CustomerResponse> searchCustomers(
            @RequestParam String keyword) {

        return customerService.searchCustomers(keyword);
    }
}
