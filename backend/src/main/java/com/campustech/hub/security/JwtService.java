package com.campustech.hub.security;

import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

// Generates and validates JWT tokens.
@Service
public class JwtService {

    private final String secret;
    private final long expirationMs;

    // Loads the JWT secret key and expiration time. // Uses @Value to load the JWT secret and expiration time from application.properties.
    public JwtService(@Value("${app.jwt.expiration-ms}") long expirationMs, @Value("${app.jwt.secret}") String secret) {
        this.expirationMs = expirationMs;
        this.secret = secret;
    }

    // Creates the secret key used to sign and verify JWT tokens.
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret); // Decodes the Base64 secret into a byte array.
        return Keys.hmacShaKeyFor(keyBytes); // Creates and returns the signing key using the decoded bytes.
    }
}
