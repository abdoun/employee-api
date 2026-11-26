package com.example.employee_api;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/** Builds tokens like the auth backend does, using the test-only secret. */
public final class JwtTestHelper {

    public static final String SECRET = "test-secret-key-with-at-least-32-bytes!!";

    private JwtTestHelper() {
    }

    public static String token() {
        return Jwts.builder()
                .claim("id", 7)
                .claim("name", "Test User")
                .claim("email", "test@example.com")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3_600_000))
                .signWith(key())
                .compact();
    }

    public static String expiredToken() {
        return Jwts.builder()
                .claim("id", 7)
                .claim("name", "Test User")
                .claim("email", "test@example.com")
                .issuedAt(new Date(System.currentTimeMillis() - 7_200_000))
                .expiration(new Date(System.currentTimeMillis() - 3_600_000))
                .signWith(key())
                .compact();
    }

    public static String bearer() {
        return "Bearer " + token();
    }

    private static SecretKey key() {
        return Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    }
}
