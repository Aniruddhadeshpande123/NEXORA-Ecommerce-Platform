package com.nexora.backend.service;

import com.nexora.backend.dto.CustomerResponse;
import com.nexora.backend.entity.Role;
import com.nexora.backend.entity.User;
import com.nexora.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AdminCustomerService {

    private final UserRepository userRepository;

    // Constructor Dependency Injection
    public AdminCustomerService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Get all registered customers
    public List<CustomerResponse> getAllCustomers() {

        return userRepository
                .findByRoleOrderByIdDesc(Role.USER)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Count registered customers
    public long getTotalCustomers() {

        return userRepository.countByRole(Role.USER);
    }

    // Search customers by name or email
    public List<CustomerResponse> searchCustomers(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return getAllCustomers();
        }

        String search = keyword.trim();

        return userRepository
                .findByRoleAndNameContainingIgnoreCaseOrRoleAndEmailContainingIgnoreCase(
                        Role.USER,
                        search,
                        Role.USER,
                        search
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Convert User entity into a safe DTO
    private CustomerResponse toResponse(User user) {

        return new CustomerResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}
