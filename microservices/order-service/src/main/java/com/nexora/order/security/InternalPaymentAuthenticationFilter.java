package com.nexora.order.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

public class InternalPaymentAuthenticationFilter
        extends OncePerRequestFilter {

    private final byte[] expectedSecret;

    public InternalPaymentAuthenticationFilter(
            String secret
    ) {

        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException(
                "Internal service secret is invalid"
            );
        }

        this.expectedSecret =
            secret.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    protected boolean shouldNotFilter(
            HttpServletRequest request
    ) {

        String path = request.getServletPath();

        return !path.equals(
            "/api/internal/payments/confirm"
        );
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String suppliedSecret =
            request.getHeader("X-Internal-Service-Key");

        if (suppliedSecret == null ||
            !MessageDigest.isEqual(
                expectedSecret,
                suppliedSecret.getBytes(
                    StandardCharsets.UTF_8
                )
            )) {

            SecurityContextHolder.clearContext();

            response.sendError(
                HttpServletResponse.SC_UNAUTHORIZED
            );

            return;
        }

        var authentication =
            new UsernamePasswordAuthenticationToken(
                "payment-service",
                null,
                List.of(
                    new SimpleGrantedAuthority(
                        "ROLE_INTERNAL_PAYMENT"
                    )
                )
            );

        var context =
            SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);

        try {
            filterChain.doFilter(request, response);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
