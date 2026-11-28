package com.egorkharaim.auth_api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.egorkharaim.auth_api.security.JwtService;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class JwtServiceTests {
    private final JwtService jwtService = new JwtService(
            "local-test-secret-with-more-than-32-bytes");

    @Test
    void roundTripAndRejectTampering() {
        UUID userId = UUID.randomUUID();
        String token = jwtService.createToken(userId);

        assertEquals(userId, jwtService.verify(token));
        String[] parts = token.split("\\.");
        assertThrows(IllegalArgumentException.class,
                () -> jwtService.verify(parts[0] + "." + parts[1] + ".invalid-signature"));
    }

    @Test
    void rejectsShortSigningKey() {
        assertThrows(IllegalArgumentException.class,
                () -> new JwtService("short"));
    }
}
