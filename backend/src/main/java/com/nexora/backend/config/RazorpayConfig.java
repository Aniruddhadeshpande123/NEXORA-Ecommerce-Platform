package com.nexora.backend.config;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RazorpayConfig {

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    @Bean
    public RazorpayClient razorpayClient()
            throws RazorpayException {

        if (!keyId.startsWith("rzp_test_")
                || keySecret.isBlank()) {

            throw new IllegalStateException(
                    "Valid Razorpay test credentials are required"
            );
        }

        return new RazorpayClient(keyId, keySecret);
    }
}