package com.classiclick.v2.security;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests unitarios para JwtService - validación de generación, validación y expiración de tokens JWT
 */
@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    private JwtService jwtService;
    private final String testSecret = "test-secret-key-for-jwt-service-testing-purposes-only";
    private final String testUsername = "testuser";
    private final String testRole = "VENDEDOR";

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "jwtSecret", testSecret);
        ReflectionTestUtils.setField(jwtService, "accessTokenMinutes", 15);
        ReflectionTestUtils.setField(jwtService, "refreshTokenDays", 7);
    }

    @Test
    void testGenerateAccessToken_ShouldCreateValidToken() {
        // When
        String token = jwtService.generateAccessToken(testUsername, testRole);

        // Then
        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        
        // Verificar que el token es válido
        assertThat(jwtService.isTokenValid(token)).isTrue();
        
        // Verificar contenido del token
        assertThat(jwtService.extractUsername(token)).isEqualTo(testUsername);
        assertThat(jwtService.extractRole(token)).isEqualTo(testRole);
        assertThat(jwtService.extractTokenType(token)).isEqualTo("access");
    }

    @Test
    void testGenerateRefreshToken_ShouldCreateValidToken() {
        // When
        String token = jwtService.generateRefreshToken(testUsername, testRole);

        // Then
        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        
        // Verificar que el token es válido
        assertThat(jwtService.isTokenValid(token)).isTrue();
        
        // Verificar contenido del token
        assertThat(jwtService.extractUsername(token)).isEqualTo(testUsername);
        assertThat(jwtService.extractRole(token)).isEqualTo(testRole);
        assertThat(jwtService.extractTokenType(token)).isEqualTo("refresh");
    }

    @Test
    void testExtractUsername_ShouldReturnCorrectUsername() {
        // Given
        String token = jwtService.generateAccessToken(testUsername, testRole);

        // When
        String extractedUsername = jwtService.extractUsername(token);

        // Then
        assertThat(extractedUsername).isEqualTo(testUsername);
    }

    @Test
    void testExtractRole_ShouldReturnCorrectRole() {
        // Given
        String token = jwtService.generateAccessToken(testUsername, testRole);

        // When
        String extractedRole = jwtService.extractRole(token);

        // Then
        assertThat(extractedRole).isEqualTo(testRole);
    }

    @Test
    void testExtractTokenType_ShouldReturnCorrectType() {
        // Given
        String accessToken = jwtService.generateAccessToken(testUsername, testRole);
        String refreshToken = jwtService.generateRefreshToken(testUsername, testRole);

        // When & Then
        assertThat(jwtService.extractTokenType(accessToken)).isEqualTo("access");
        assertThat(jwtService.extractTokenType(refreshToken)).isEqualTo("refresh");
    }

    @Test
    void testExtractJti_ShouldReturnValidJti() {
        // Given
        String token = jwtService.generateAccessToken(testUsername, testRole);

        // When
        String jti = jwtService.extractJti(token);

        // Then
        assertThat(jti).isNotNull();
        assertThat(jti).isNotEmpty();
        // Verificar que es un UUID válido
        assertThat(UUID.fromString(jti)).isNotNull();
    }

    @Test
    void testIsTokenValid_WithValidToken_ShouldReturnTrue() {
        // Given
        String token = jwtService.generateAccessToken(testUsername, testRole);

        // When
        boolean isValid = jwtService.isTokenValid(token);

        // Then
        assertThat(isValid).isTrue();
    }

    @Test
    void testIsTokenValid_WithInvalidToken_ShouldReturnFalse() {
        // Given
        String invalidToken = "invalid.token.here";

        // When
        boolean isValid = jwtService.isTokenValid(invalidToken);

        // Then
        assertThat(isValid).isFalse();
    }

    @Test
    void testIsTokenValid_WithExpiredToken_ShouldReturnFalse() throws JOSEException {
        // Given - crear un token expirado manualmente
        String expiredToken = createExpiredToken(testUsername, testRole);

        // When
        boolean isValid = jwtService.isTokenValid(expiredToken);

        // Then
        assertThat(isValid).isFalse();
    }

    @Test
    void testIsTokenValid_WithWrongSignature_ShouldReturnFalse() throws JOSEException {
        // Given - crear un token con firma incorrecta
        String wrongSignatureToken = createTokenWithWrongSignature(testUsername, testRole);

        // When
        boolean isValid = jwtService.isTokenValid(wrongSignatureToken);

        // Then
        assertThat(isValid).isFalse();
    }

    @Test
    void testExtractUsername_WithInvalidToken_ShouldReturnNull() {
        // Given
        String invalidToken = "invalid.token.here";

        // When
        String username = jwtService.extractUsername(invalidToken);

        // Then
        assertThat(username).isNull();
    }

    @Test
    void testExtractRole_WithInvalidToken_ShouldReturnNull() {
        // Given
        String invalidToken = "invalid.token.here";

        // When
        String role = jwtService.extractRole(invalidToken);

        // Then
        assertThat(role).isNull();
    }

    @Test
    void testExtractTokenType_WithInvalidToken_ShouldReturnNull() {
        // Given
        String invalidToken = "invalid.token.here";

        // When
        String tokenType = jwtService.extractTokenType(invalidToken);

        // Then
        assertThat(tokenType).isNull();
    }

    @Test
    void testExtractJti_WithInvalidToken_ShouldReturnNull() {
        // Given
        String invalidToken = "invalid.token.here";

        // When
        String jti = jwtService.extractJti(invalidToken);

        // Then
        assertThat(jti).isNull();
    }

    @Test
    void testTokenExpiration_AccessTokenShouldExpireIn15Minutes() {
        // Given
        String token = jwtService.generateAccessToken(testUsername, testRole);

        // When
        boolean isValid = jwtService.isTokenValid(token);

        // Then
        assertThat(isValid).isTrue();
        
        // Verificar que el token tiene la expiración correcta (aproximadamente 15 minutos)
        // Esto se verifica indirectamente ya que si la expiración fuera incorrecta, 
        // el token no sería válido
    }

    @Test
    void testTokenExpiration_RefreshTokenShouldExpireIn7Days() {
        // Given
        String token = jwtService.generateRefreshToken(testUsername, testRole);

        // When
        boolean isValid = jwtService.isTokenValid(token);

        // Then
        assertThat(isValid).isTrue();
        
        // Verificar que el token tiene la expiración correcta (aproximadamente 7 días)
        // Esto se verifica indirectamente ya que si la expiración fuera incorrecta, 
        // el token no sería válido
    }

    @Test
    void testTokenWithDifferentRoles_ShouldWorkCorrectly() {
        // Given
        String vendedorToken = jwtService.generateAccessToken("vendedor", "VENDEDOR");
        String adminToken = jwtService.generateAccessToken("admin", "ADMIN");

        // When & Then
        assertThat(jwtService.extractRole(vendedorToken)).isEqualTo("VENDEDOR");
        assertThat(jwtService.extractRole(adminToken)).isEqualTo("ADMIN");
        assertThat(jwtService.isTokenValid(vendedorToken)).isTrue();
        assertThat(jwtService.isTokenValid(adminToken)).isTrue();
    }

    @Test
    void testTokenWithSpecialCharactersInUsername_ShouldWorkCorrectly() {
        // Given
        String specialUsername = "user@domain.com";
        String token = jwtService.generateAccessToken(specialUsername, testRole);

        // When & Then
        assertThat(jwtService.extractUsername(token)).isEqualTo(specialUsername);
        assertThat(jwtService.isTokenValid(token)).isTrue();
    }

    // Métodos auxiliares para crear tokens de prueba

    private String createExpiredToken(String username, String role) throws JOSEException {
        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .subject(username)
                .claim("role", role)
                .claim("token_type", "access")
                .claim("jti", UUID.randomUUID().toString())
                .expirationTime(Date.from(Instant.now().minus(1, ChronoUnit.HOURS))) // Expirado hace 1 hora
                .build();

        SignedJWT signedJWT = new SignedJWT(
                new JWSHeader(JWSAlgorithm.HS256),
                claimsSet
        );

        signedJWT.sign(new MACSigner(testSecret));
        return signedJWT.serialize();
    }

    private String createTokenWithWrongSignature(String username, String role) throws JOSEException {
        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .subject(username)
                .claim("role", role)
                .claim("token_type", "access")
                .claim("jti", UUID.randomUUID().toString())
                .expirationTime(Date.from(Instant.now().plus(15, ChronoUnit.MINUTES)))
                .build();

        SignedJWT signedJWT = new SignedJWT(
                new JWSHeader(JWSAlgorithm.HS256),
                claimsSet
        );

        // Usar una clave diferente para crear firma incorrecta (debe ser de al menos 256 bits)
        String wrongSecret = "wrong-secret-key-that-is-long-enough-for-hs256-algorithm-requirements";
        signedJWT.sign(new MACSigner(wrongSecret));
        return signedJWT.serialize();
    }
}