package com.nexora.payment.client;

import com.nexora.payment.dto.UserIdentityResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Component
public class AuthServiceClient {

    private final RestClient restClient;

    public AuthServiceClient(
        @Value("${auth.service.url}") String authUrl
    ) {

        HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

        JdkClientHttpRequestFactory factory =
            new JdkClientHttpRequestFactory(httpClient);

        factory.setReadTimeout(Duration.ofSeconds(3));

        this.restClient = RestClient.builder()
            .baseUrl(authUrl)
            .requestFactory(factory)
            .build();
    }

    public UserIdentityResponse verifyToken(String token) {

        return restClient.get()
            .uri("/api/auth/me")
            .header(
                HttpHeaders.AUTHORIZATION,
                "Bearer " + token
            )
            .retrieve()
            .body(UserIdentityResponse.class);
    }
}
