package com.nexora.payment.client;

import com.nexora.payment.dto.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Set;

@Component
public class OrderPaymentClient {

    private final RestClient restClient;
    private final String secret;

    public OrderPaymentClient(
            @Value("${order.service.url}") String baseUrl,
            @Value("${internal.service.secret}") String secret
    ) {

        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException(
                "Invalid internal service secret"
            );
        }

        this.secret = secret;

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

    public void confirmPayment(PaymentResponse payment) {

        PaymentConfirmationRequest request =
            new PaymentConfirmationRequest(
                payment.orderId(),
                payment.userId(),
                payment.amount(),
                payment.currency(),
                payment.razorpayPaymentId()
            );

        OrderDetailsResponse order = restClient.post()
            .uri("/api/internal/payments/confirm")
            .header("X-Internal-Service-Key", secret)
            .contentType(MediaType.APPLICATION_JSON)
            .body(request)
            .retrieve()
            .onStatus(
                status -> status.is3xxRedirection(),
                (req, res) -> {
                    throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Unexpected Order Service response"
                    );
                }
            )
            .body(OrderDetailsResponse.class);

        if (order == null ||
            !payment.orderId().equals(order.id()) ||
            !payment.userId().equals(order.userId()) ||
            !"RAZORPAY".equals(order.paymentMethod()) ||
            !"PAID".equals(order.paymentStatus()) ||
            order.totalAmount() == null ||
            payment.amount().compareTo(order.totalAmount()) != 0 ||
            order.status() == null ||
            !Set.of(
                "CONFIRMED",
                "PROCESSING",
                "SHIPPED",
                "DELIVERED"
            ).contains(order.status())) {

            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Invalid order confirmation response"
            );
        }
    }
}
