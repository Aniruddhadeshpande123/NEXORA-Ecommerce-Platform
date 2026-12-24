package com.nexora.payment.client;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

import org.json.JSONObject;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.GeneralSecurityException;
import java.util.HexFormat;

@Component
public class RazorpayGateway {

    private final RazorpayClient client;
    private final String keyId;
    private final String keySecret;

    public RazorpayGateway(
            @Value("${razorpay.key.id}") String keyId,
            @Value("${razorpay.key.secret}") String keySecret
    ) throws RazorpayException {

        if (!keyId.startsWith("rzp_test_")) {
            throw new IllegalStateException(
                "Only Razorpay test mode is supported"
            );
        }

        if (keySecret.isBlank()) {
            throw new IllegalStateException(
                "Razorpay secret is required"
            );
        }

        this.keyId = keyId;
        this.keySecret = keySecret;
        this.client = new RazorpayClient(keyId, keySecret);
    }

    public String getKeyId() {
        return keyId;
    }

    public String createOrder(Long orderId, long amount) {

        if (orderId == null || orderId <= 0 || amount <= 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid payment order"
            );
        }

        JSONObject request = new JSONObject();

        request.put("amount", amount);
        request.put("currency", "INR");
        request.put("receipt", "NEXORA_" + orderId);

        try {

            com.razorpay.Order order =
                client.orders.create(request);

            String providerOrderId = order.get("id");
            Number providerAmount = order.get("amount");
            String currency = order.get("currency");

            if (providerOrderId == null ||
                !providerOrderId.startsWith("order_") ||
                providerAmount == null ||
                providerAmount.longValue() != amount ||
                !"INR".equals(currency)) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid Razorpay order response"
                );
            }

            return providerOrderId;

        } catch (RazorpayException exception) {

            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Razorpay order creation failed"
            );
        }
    }

    public boolean verifySignature(
            String storedOrderId,
            String paymentId,
            String signature
    ) {

        if (storedOrderId == null ||
            paymentId == null ||
            signature == null ||
            !signature.matches("[a-fA-F0-9]{64}")) {

            return false;
        }

        try {

            String payload =
                storedOrderId + "|" + paymentId;

            Mac mac = Mac.getInstance("HmacSHA256");

            mac.init(new SecretKeySpec(
                keySecret.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"
            ));

            byte[] expected = mac.doFinal(
                payload.getBytes(StandardCharsets.UTF_8)
            );

            byte[] supplied =
                HexFormat.of().parseHex(signature);

            return MessageDigest.isEqual(
                expected,
                supplied
            );

        } catch (GeneralSecurityException exception) {

            throw new IllegalStateException(
                "Payment signature verification unavailable",
                exception
            );
        }
    }

    public void verifyCapturedPayment(
            String expectedOrderId,
            String paymentId,
            long expectedAmount
    ) {

        try {

            com.razorpay.Payment payment =
                client.payments.fetch(paymentId);

            String actualPaymentId = payment.get("id");
            String actualOrderId = payment.get("order_id");
            String status = payment.get("status");
            String currency = payment.get("currency");
            Number amount = payment.get("amount");

            if (!paymentId.equals(actualPaymentId) ||
                !expectedOrderId.equals(actualOrderId) ||
                !"captured".equals(status) ||
                !"INR".equals(currency) ||
                amount == null ||
                amount.longValue() != expectedAmount) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Payment verification failed"
                );
            }

        } catch (RazorpayException exception) {

            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Unable to retrieve Razorpay payment"
            );
        }
    }
}
