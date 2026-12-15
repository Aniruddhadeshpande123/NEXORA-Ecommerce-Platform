
package com.nexora.backend.repository;

import com.nexora.backend.entity.User;
import com.nexora.backend.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Existing authentication methods
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // Retrieve all customers by role
    List<User> findByRoleOrderByIdDesc(Role role);

    // Count customers by role
    long countByRole(Role role);

    // Search customers by name or email
    List<User> findByRoleAndNameContainingIgnoreCaseOrRoleAndEmailContainingIgnoreCase(
            Role firstRole,
            String name,
            Role secondRole,
            String email
    );
}
