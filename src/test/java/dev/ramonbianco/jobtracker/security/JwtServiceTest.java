package dev.ramonbianco.jobtracker.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(
                "unit-test-secret-key-needs-to-be-long-enough-for-hmac-sha-algorithms",
                60L
        );
    }

    @Test
    void shouldGenerateTokenAndExtractEmailAndUserId() {
        String token = jwtService.generateToken("ramon@example.com", 42L);

        assertThat(token).isNotBlank();
        assertThat(jwtService.extractEmail(token)).isEqualTo("ramon@example.com");
        assertThat(jwtService.extractUserId(token)).isEqualTo(42L);
    }

    @Test
    void shouldValidateTokenForMatchingEmail() {
        String token = jwtService.generateToken("ramon@example.com", 1L);

        assertThat(jwtService.isTokenValid(token, "ramon@example.com")).isTrue();
        assertThat(jwtService.isTokenValid(token, "outro@example.com")).isFalse();
    }
}
