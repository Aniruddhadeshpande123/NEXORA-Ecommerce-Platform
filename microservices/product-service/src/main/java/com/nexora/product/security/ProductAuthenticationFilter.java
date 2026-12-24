package com.nexora.product.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class ProductAuthenticationFilter
        extends OncePerRequestFilter {

    private final AuthServiceClient authServiceClient;

    public ProductAuthenticationFilter(
            AuthServiceClient authServiceClient
    ) {
        this.authServiceClient = authServiceClient;
    }

    @Override
    protected boolean shouldNotFilter(
            HttpServletRequest request
    ) {
        String method = request.getMethod();
        String path = request.getServletPath();

        boolean productPath =
                path.equals("/api/products") ||
                path.startsWith("/api/products/");

        boolean writeMethod =
                method.equals("POST") ||
                method.equals("PUT") ||
                method.equals("DELETE");

        return !(productPath && writeMethod);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header == null ||
                !header.startsWith("Bearer ") ||
                header.substring(7).isBlank()) {

            response.setStatus(401);
            return;
        }

        String token = header.substring(7);

        try {

            var user = authServiceClient.verifyToken(token);

            if (user == null ||
                    user.id() == null ||
                    user.email() == null ||
                    user.email().isBlank() ||
                    !("USER".equals(user.role()) ||
                      "ADMIN".equals(user.role()))) {

                response.setStatus(503);
                return;
            }

            var authorities = List.of(
                    new SimpleGrantedAuthority(
                            "ROLE_" + user.role()
                    )
            );

            var authentication =
                    new UsernamePasswordAuthenticationToken(
                            user.email(),
                            null,
                            authorities
                    );

            var context =
                    SecurityContextHolder.createEmptyContext();

            context.setAuthentication(authentication);

            SecurityContextHolder.setContext(context);

        } catch (RestClientResponseException ex) {

            SecurityContextHolder.clearContext();

            int status = ex.getStatusCode().value();

            response.setStatus(
                    status == 401 || status == 403
                            ? 401 : 503
            );

            return;

        } catch (RestClientException ex) {

            SecurityContextHolder.clearContext();

            response.setStatus(503);

            return;
        }

        filterChain.doFilter(request, response);
    }
}
