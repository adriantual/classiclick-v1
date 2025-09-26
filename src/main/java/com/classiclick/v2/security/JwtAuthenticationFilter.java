package com.classiclick.v2.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * Filtro de autenticación JWT que procesa tokens desde cookies HttpOnly.
 * Extrae el token de la cookie 'access_token' y establece el contexto de seguridad.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    
    private static final String ACCESS_TOKEN_COOKIE = "access_token";
    private static final String ROLE_PREFIX = "ROLE_";

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                  HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        try {
            // Extraer token de la cookie
            String token = extractTokenFromCookie(request);
            
            if (token != null && jwtService.isTokenValid(token)) {
                // Obtener información del usuario desde el token
                String username = jwtService.extractUsername(token);
                String role = jwtService.extractRole(token);
                
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    // Crear authorities basado en el rol
                    List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                        new SimpleGrantedAuthority(ROLE_PREFIX + role)
                    );
                    
                    // Crear autenticación y establecer en el contexto
                    UsernamePasswordAuthenticationToken authToken = 
                        new UsernamePasswordAuthenticationToken(username, null, authorities);
                    
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    
                    logger.debug("Usuario autenticado: {} con rol: {}", username, role);
                }
            }
        } catch (Exception e) {
            logger.warn("Error procesando token JWT: {}", e.getMessage());
            // No establecer autenticación en caso de error
        }
        
        // Continuar con la cadena de filtros
        filterChain.doFilter(request, response);
    }

    /**
     * Extrae el token JWT de la cookie 'access_token'.
     * 
     * @param request HttpServletRequest
     * @return token JWT o null si no se encuentra
     */
    private String extractTokenFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (ACCESS_TOKEN_COOKIE.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        
        return null;
    }

    /**
     * Determina si el filtro debe aplicarse a la request actual.
     * Se salta para endpoints públicos que no requieren autenticación.
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        
        // Endpoints públicos que no requieren autenticación
        return path.startsWith("/api/auth/") ||
               path.startsWith("/public/images/") ||
               path.startsWith("/actuator/") ||
               path.startsWith("/v3/api-docs/") ||
               path.startsWith("/swagger-ui/") ||
               path.equals("/swagger-ui.html") ||
               (path.equals("/api/classifieds") && "GET".equals(request.getMethod()));
    }
}
