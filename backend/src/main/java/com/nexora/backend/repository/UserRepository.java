package com.nexora.backend.repository;

import com.nexora.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * REPOSITORY for users. Spring Data JPA writes the SQL from the METHOD NAME:
 *   findByEmail   -> SELECT * FROM users WHERE email = ?
 *   existsByEmail -> is there any row with this email? (true/false)
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
