package com.classiclick.v2.security;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

/**
 * Servicio para manejo de tokens JWT usando Nimbus JOSE JWT.
 * Proporciona funcionalidades para generar, validar y extraer información de tokens.
 */
@Service
public class JwtService {

    private static final Logger logger = LoggerFactory.getLogger(JwtService.class);
    
    private static final String ROLE_CLAIM = "role";
    private static final String TOKEN_TYPE_CLAIM = "token_type";
    private static final String JTI_CLAIM = "jti";
    
    private static final String ACCESS_TOKEN_TYPE = "access";
    private static final String REFRESH_TOKEN_TYPE = "refresh";

    @Value("${app.security.jwt.secret}")
    private String jwtSecret;

    @Value("${app.security.jwt.access-token-minutes:15}")
    private int accessTokenMinutes;

    @Value("${app.security.jwt.refresh-token-days:7}")
    private int refreshTokenDays;

    /**
     * Genera un access token JWT para el usuario especificado.
     * 
     * @param username nombre de usuario
     * @param role rol del usuario (VENDEDOR, ADMIN)
     * @return access token JWT
     */
    public String generateAccessToken(String username, String role) {
        return generateToken(username, role, ACCESS_TOKEN_TYPE, accessTokenMinutes, ChronoUnit.MINUTES);
    }

    /**
     * Genera un refresh token JWT para el usuario especificado.
     * 
     * @param username nombre de usuario
     * @param role rol del usuario (VENDEDOR, ADMIN)
     * @return refresh token JWT
     */
    public String generateRefreshToken(String username, String role) {
        return generateToken(username, role, REFRESH_TOKEN_TYPE, refreshTokenDays, ChronoUnit.DAYS);
    }

    /**
     * Genera un token JWT con los parámetros especificados.
     * 
     * @param username nombre de usuario
     * @param role rol del usuario
     * @param tokenType tipo de token (access, refresh)
     * @param duration duración del token
     * @param unit unidad de tiempo
     * @return token JWT
     */
    private String generateToken(String username, String role, String tokenType, int duration, ChronoUnit unit) {
        try {
            Instant now = Instant.now();
            Instant expiration = now.plus(duration, unit);
            
            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(username)
                .claim(ROLE_CLAIM, role)
                .claim(TOKEN_TYPE_CLAIM, tokenType)
                .claim(JTI_CLAIM, UUID.randomUUID().toString())
                .issuer("classiclick-v2")
                .audience("classiclick-users")
                .issueTime(Date.from(now))
                .expirationTime(Date.from(expiration))
                .build();

            SignedJWT signedJWT = new SignedJWT(
                new JWSHeader(JWSAlgorithm.HS256),
                claims
            );

            JWSSigner signer = new MACSigner(jwtSecret);
            signedJWT.sign(signer);

            logger.debug("Token {} generado para usuario: {} con expiración: {}", 
                tokenType, username, expiration);
            
            return signedJWT.serialize();
            
        } catch (JOSEException e) {
            logger.error("Error generando token JWT: {}", e.getMessage(), e);
            throw new RuntimeException("Error generando token JWT", e);
        }
    }

    /**
     * Valida si un token JWT es válido.
     * 
     * @param token token JWT a validar
     * @return true si el token es válido, false en caso contrario
     */
    public boolean isTokenValid(String token) {
        if (token == null || token.trim().isEmpty()) {
            return false;
        }
        
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            
            // Verificar firma
            JWSVerifier verifier = new MACVerifier(jwtSecret);
            if (!signedJWT.verify(verifier)) {
                logger.warn("Token JWT con firma inválida");
                return false;
            }
            
            // Verificar expiración
            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
            Date expiration = claims.getExpirationTime();
            if (expiration != null && expiration.before(new Date())) {
                logger.warn("Token JWT expirado");
                return false;
            }
            
            return true;
            
        } catch (ParseException | JOSEException e) {
            logger.warn("Error validando token JWT: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Extrae el nombre de usuario del token JWT.
     * 
     * @param token token JWT
     * @return nombre de usuario o null si no se puede extraer
     */
    public String extractUsername(String token) {
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
            return claims.getSubject();
        } catch (ParseException e) {
            logger.warn("Error extrayendo username del token: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Extrae el rol del usuario del token JWT.
     * 
     * @param token token JWT
     * @return rol del usuario o null si no se puede extraer
     */
    public String extractRole(String token) {
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
            return (String) claims.getClaim(ROLE_CLAIM);
        } catch (ParseException e) {
            logger.warn("Error extrayendo rol del token: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Extrae el tipo de token (access o refresh) del token JWT.
     * 
     * @param token token JWT
     * @return tipo de token o null si no se puede extraer
     */
    public String extractTokenType(String token) {
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
            return (String) claims.getClaim(TOKEN_TYPE_CLAIM);
        } catch (ParseException e) {
            logger.warn("Error extrayendo tipo de token: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Extrae el JTI (JWT ID) del token JWT.
     * 
     * @param token token JWT
     * @return JTI o null si no se puede extraer
     */
    public String extractJti(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
            return (String) claims.getClaim(JTI_CLAIM);
        } catch (ParseException e) {
            logger.warn("Error extrayendo JTI del token: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Verifica si un token es un access token.
     * 
     * @param token token JWT
     * @return true si es access token, false en caso contrario
     */
    public boolean isAccessToken(String token) {
        String tokenType = extractTokenType(token);
        return ACCESS_TOKEN_TYPE.equals(tokenType);
    }

    /**
     * Verifica si un token es un refresh token.
     * 
     * @param token token JWT
     * @return true si es refresh token, false en caso contrario
     */
    public boolean isRefreshToken(String token) {
        String tokenType = extractTokenType(token);
        return REFRESH_TOKEN_TYPE.equals(tokenType);
    }
}
