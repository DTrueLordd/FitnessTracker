package org.example.sport_app.JWT;

import io.jsonwebtoken.Claims;
import org.example.sport_app.Enum.UserRole;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilsTest {

    private static final String SECRET = "mySuperSecretKeyThatIsAtLeast256BitsLong!";

    @Test
    void anonymousTokenUsesConfiguredExpirationInsteadOfHardcoded120Ms() {
        long oneHourMs = 3_600_000L;
        JwtUtils jwtUtils = new JwtUtils(SECRET, oneHourMs, 86_400_000L);
        UUID userId = UUID.randomUUID();

        String token = jwtUtils.generateAnonymousToken(userId);
        Claims claims = jwtUtils.validateToken(token);

        assertEquals(userId.toString(), claims.getSubject());
        assertEquals("ROLE_TEMP_USER", claims.get("role", String.class));

        long ttlMs = claims.getExpiration().getTime() - claims.getIssuedAt().getTime();
        assertTrue(ttlMs >= oneHourMs - 1_000 && ttlMs <= oneHourMs + 1_000,
                "Expected ~1h TTL, got " + ttlMs + " ms");
    }

    @Test
    void userTokenContainsUserRoleAndExpiration() {
        long oneDayMs = 86_400_000L;
        JwtUtils jwtUtils = new JwtUtils(SECRET, 3_600_000L, oneDayMs);
        UUID userId = UUID.randomUUID();

        String token = jwtUtils.generateUserToken(userId, UserRole.ROLE_USER);
        Claims claims = jwtUtils.validateToken(token);

        assertEquals(userId.toString(), claims.getSubject());
        assertEquals("ROLE_USER", claims.get("role", String.class));
        assertTrue(claims.getExpiration().after(new Date()));
    }

    @Test
    void constructorRejectsShortSecret() {
        assertThrows(IllegalArgumentException.class,
                () -> new JwtUtils("too-short", 3_600_000L, 86_400_000L));
    }
}

