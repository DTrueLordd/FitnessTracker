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
            @Value("${app.jwt.secret:mySuperSecretKeyThatIsAtLeast256BitsLong!}") String secret,
            @Value("120") long anonymousExpiration,
            @Value("${app.jwt.user-expiration:86400000}") long userExpiration) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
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
