package org.example.sport_app.JWT;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.example.sport_app.Enum.UserRole;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtUtils {
    private final SecretKey key;
    private final long anonymousExpiration;
    private final long userExpiration;

    public JwtUtils(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.anonymous-expiration:3600000}") long anonymousExpiration,
            @Value("${app.jwt.user-expiration:86400000}") long userExpiration) {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalArgumentException("app.jwt.secret must be at least 32 bytes for HS256");
        }
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.anonymousExpiration = anonymousExpiration;
        this.userExpiration = userExpiration;
    }

    public String generateAnonymousToken(UUID userId) {
        return Jwts.builder()
                .subject(userId.toString())
                .claim("role", "ROLE_TEMP_USER")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + anonymousExpiration))
                .signWith(key)
                .compact();
    }

    public String generateUserToken(UUID userId, UserRole role) {
        return Jwts.builder()
                .subject(userId.toString())
                .claim("role", role.name())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + userExpiration))
                .signWith(key)
                .compact();
    }

    public Claims validateToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

}
