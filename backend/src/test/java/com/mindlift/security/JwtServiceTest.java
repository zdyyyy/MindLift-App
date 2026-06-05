package com.mindlift.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mindlift.config.MindliftProperties;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    @Test
    void generatesAndValidatesToken() {
        MindliftProperties properties = new MindliftProperties();
        properties.getJwt().setSecret("test-jwt-secret-must-be-at-least-32-characters-long");
        properties.getJwt().setExpirationMs(3_600_000L);

        JwtService jwtService = new JwtService(properties);
        String token = jwtService.generateToken("demo");

        assertTrue(jwtService.isValid(token));
        assertEquals("demo", jwtService.extractUsername(token));
    }
}
