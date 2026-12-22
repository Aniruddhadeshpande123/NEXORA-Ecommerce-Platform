package com.nexora.payment.config;

import com.nexora.payment.client.AuthServiceClient;
import com.nexora.payment.security.PaymentAuthenticationFilter;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthServiceClient authServiceClient
    ) throws Exception {

        PaymentAuthenticationFilter filter =
            new PaymentAuthenticationFilter(
                authServiceClient
            );

        http
            .csrf(AbstractHttpConfigurer::disable)

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth

                .dispatcherTypeMatchers(
                    DispatcherType.ERROR
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/actuator/health"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/admin/payments",
                    "/api/admin/payments/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    "/api/payments",
                    "/api/payments/**"
                ).hasRole("USER")

                .anyRequest().denyAll()
            )

            .exceptionHandling(ex -> ex

                .authenticationEntryPoint(
                    (request, response, error) ->
                        response.sendError(401)
                )

                .accessDeniedHandler(
                    (request, response, error) ->
                        response.sendError(403)
                )
            )

            .httpBasic(AbstractHttpConfigurer::disable)

            .formLogin(AbstractHttpConfigurer::disable)

            .addFilterBefore(
                filter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
