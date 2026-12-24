package com.nexora.product.security;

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

public class InternalAuthenticationFilter
        extends OncePerRequestFilter {

    private final String internalSecret;

    public InternalAuthenticationFilter(String internalSecret) {

        if (internalSecret == null ||
                internalSecret.length() < 32) {

            throw new IllegalArgumentException(
                "Internal service secret must contain at least 32 characters"
            );
        }

        this.internalSecret = internalSecret;
    }

    @Override
    protected boolean shouldNotFilter(
            HttpServletRequest request) {

        String path = request.getServletPath();

        return !(path.equals("/api/internal/inventory") ||
            path.startsWith("/api/internal/inventory/"));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String suppliedSecret =
            request.getHeader("X-Internal-Service-Key");

        if (suppliedSecret == null ||
                !MessageDigest.isEqual(
                    internalSecret.getBytes(StandardCharsets.UTF_8),
                    suppliedSecret.getBytes(StandardCharsets.UTF_8)
                )) {

            SecurityContextHolder.clearContext();

            response.setStatus(
                HttpServletResponse.SC_UNAUTHORIZED
            );

            return;
        }

        var authentication =
            new UsernamePasswordAuthenticationToken(
                "internal-order-service",
                null,
                List.of(
                    new SimpleGrantedAuthority("ROLE_INTERNAL")
                )
            );

        var context =
            SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);

        filterChain.doFilter(request, response);
    }
}
