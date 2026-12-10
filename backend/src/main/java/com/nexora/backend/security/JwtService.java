package com.nexora.backend.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

    @Service
    public class JwtService {

        @Value("${jwt.secret}")
        private String secret;

        @Value("${jwt.expiration}")
        private long expiration;

        private SecretKey getSigningKey() {
            return Keys.hmacShaKeyFor(
                    Decoders.BASE64.decode(secret)
            );
        }

        public String generateToken(String email) {

            return Jwts.builder()
                    .subject(email)
                    .issuedAt(new Date())
                    .expiration(
                            new Date(System.currentTimeMillis()
                                    + expiration)
                    )
                    .signWith(getSigningKey())
                    .compact();
        }

        public String extractEmail(String token) {

            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
        }

        public boolean isTokenValid(String token, String email) {

            try {
                return extractEmail(token).equals(email);
            } catch (Exception e) {
                return false;
            }
        }
    }

