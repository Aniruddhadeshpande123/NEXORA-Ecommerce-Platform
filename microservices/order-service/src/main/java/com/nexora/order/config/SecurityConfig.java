package com.nexora.order.config;

import com.nexora.order.client.AuthServiceClient;
import com.nexora.order.security.OrderAuthenticationFilter;
import com.nexora.order.security.InternalPaymentAuthenticationFilter;

import jakarta.servlet.DispatcherType;

import org.springframework.beans.factory.annotation.Value;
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
        @Value("${internal.service.secret}") String secret
    ) throws Exception {

        OrderAuthenticationFilter filter =
            new OrderAuthenticationFilter(authServiceClient);

        InternalPaymentAuthenticationFilter paymentFilter =
            new InternalPaymentAuthenticationFilter(secret);

        http
            .csrf(csrf -> csrf.disable())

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
                    HttpMethod.POST,
                    "/api/internal/payments/confirm"
                ).hasRole("INTERNAL_PAYMENT")

                .requestMatchers(
                    "/api/admin/orders",
                    "/api/admin/orders/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    "/api/orders",
                    "/api/orders/**"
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

            .httpBasic(basic -> basic.disable())

            .formLogin(form -> form.disable())

            .addFilterBefore(
                filter,
                UsernamePasswordAuthenticationFilter.class
            )

            .addFilterBefore(
                paymentFilter,
                OrderAuthenticationFilter.class
            );

        return http.build();
    }
}
