package br.com.fiap.Goals.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.*;

@DisplayName("JwtUtil Unit Tests")
class JwtUtilTest {

    private JwtUtil jwtUtil;
    private String testEmail = "test@example.com";
    private String testRole = "USER";

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        // Configurar secret e expiration usando reflection
        ReflectionTestUtils.setField(jwtUtil, "secret", "mySecretKeyForJwtTokenGenerationThatIsLongEnoughToMeetRequirements123456789");
        ReflectionTestUtils.setField(jwtUtil, "expiration", 86400000L); // 24 horas
    }

    @Test
    @DisplayName("Should generate JWT token successfully")
    void shouldGenerateTokenSuccessfully() {
        // Act
        String token = jwtUtil.generateToken(testEmail, testRole);

        // Assert
        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        assertThat(token.split("\\.")).hasSize(3); // JWT tem 3 partes separadas por ponto
    }

    @Test
    @DisplayName("Should extract email from token")
    void shouldExtractEmailFromToken() {
        // Arrange
        String token = jwtUtil.generateToken(testEmail, testRole);

        // Act
        String extractedEmail = jwtUtil.getEmailFromToken(token);

        // Assert
        assertThat(extractedEmail).isEqualTo(testEmail);
    }

    @Test
    @DisplayName("Should extract role from token")
    void shouldExtractRoleFromToken() {
        // Arrange
        String token = jwtUtil.generateToken(testEmail, testRole);

        // Act
        String extractedRole = jwtUtil.getRoleFromToken(token);

        // Assert
        assertThat(extractedRole).isEqualTo(testRole);
    }

    @Test
    @DisplayName("Should validate valid token")
    void shouldValidateValidToken() {
        // Arrange
        String token = jwtUtil.generateToken(testEmail, testRole);

        // Act
        boolean isValid = jwtUtil.validateToken(token);

        // Assert
        assertThat(isValid).isTrue();
    }

    @Test
    @DisplayName("Should return false for invalid token")
    void shouldReturnFalseForInvalidToken() {
        // Arrange
        String invalidToken = "invalid.token.here";

        // Act
        boolean isValid = jwtUtil.validateToken(invalidToken);

        // Assert
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("Should return false for null token")
    void shouldReturnFalseForNullToken() {
        // Act
        boolean isValid = jwtUtil.validateToken(null);

        // Assert
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("Should return false for empty token")
    void shouldReturnFalseForEmptyToken() {
        // Act
        boolean isValid = jwtUtil.validateToken("");

        // Assert
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("Should generate different tokens for different users")
    void shouldGenerateDifferentTokensForDifferentUsers() {
        // Act
        String token1 = jwtUtil.generateToken("user1@example.com", "USER");
        String token2 = jwtUtil.generateToken("user2@example.com", "ADMIN");

        // Assert
        assertThat(token1).isNotEqualTo(token2);
        assertThat(jwtUtil.getEmailFromToken(token1)).isEqualTo("user1@example.com");
        assertThat(jwtUtil.getEmailFromToken(token2)).isEqualTo("user2@example.com");
        assertThat(jwtUtil.getRoleFromToken(token1)).isEqualTo("USER");
        assertThat(jwtUtil.getRoleFromToken(token2)).isEqualTo("ADMIN");
    }
}
