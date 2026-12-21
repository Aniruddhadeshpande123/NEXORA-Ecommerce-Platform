package com.nexora.product.security;

import com.nexora.product.dto.UserIdentityResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.http.HttpClient;
import java.time.Duration;

@Component
public class AuthServiceClient {

    private final RestClient restClient;

    public AuthServiceClient(
            @Value("${auth.service.url}") String authServiceUrl) {

        var httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

        var requestFactory =
            new JdkClientHttpRequestFactory(httpClient);

        requestFactory.setReadTimeout(Duration.ofSeconds(3));

        this.restClient = RestClient.builder()
            .baseUrl(authServiceUrl)
            .requestFactory(requestFactory)
            .build();
    }

    public UserIdentityResponse verifyToken(String token) {

        return restClient.get()
            .uri("/api/auth/me")
            .headers(headers -> headers.setBearerAuth(token))
            .retrieve()
            .onStatus(
                status -> !status.is2xxSuccessful()
                    && !status.is4xxClientError()
                    && !status.is5xxServerError(),
                (request, response) -> {
                    throw new RestClientException(
                        "Unexpected authentication response"
                    );
                }
            )
            .body(UserIdentityResponse.class);
    }
}
