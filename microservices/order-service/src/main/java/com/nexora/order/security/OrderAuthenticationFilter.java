package com.nexora.order.security;

import com.nexora.order.client.AuthServiceClient;
import com.nexora.order.dto.UserIdentityResponse;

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

public class OrderAuthenticationFilter
        extends OncePerRequestFilter {

    private final AuthServiceClient authServiceClient;

    public OrderAuthenticationFilter(
        AuthServiceClient authServiceClient
    ) {
        this.authServiceClient = authServiceClient;
    }

    @Override
    protected boolean shouldNotFilter(
        HttpServletRequest request
    ) {

        String path = request.getServletPath();

        return !(
            path.equals("/api/orders") ||
            path.startsWith("/api/orders/") ||
            path.equals("/api/admin/orders") ||
            path.startsWith("/api/admin/orders/")
        );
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

            response.sendError(401, "Authentication required");
            return;
        }

        try {

            UserIdentityResponse user =
                authServiceClient.verifyToken(
                    header.substring(7)
                );

            if (user == null ||
                user.id() == null ||
                user.id() <= 0 ||
                user.email() == null ||
                user.email().isBlank() ||
                !("USER".equals(user.role()) ||
                  "ADMIN".equals(user.role()))) {

                response.sendError(
                    503,
                    "Invalid authentication service response"
                );
                return;
            }

            var authentication =
                new UsernamePasswordAuthenticationToken(
                    user,
                    null,
                    List.of(
                        new SimpleGrantedAuthority(
                            "ROLE_" + user.role()
                        )
                    )
                );

            var context =
                SecurityContextHolder.createEmptyContext();

            context.setAuthentication(authentication);

            SecurityContextHolder.setContext(context);

        } catch (RestClientResponseException ex) {

            SecurityContextHolder.clearContext();

            int status = ex.getStatusCode().value();

            response.sendError(
                status == 401 || status == 403 ? 401 : 503
            );

            return;

        } catch (RestClientException ex) {

            SecurityContextHolder.clearContext();

            response.sendError(
                503,
                "Authentication service unavailable"
            );

            return;
        }

        filterChain.doFilter(request, response);
    }
}
