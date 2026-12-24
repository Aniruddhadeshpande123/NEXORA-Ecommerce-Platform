package com.nexora.order.client;

import com.nexora.order.dto.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Objects;

@Component
public class ProductServiceClient {

    private final RestClient restClient;
    private final String internalSecret;

    public ProductServiceClient(
        @Value("${product.service.url}") String productUrl,
        @Value("${internal.service.secret}") String internalSecret
    ) {

        if (internalSecret == null ||
            internalSecret.length() < 32) {
            throw new IllegalArgumentException(
                "Invalid internal service configuration"
            );
        }

        this.internalSecret = internalSecret;

        HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

        JdkClientHttpRequestFactory factory =
            new JdkClientHttpRequestFactory(httpClient);

        factory.setReadTimeout(Duration.ofSeconds(5));

        this.restClient = RestClient.builder()
            .baseUrl(productUrl)
            .requestFactory(factory)
            .build();
    }

    public ProductDetailsResponse getProduct(Long productId) {

        ProductDetailsResponse product = restClient.get()
            .uri("/api/products/{id}", productId)
            .retrieve()
            .body(ProductDetailsResponse.class);

        if (product == null ||
            !Objects.equals(product.id(), productId) ||
            product.name() == null ||
            product.brand() == null ||
            product.price() == null ||
            product.price().signum() <= 0 ||
            product.stock() == null ||
            product.stock() < 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Invalid product service response"
            );
        }

        return product;
    }

    public StockReservationResponse reserve(
        Long orderId,
        Long productId,
        Integer quantity
    ) {

        StockReservationResponse response = send(
            "reserve",
            new StockReservationRequest(
                orderId, productId, quantity
            )
        );

        validate(response, orderId, productId);

        if (!Objects.equals(response.quantity(), quantity) ||
            !"RESERVED".equals(response.status())) {

            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Unexpected reservation response"
            );
        }

        return response;
    }

    public StockReservationResponse confirm(
        Long orderId,
        Long productId
    ) {

        StockReservationResponse response = send(
            "confirm",
            new StockReservationActionRequest(
                orderId, productId
            )
        );

        validate(response, orderId, productId);

        if (!"CONFIRMED".equals(response.status())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Unexpected confirmation response"
            );
        }

        return response;
    }

    public StockReservationResponse release(
        Long orderId,
        Long productId
    ) {

        StockReservationResponse response = send(
            "release",
            new StockReservationActionRequest(
                orderId, productId
            )
        );

        validate(response, orderId, productId);

        if (!"RELEASED".equals(response.status())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Unexpected release response"
            );
        }

        return response;
    }

    private StockReservationResponse send(
        String action,
        Object request
    ) {

        return restClient.post()
            .uri("/api/internal/inventory/" + action)
            .header(
                "X-Internal-Service-Key",
                internalSecret
            )
            .contentType(MediaType.APPLICATION_JSON)
            .body(request)
            .retrieve()
            .body(StockReservationResponse.class);
    }

    private void validate(
        StockReservationResponse response,
        Long orderId,
        Long productId
    ) {

        if (response == null ||
            response.id() == null ||
            !Objects.equals(response.orderId(), orderId) ||
            !Objects.equals(response.productId(), productId)) {

            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Invalid inventory service response"
            );
        }
    }
}
