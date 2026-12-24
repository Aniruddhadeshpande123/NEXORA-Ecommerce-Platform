package com.nexora.product.config;

import com.nexora.product.security.AuthServiceClient;
import com.nexora.product.security.InternalAuthenticationFilter;
import org.springframework.beans.factory.annotation.Value;
import com.nexora.product.security.ProductAuthenticationFilter;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthServiceClient authServiceClient,
            @Value("${internal.service.secret}") String internalSecret
    ) throws Exception {

        var authenticationFilter =
                new ProductAuthenticationFilter(
                        authServiceClient
                );

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/internal/inventory/reserve",
                    "/api/internal/inventory/confirm",
                    "/api/internal/inventory/release"
                ).hasRole("INTERNAL")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/products",
                    "/api/products/**",
                    "/api/categories",
                    "/actuator/health"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/products"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/products/*"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/products/*"
                ).hasRole("ADMIN")

                .anyRequest().denyAll()
            )

            .exceptionHandling(errors -> errors

                .authenticationEntryPoint(
                    (request, response, exception) ->
                        response.setStatus(401)
                )

                .accessDeniedHandler(
                    (request, response, exception) ->
                        response.setStatus(403)
                )
            )

            .httpBasic(basic -> basic.disable())

            .formLogin(form -> form.disable())

            .addFilterBefore(
                new InternalAuthenticationFilter(internalSecret),
                UsernamePasswordAuthenticationFilter.class
            )

            .addFilterBefore(
                authenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
