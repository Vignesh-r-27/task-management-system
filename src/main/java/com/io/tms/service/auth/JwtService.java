package com.io.tms.service.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.function.Function;

@Service
public class JwtService {

    // Our secret password used to sign the JWT.
    // Only the server knows this key.
    private static final String SECRET_KEY =
            "mysecretkeymysecretkeymysecretkeymysecretkey123456";

    // JWT cannot use a normal String as a key.
    // So we convert the String into a SecretKey object.
    private final SecretKey key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

    // Create a JWT token
    public String generateToken(String email) {

        return Jwts.builder()              // Start creating a JWT
                .subject(email)            // Store the user's email
                .issuedAt(new Date())      // Store current date & time
                .expiration(
                        new Date(System.currentTimeMillis() + 1000 * 60 * 60)
                )                          // Expire after 1 hour
                .signWith(key)             // Sign using our secret key
                .compact();                // Convert everything into a JWT String
    }

    // Read the email stored inside the token
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Check whether the token belongs to this user
    // and whether it has expired
    public boolean isTokenValid(String token, String email) {

        String username = extractUsername(token);

        return username.equals(email) && !isTokenExpired(token);
    }

    // Check whether the token has expired
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // Read the expiry date from the token
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    // Generic method to read any information stored in the JWT
    private <T> T extractClaim(String token, Function<Claims, T> resolver) {

        Claims claims = Jwts.parser()          // Start reading JWT
                .verifyWith(key)               // Verify using our secret key
                .build()                       // Build the parser
                .parseSignedClaims(token)      // Read the token
                .getPayload();                 // Get the stored information

        return resolver.apply(claims);
    }
}