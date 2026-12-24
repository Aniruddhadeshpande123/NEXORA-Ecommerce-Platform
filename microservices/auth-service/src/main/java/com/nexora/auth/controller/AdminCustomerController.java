package com.nexora.auth.controller;

import com.nexora.auth.entity.Role;
import com.nexora.auth.entity.User;
import com.nexora.auth.repository.UserRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/customers")
public class AdminCustomerController {

    private final UserRepository repository;

    public AdminCustomerController(UserRepository repository) {
        this.repository = repository;
    }

    public record CustomerResponse(
        Long id,
        String name,
        String email,
        String role
    ) {}

    private CustomerResponse toResponse(User user) {
        return new CustomerResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getRole().name()
        );
    }

    @GetMapping
    public List<CustomerResponse> getCustomers() {
        return repository.findByRoleOrderByIdDesc(Role.USER)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @GetMapping("/count")
    public Map<String, Long> getCustomerCount() {
        return Map.of(
            "totalCustomers",
            repository.countByRole(Role.USER)
        );
    }

    @GetMapping("/search")
    public ResponseEntity<List<CustomerResponse>> search(
        @RequestParam String keyword
    ) {
        String value = keyword.trim();

        if (value.length() > 150) {
            return ResponseEntity.badRequest().build();
        }

        if (value.isEmpty()) {
            return ResponseEntity.ok(getCustomers());
        }

        var customers = repository
            .findByRoleAndNameContainingIgnoreCaseOrRoleAndEmailContainingIgnoreCase(
                Role.USER,
                value,
                Role.USER,
                value
            )
            .stream()
            .map(this::toResponse)
            .toList();

        return ResponseEntity.ok(customers);
    }
}
