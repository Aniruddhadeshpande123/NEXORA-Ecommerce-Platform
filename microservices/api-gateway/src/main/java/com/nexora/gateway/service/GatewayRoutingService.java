package com.nexora.gateway.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.Set;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GatewayRoutingService {

    private static final int MAX_BODY_SIZE = 1024 * 1024;

    private static final Set<String> ALLOWED_METHODS =
            Set.of("GET", "POST", "PUT", "DELETE", "PATCH");

    private final HttpClient httpClient;

    private final String authUrl;
    private final String productUrl;
    private final String orderUrl;
    private final String paymentUrl;

    public GatewayRoutingService(
            HttpClient httpClient,
            @Value("${gateway.auth.url}") String authUrl,
            @Value("${gateway.product.url}") String productUrl,
            @Value("${gateway.order.url}") String orderUrl,
            @Value("${gateway.payment.url}") String paymentUrl) {

        this.httpClient = httpClient;
        this.authUrl = validateBaseUrl(authUrl);
        this.productUrl = validateBaseUrl(productUrl);
        this.orderUrl = validateBaseUrl(orderUrl);
        this.paymentUrl = validateBaseUrl(paymentUrl);
    }

    private String validateBaseUrl(String value) {

        URI uri = URI.create(value);

        if (!Set.of("http", "https").contains(uri.getScheme())
                || uri.getHost() == null
                || uri.getUserInfo() != null
                || uri.getQuery() != null
                || uri.getFragment() != null
                || !(uri.getPath().isEmpty()
                     || uri.getPath().equals("/"))) {

            throw new IllegalArgumentException(
                    "Invalid service base URL"
            );
        }

        return value.endsWith("/")
                ? value.substring(0, value.length() - 1)
                : value;
    }

    private boolean matches(String path, String prefix) {

        return path.equals(prefix)
                || path.startsWith(prefix + "/");
    }

    private String resolveService(String path) {

        if (matches(path, "/api/auth")
                || matches(path, "/api/admin/customers")) {
            return authUrl;
        }

        if (matches(path, "/api/products")
                || matches(path, "/api/categories")) {
            return productUrl;
        }

        if (matches(path, "/api/orders")
                || matches(path, "/api/admin/orders")) {
            return orderUrl;
        }

        if (matches(path, "/api/payments")
                || matches(path, "/api/admin/payments")) {
            return paymentUrl;
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "API route not found"
        );
    }

    private void validatePath(String path) {

        if (!path.matches("/[A-Za-z0-9_/-]+")
                || path.contains("//")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid API path"
            );
        }
    }

    private void copyHeader(
            HttpServletRequest request,
            HttpRequest.Builder builder,
            String headerName) {

        String value = request.getHeader(headerName);

        if (value != null && !value.isBlank()) {
            builder.header(headerName, value);
        }
    }

    public ResponseEntity<byte[]> forward(
            HttpServletRequest request) {

        String path = request.getRequestURI();
        String method = request.getMethod();

        validatePath(path);

        if (!ALLOWED_METHODS.contains(method)) {
            throw new ResponseStatusException(
                    HttpStatus.METHOD_NOT_ALLOWED
            );
        }

        String serviceUrl = resolveService(path);

        String query = request.getQueryString();

        String destination = serviceUrl + path
                + (query == null ? "" : "?" + query);

        try {

            URI uri = URI.create(destination);

            if (uri.getFragment() != null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST
                );
            }

            byte[] body = request.getInputStream()
                    .readNBytes(MAX_BODY_SIZE + 1);

            if (body.length > MAX_BODY_SIZE) {
                throw new ResponseStatusException(
                        HttpStatus.PAYLOAD_TOO_LARGE
                );
            }

            HttpRequest.BodyPublisher publisher =
                    body.length == 0
                            ? HttpRequest.BodyPublishers.noBody()
                            : HttpRequest.BodyPublishers.ofByteArray(body);

            HttpRequest.Builder builder =
                    HttpRequest.newBuilder(uri)
                            .timeout(Duration.ofSeconds(60))
                            .method(method, publisher);

            copyHeader(request, builder, "Authorization");
            copyHeader(request, builder, "Content-Type");
            copyHeader(request, builder, "Accept");

            HttpResponse<byte[]> response = httpClient.send(
                    builder.build(),
                    HttpResponse.BodyHandlers.ofByteArray()
            );

            if (response.statusCode() >= 300
                    && response.statusCode() < 400
                    && response.statusCode() != 304) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY
                );
            }

            HttpHeaders responseHeaders = new HttpHeaders();

            for (String header : Set.of(
                    "Content-Type",
                    "Cache-Control",
                    "WWW-Authenticate",
                    "ETag")) {

                response.headers().allValues(header)
                        .forEach(value ->
                                responseHeaders.add(header, value));
            }

            return ResponseEntity
                    .status(response.statusCode())
                    .headers(responseHeaders)
                    .body(response.body());

        } catch (HttpTimeoutException ex) {

            throw new ResponseStatusException(
                    HttpStatus.GATEWAY_TIMEOUT,
                    "Service response timed out"
            );

        } catch (InterruptedException ex) {

            Thread.currentThread().interrupt();

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE
            );

        } catch (IOException ex) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Downstream service unavailable"
            );

        } catch (IllegalArgumentException ex) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid gateway request"
            );
        }
    }
}
