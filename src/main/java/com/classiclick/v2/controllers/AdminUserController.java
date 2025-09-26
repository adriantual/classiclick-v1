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
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Controlador REST para administración de usuarios.
 * Provee endpoints para que los administradores gestionen usuarios del sistema.
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"}, allowCredentials = "true")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private static final Logger logger = LoggerFactory.getLogger(AdminUserController.class);
    private final UserService userService;

    @Autowired
    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Obtiene una lista paginada de todos los usuarios del sistema.
     * Solo accesible para administradores.
     *
     * @param page número de página (default 0)
     * @param size tamaño de página (default 10)
     * @return ResponseEntity con la lista paginada de usuarios
     */
    @GetMapping
    public ResponseEntity<UserDtos.UserListResponse> obtenerTodosLosUsuarios(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        logger.info("Solicitud de lista de usuarios - página: {}, tamaño: {}", page, size);
        try {
            UserDtos.UserListResponse response = userService.obtenerTodosLosUsuarios(page, size);
            logger.info("Se retornaron {} usuarios en página {}", response.getTotalElementos(), page);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error inesperado al obtener lista de usuarios: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Cambia el rol de un usuario específico.
     * Solo accesible para administradores.
     *
     * @param id ID del usuario a modificar
     * @param request DTO con el nuevo rol
     * @return ResponseEntity con la respuesta de la operación
     */
    @PatchMapping("/{id}/role")
    public ResponseEntity<UserDtos.UpdateResponse> cambiarRolUsuario(
            @PathVariable String id,
            @Valid @RequestBody UserDtos.ChangeRoleRequest request) {
        logger.info("Solicitud de cambio de rol del usuario {} a {}", id, request.getRol());
        try {
            UUID usuarioId = UUID.fromString(id);
            UserDtos.UpdateResponse response = userService.cambiarRolUsuario(usuarioId, request);
            logger.info("Rol cambiado exitosamente para usuario: {}", id);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.warn("Error de validación al cambiar rol: {}", e.getMessage());
            if (e.getMessage().contains("No se encontró el usuario")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new UserDtos.UpdateResponse(e.getMessage(), false));
            } else if (e.getMessage().contains("Rol inválido")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new UserDtos.UpdateResponse(e.getMessage(), false));
            } else if (e.getMessage().contains("ya tiene el rol")) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(new UserDtos.UpdateResponse(e.getMessage(), false));
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new UserDtos.UpdateResponse(e.getMessage(), false));
        } catch (Exception e) {
            logger.error("Error inesperado al cambiar rol del usuario {}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    new UserDtos.UpdateResponse("Error interno del servidor al cambiar rol", false)
            );
        }
    }

    /**
     * Endpoint de salud del controlador.
     *
     * @return ResponseEntity con mensaje de salud
     */
    @GetMapping("/admin/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("AdminUserController is healthy");
    }
}
