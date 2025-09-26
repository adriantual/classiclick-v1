package com.classiclick.v2.controllers;

import com.classiclick.v2.dto.auth.AuthDtos;
import com.classiclick.v2.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para autenticación y autorización.
 * Maneja registro, login, refresh de tokens y logout de usuarios.
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"}, allowCredentials = "true")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Registra un nuevo usuario en el sistema.
     * Asigna automáticamente el rol VENDEDOR.
     * 
     * @param request datos del usuario a registrar
     * @param response respuesta HTTP para establecer cookies
     * @return datos del usuario registrado
     */
    @PostMapping("/register")
    public ResponseEntity<AuthDtos.UserResponse> register(
            @Valid @RequestBody AuthDtos.RegisterRequest request,
            HttpServletResponse response) {
        
        logger.info("Intento de registro para correo: {}", request.getCorreo());
        
        try {
            AuthDtos.UserResponse userResponse = authService.register(request, response);
            
            logger.info("Usuario registrado exitosamente: {}", userResponse.getCorreo());
            return ResponseEntity.status(HttpStatus.CREATED).body(userResponse);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Error en registro: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Autentica un usuario existente.
     * Permite login con correo o nombre de usuario.
     * 
     * @param request credenciales de login
     * @param response respuesta HTTP para establecer cookies
     * @return datos del usuario autenticado
     */
    @PostMapping("/login")
    public ResponseEntity<AuthDtos.UserResponse> login(
            @Valid @RequestBody AuthDtos.LoginRequest request,
            HttpServletResponse response) {
        
        logger.info("Intento de login para: {}", request.getCorreoOUsuario());
        
        try {
            AuthDtos.UserResponse userResponse = authService.login(request, response);
            
            logger.info("Login exitoso para usuario: {}", userResponse.getCorreo());
            return ResponseEntity.ok(userResponse);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Error en login: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Renueva los tokens de acceso usando el refresh token.
     * Implementa rotación segura de refresh tokens.
     * 
     * @param response respuesta HTTP para establecer nuevas cookies
     * @return mensaje de éxito
     */
    @PostMapping("/refresh")
    public ResponseEntity<AuthDtos.TokensResponse> refresh(HttpServletResponse response) {
        
        logger.debug("Intento de refresh de tokens");
        
        try {
            AuthDtos.TokensResponse tokensResponse = authService.refreshTokens(response);
            
            logger.debug("Tokens renovados exitosamente");
            return ResponseEntity.ok(tokensResponse);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Error en refresh: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Cierra la sesión del usuario actual.
     * Invalida el refresh token y limpia las cookies.
     * 
     * @param response respuesta HTTP para limpiar cookies
     * @return respuesta vacía
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletResponse response) {
        
        logger.debug("Intento de logout");
        
        try {
            authService.logout(response);
            
            logger.debug("Logout exitoso");
            return ResponseEntity.noContent().build();
            
        } catch (Exception e) {
            logger.warn("Error en logout: {}", e.getMessage());
            // Logout siempre debe ser exitoso, incluso si hay errores
            return ResponseEntity.noContent().build();
        }
    }

    /**
     * Endpoint de salud para verificar que el servicio de autenticación está funcionando.
     * 
     * @return mensaje de estado
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Auth service is running");
    }
}
