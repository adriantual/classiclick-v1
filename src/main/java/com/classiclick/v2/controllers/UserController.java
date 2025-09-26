package com.classiclick.v2.controllers;

import com.classiclick.v2.dto.users.UserDtos;
import com.classiclick.v2.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Controlador REST para gestión de perfil de usuario.
 * Provee endpoints para que los usuarios autenticados gestionen su propio perfil.
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"}, allowCredentials = "true")
@PreAuthorize("hasAnyRole('VENDEDOR', 'ADMIN')")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Obtiene el perfil del usuario autenticado.
     * Solo el propio usuario puede ver su perfil.
     *
     * @return ResponseEntity con el perfil del usuario
     */
    @GetMapping("/me")
    public ResponseEntity<UserDtos.UserProfileResponse> obtenerMiPerfil() {
        logger.info("Solicitud de perfil del usuario autenticado");
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UUID usuarioId = UUID.fromString(authentication.getName()); // ID del usuario autenticado

            UserDtos.UserProfileResponse response = userService.obtenerPerfilUsuario(usuarioId);
            logger.info("Perfil obtenido exitosamente para usuario: {}", response.getNombreUsuario());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.warn("Error al obtener perfil: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error inesperado al obtener perfil: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Actualiza el perfil del usuario autenticado.
     * Solo el propio usuario puede actualizar su perfil.
     *
     * @param request DTO con los datos actualizados del perfil
     * @return ResponseEntity con la respuesta de la operación
     */
    @PatchMapping("/me")
    public ResponseEntity<UserDtos.UpdateResponse> actualizarMiPerfil(@Valid @RequestBody UserDtos.UpdateUserRequest request) {
        logger.info("Solicitud de actualización de perfil del usuario autenticado");
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UUID usuarioId = UUID.fromString(authentication.getName()); // ID del usuario autenticado

            UserDtos.UpdateResponse response = userService.actualizarPerfilUsuario(usuarioId, request);
            logger.info("Perfil actualizado exitosamente para usuario: {}", usuarioId);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.warn("Error de validación al actualizar perfil: {}", e.getMessage());
            if (e.getMessage().contains("No se encontró el usuario")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new UserDtos.UpdateResponse(e.getMessage(), false));
            } else if (e.getMessage().contains("ya está registrado") || e.getMessage().contains("ya está en uso")) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(new UserDtos.UpdateResponse(e.getMessage(), false));
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new UserDtos.UpdateResponse(e.getMessage(), false));
        } catch (Exception e) {
            logger.error("Error inesperado al actualizar perfil: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    new UserDtos.UpdateResponse("Error interno del servidor al actualizar perfil", false)
            );
        }
    }

    /**
     * Cambia la contraseña del usuario autenticado.
     * Requiere validación de la contraseña actual.
     *
     * @param request DTO con los datos del cambio de contraseña
     * @return ResponseEntity con la respuesta de la operación
     */
    @PatchMapping("/me/password")
    public ResponseEntity<UserDtos.UpdateResponse> cambiarMiContraseña(@Valid @RequestBody UserDtos.ChangePasswordRequest request) {
        logger.info("Solicitud de cambio de contraseña del usuario autenticado");
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UUID usuarioId = UUID.fromString(authentication.getName()); // ID del usuario autenticado

            UserDtos.UpdateResponse response = userService.cambiarContraseña(usuarioId, request);
            logger.info("Contraseña cambiada exitosamente para usuario: {}", usuarioId);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.warn("Error de validación al cambiar contraseña: {}", e.getMessage());
            if (e.getMessage().contains("No se encontró el usuario")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new UserDtos.UpdateResponse(e.getMessage(), false));
            } else if (e.getMessage().contains("contraseña actual es incorrecta")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new UserDtos.UpdateResponse(e.getMessage(), false));
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new UserDtos.UpdateResponse(e.getMessage(), false));
        } catch (Exception e) {
            logger.error("Error inesperado al cambiar contraseña: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    new UserDtos.UpdateResponse("Error interno del servidor al cambiar contraseña", false)
            );
        }
    }

    /**
     * Endpoint de salud del controlador.
     *
     * @return ResponseEntity con mensaje de salud
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("UserController is healthy");
    }
}
