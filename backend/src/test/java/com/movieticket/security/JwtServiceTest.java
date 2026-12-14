package com.movieticket.security;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {
    private static final String SECRET = "a-local-test-secret-that-is-long-enough-123456";

    @Test
    void issuedTokenContainsTheAccountEmail() {
        JwtService jwtService = new JwtService(SECRET, 60_000);

        assertEquals("viewer@example.com", jwtService.subject(jwtService.issue("viewer@example.com")));
    }

    @Test
    void rejectsTokenSignedWithAnotherSecret() {
        JwtService issuer = new JwtService(SECRET, 60_000);
        JwtService verifier = new JwtService("a-different-test-secret-that-is-long-enough-98765", 60_000);

        assertThrows(JwtException.class, () -> verifier.subject(issuer.issue("viewer@example.com")));
    }
}
