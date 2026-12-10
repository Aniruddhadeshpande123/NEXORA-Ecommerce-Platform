package com.nexora.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Creates ONE password encoder that the whole app shares.
 * @Bean = "Spring, please create this object and hand it to any class that asks".
 * BCrypt adds a random "salt" every time, so two people with the same
 * password get different hashes.
 */
@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
