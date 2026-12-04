package com.campustech.hub.security;

import com.campustech.hub.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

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

    // Generates a signed JWT token using the user's email and role.
    public String generateToken(User user) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationMs);

        // Builds and signs the JWT with the user information.
        return Jwts.builder() 	// Starts building the JWT.
                .subject(user.getEmail()) // Uses the email as the user identifier.
                .claim("role", user.getRole().name())  	// Adds the user's role to the token.
                .issuedAt(now)  // Sets the token creation date.
                .expiration(expiryDate) 	// Sets the token expiration date.
                .signWith(getSigningKey()) // Signs the token using the secret key.
                .compact();// Returns the JWT as a String.
    }

    // Verifies the JWT and extracts all its claims.
    private Claims extractAllClaims(String token) {
        // Uses the signing key to validate the token and read its payload.
        return Jwts.parser().
                verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Extracts the user's email from the JWT.
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    // Checks if the token is valid and belongs to the user.
    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            // Extracts the email from the token.
            String username = extractUsername(token);

            // Checks if the token email matches the user's email.
            return userDetails.getUsername().equals(username);

        } catch (JwtException | IllegalArgumentException e) {
            // Returns false if the token is invalid or expired.
            return false;
        }
    }
}
