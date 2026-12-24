package com.nexora.payment.client;

import com.nexora.payment.dto.OrderDetailsResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.math.BigDecimal;

@Component
public class OrderServiceClient {

    private final RestClient restClient;

    public OrderServiceClient(
            @Value("${order.service.url}") String baseUrl
    ) {

        HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

        JdkClientHttpRequestFactory factory =
            new JdkClientHttpRequestFactory(httpClient);

        factory.setReadTimeout(Duration.ofSeconds(5));

        this.restClient = RestClient.builder()
            .baseUrl(baseUrl)
            .requestFactory(factory)
            .build();
    }

    public OrderDetailsResponse getCustomerOrder(
            Long orderId,
            Long userId,
            String token
    ) {

        OrderDetailsResponse order = restClient.get()
            .uri("/api/orders/{id}", orderId)
            .headers(headers -> headers.setBearerAuth(token))
            .retrieve()
            .onStatus(
                status -> status.is3xxRedirection(),
                (request, response) -> {
                    throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Unexpected Order Service response"
                    );
                }
            )
            .body(OrderDetailsResponse.class);

        if (order == null ||
            !orderId.equals(order.id())) {

            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Invalid Order Service response"
            );
        }

        if (!userId.equals(order.userId())) {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Order not found"
            );
        }

        if (order.totalAmount() == null ||
            order.totalAmount().compareTo(BigDecimal.ZERO) <= 0) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Invalid order amount"
            );
        }

        return order;
    }

    public void validatePaymentEligibility(
            OrderDetailsResponse order
    ) {

        if (!"RAZORPAY".equals(order.paymentMethod())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Order does not support online payment"
            );
        }

        if (!"PENDING".equals(order.status()) ||
            !"PENDING".equals(order.paymentStatus())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Order is not eligible for payment"
            );
        }
    }
}
