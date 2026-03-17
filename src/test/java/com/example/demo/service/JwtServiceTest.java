package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class JwtServiceTest {

    @Autowired
    private JwtService jwtService;

    @Test
    void generateToken_and_extractUsername() {
        String token = jwtService.generateToken("testuser", "ROLE_STUDENT");

        assertNotNull(token);
        assertEquals("testuser", jwtService.extractUsername(token));
    }

    @Test
    void extractRole_returnsCorrectRole() {
        String token = jwtService.generateToken("testuser", "ROLE_ADMIN");

        assertEquals("ROLE_ADMIN", jwtService.extractRole(token));
    }

    @Test
    void isTokenValid_withValidToken_returnsTrue() {
        String token = jwtService.generateToken("testuser", "ROLE_STUDENT");

        assertTrue(jwtService.isTokenValid(token));
    }

    @Test
    void isTokenValid_withInvalidToken_returnsFalse() {
        assertFalse(jwtService.isTokenValid("invalid.token.here"));
    }

    @Test
    void isTokenValid_withTamperedToken_returnsFalse() {
        String token = jwtService.generateToken("testuser", "ROLE_STUDENT");
        // Tamper with the token by modifying the last character
        String tamperedToken = token.substring(0, token.length() - 1) + "X";

        assertFalse(jwtService.isTokenValid(tamperedToken));
    }

    @Test
    void generateToken_differentUsersProduceDifferentTokens() {
        String token1 = jwtService.generateToken("user1", "ROLE_STUDENT");
        String token2 = jwtService.generateToken("user2", "ROLE_STUDENT");

        assertNotEquals(token1, token2);
    }
}
