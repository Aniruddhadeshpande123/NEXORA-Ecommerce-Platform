package com.nexora.product.security;

import com.nexora.product.dto.UserIdentityResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class AuthServiceClient {

    private final RestClient restClient;

    public AuthServiceClient(
            @Value("${auth.service.url}") String authServiceUrl
    ) {

        var requestFactory =
                new SimpleClientHttpRequestFactory();

        requestFactory.setConnectTimeout(2000);
        requestFactory.setReadTimeout(3000);

        this.restClient = RestClient.builder()
                .baseUrl(authServiceUrl)
                .requestFactory(requestFactory)
                .build();
    }

    public UserIdentityResponse verifyToken(String token) {

        return restClient.get()
                .uri("/api/auth/me")
                .headers(headers ->
                    headers.setBearerAuth(token)
                )
                .retrieve()
                .body(UserIdentityResponse.class);
    }
}
