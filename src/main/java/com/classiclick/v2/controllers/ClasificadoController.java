package com.classiclick.v2.controllers;

import com.classiclick.v2.dto.classifieds.ClasificadoDtos;
import com.classiclick.v2.service.ClasificadoService;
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
 * Controlador REST para gestión de clasificados.
 * Maneja endpoints públicos, privados y de administración con reglas de ownership.
 * 
 * Endpoints disponibles:
 * - GET /api/classifieds - Listar clasificados públicos (ACTIVOS)
 * - GET /api/classifieds/{id} - Obtener clasificado por ID
 * - POST /api/classifieds - Crear nuevo clasificado
 * - PATCH /api/classifieds/{id} - Actualizar clasificado (solo propietario)
 * - DELETE /api/classifieds/{id} - Eliminar clasificado (solo propietario)
 * - PATCH /api/classifieds/{id}/status - Cambiar estado (solo propietario)
 * - POST /api/classifieds/{id}/approve - Aprobar clasificado (solo ADMIN)
 * - GET /api/classifieds/my - Mis clasificados (autenticado)
 * - GET /api/classifieds/pending - Clasificados pendientes (solo ADMIN)
 */
@RestController
@RequestMapping("/api/classifieds")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class ClasificadoController {

    private static final Logger logger = LoggerFactory.getLogger(ClasificadoController.class);

    private final ClasificadoService clasificadoService;

    @Autowired
    public ClasificadoController(ClasificadoService clasificadoService) {
        this.clasificadoService = clasificadoService;
    }

    // ========== ENDPOINTS PÚBLICOS ==========

    /**
     * Obtiene clasificados públicos (solo ACTIVOS).
     * Endpoint público - no requiere autenticación.
     */
    @GetMapping
    public ResponseEntity<ClasificadoDtos.ClasificadoListResponse> obtenerClasificadosPublicos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        logger.info("Solicitud de clasificados públicos - página: {}, tamaño: {}", page, size);
        
        try {
            ClasificadoDtos.ClasificadoListResponse response = 
                clasificadoService.obtenerClasificadosPublicos(page, size);
            
            logger.info("Se retornaron {} clasificados públicos en página {}", 
                       response.getTotalElementos(), page);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error al obtener clasificados públicos: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Obtiene un clasificado por su ID.
     * Reglas de visibilidad:
     * - Público: solo si está ACTIVO
     * - Propietario: cualquier estado
     * - Admin: cualquier estado
     */
    @GetMapping("/{id}")
    public ResponseEntity<ClasificadoDtos.ClasificadoResponse> obtenerClasificadoPorId(@PathVariable String id) {
        logger.info("Solicitud de clasificado con ID: {}", id);
        
        try {
            UUID clasificadoId = UUID.fromString(id);
            
            // Obtener información del usuario autenticado (si existe)
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            UUID usuarioId = null;
            boolean esAdmin = false;
            
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
                // En un sistema real, extraeríamos el ID del usuario del token JWT
                // Por ahora, usamos null para simular acceso público
                usuarioId = null;
                esAdmin = false;
            }
            
            ClasificadoDtos.ClasificadoResponse response = 
                clasificadoService.obtenerClasificadoPorId(clasificadoId, usuarioId, esAdmin);
            
            if (response == null) {
                logger.warn("Clasificado no encontrado con ID: {}", clasificadoId);
                return ResponseEntity.notFound().build();
            }
            
            logger.info("Clasificado encontrado: {}", response.getNombre());
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Clasificado no encontrado o sin permisos: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error al obtener clasificado: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ========== ENDPOINTS AUTENTICADOS ==========

    /**
     * Crea un nuevo clasificado.
     * Estado inicial según rol:
     * - VENDEDOR: PENDIENTE_A_CONFIRMAR
     * - ADMIN: ACTIVO
     */
    @PostMapping
    @PreAuthorize("hasRole('VENDEDOR') or hasRole('ADMIN')")
    public ResponseEntity<ClasificadoDtos.ClasificadoOperationResponse> crearClasificado(
            @Valid @RequestBody ClasificadoDtos.CreateClasificadoRequest request) {
        
        logger.info("Solicitud de creación de clasificado: {}", request.getNombre());
        
        try {
            // En un sistema real, extraeríamos el ID del usuario del token JWT
            // Por ahora, usamos un UUID fijo para testing
            UUID usuarioId = UUID.randomUUID(); // TODO: Extraer del JWT
            
            ClasificadoDtos.ClasificadoOperationResponse response = 
                clasificadoService.crearClasificado(request, usuarioId);
            
            logger.info("Clasificado creado exitosamente: {}", response.getClasificado().getNombre());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Error de validación al crear clasificado: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ClasificadoDtos.ClasificadoOperationResponse(e.getMessage(), false)
            );
        } catch (Exception e) {
            logger.error("Error al crear clasificado: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                new ClasificadoDtos.ClasificadoOperationResponse("Error interno del servidor", false)
            );
        }
    }

    /**
     * Obtiene los clasificados del usuario autenticado.
     */
    @GetMapping("/my")
    @PreAuthorize("hasRole('VENDEDOR') or hasRole('ADMIN')")
    public ResponseEntity<ClasificadoDtos.ClasificadoListResponse> obtenerMisClasificados(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        logger.info("Solicitud de mis clasificados - página: {}, tamaño: {}", page, size);
        
        try {
            // En un sistema real, extraeríamos el ID del usuario del token JWT
            UUID usuarioId = UUID.randomUUID(); // TODO: Extraer del JWT
            
            ClasificadoDtos.ClasificadoListResponse response = 
                clasificadoService.obtenerClasificadosPorUsuario(usuarioId, page, size);
            
            logger.info("Se retornaron {} clasificados del usuario en página {}", 
                       response.getTotalElementos(), page);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error al obtener mis clasificados: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Actualiza un clasificado existente.
     * Solo el propietario puede editar su clasificado.
     */
    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('VENDEDOR') or hasRole('ADMIN')")
    public ResponseEntity<ClasificadoDtos.ClasificadoOperationResponse> actualizarClasificado(
            @PathVariable String id,
            @Valid @RequestBody ClasificadoDtos.UpdateClasificadoRequest request) {
        
        logger.info("Solicitud de actualización de clasificado: {}", id);
        
        try {
            UUID clasificadoId = UUID.fromString(id);
            // En un sistema real, extraeríamos el ID del usuario del token JWT
            UUID usuarioId = UUID.randomUUID(); // TODO: Extraer del JWT
            
            ClasificadoDtos.ClasificadoOperationResponse response = 
                clasificadoService.actualizarClasificado(clasificadoId, request, usuarioId);
            
            logger.info("Clasificado actualizado exitosamente: {}", response.getClasificado().getNombre());
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Error de validación al actualizar clasificado: {}", e.getMessage());
            // Distinguir entre diferentes tipos de errores
            if (e.getMessage().contains("No se encontró el clasificado")) {
                return ResponseEntity.notFound().build();
            } else if (e.getMessage().contains("No tiene permisos")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    new ClasificadoDtos.ClasificadoOperationResponse(e.getMessage(), false)
                );
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new ClasificadoDtos.ClasificadoOperationResponse(e.getMessage(), false)
                );
            }
        } catch (Exception e) {
            logger.error("Error al actualizar clasificado: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                new ClasificadoDtos.ClasificadoOperationResponse("Error interno del servidor", false)
            );
        }
    }

    /**
     * Cambia el estado de un clasificado.
     * Solo el propietario puede cambiar el estado a VENDIDO o DESACTIVADO.
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('VENDEDOR') or hasRole('ADMIN')")
    public ResponseEntity<ClasificadoDtos.ClasificadoOperationResponse> cambiarEstadoClasificado(
            @PathVariable String id,
            @Valid @RequestBody ClasificadoDtos.ChangeStatusRequest request) {
        
        logger.info("Solicitud de cambio de estado del clasificado {} a {}", id, request.getEstado());
        
        try {
            UUID clasificadoId = UUID.fromString(id);
            // En un sistema real, extraeríamos el ID del usuario del token JWT
            UUID usuarioId = UUID.randomUUID(); // TODO: Extraer del JWT
            
            ClasificadoDtos.ClasificadoOperationResponse response = 
                clasificadoService.cambiarEstadoClasificado(clasificadoId, request, usuarioId);
            
            logger.info("Estado del clasificado cambiado exitosamente a {}", request.getEstado());
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Error de validación al cambiar estado: {}", e.getMessage());
            // Distinguir entre diferentes tipos de errores
            if (e.getMessage().contains("No se encontró el clasificado")) {
                return ResponseEntity.notFound().build();
            } else if (e.getMessage().contains("No tiene permisos")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    new ClasificadoDtos.ClasificadoOperationResponse(e.getMessage(), false)
                );
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new ClasificadoDtos.ClasificadoOperationResponse(e.getMessage(), false)
                );
            }
        } catch (Exception e) {
            logger.error("Error al cambiar estado del clasificado: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                new ClasificadoDtos.ClasificadoOperationResponse("Error interno del servidor", false)
            );
        }
    }

    /**
     * Elimina un clasificado (soft delete).
     * Solo el propietario puede eliminar su clasificado.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('VENDEDOR') or hasRole('ADMIN')")
    public ResponseEntity<ClasificadoDtos.ClasificadoOperationResponse> eliminarClasificado(@PathVariable String id) {
        logger.info("Solicitud de eliminación de clasificado: {}", id);
        
        try {
            UUID clasificadoId = UUID.fromString(id);
            // En un sistema real, extraeríamos el ID del usuario del token JWT
            UUID usuarioId = UUID.randomUUID(); // TODO: Extraer del JWT
            
            ClasificadoDtos.ClasificadoOperationResponse response = 
                clasificadoService.eliminarClasificado(clasificadoId, usuarioId);
            
            logger.info("Clasificado eliminado exitosamente");
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Error de validación al eliminar clasificado: {}", e.getMessage());
            // Distinguir entre diferentes tipos de errores
            if (e.getMessage().contains("No se encontró el clasificado")) {
                return ResponseEntity.notFound().build();
            } else if (e.getMessage().contains("No tiene permisos")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    new ClasificadoDtos.ClasificadoOperationResponse(e.getMessage(), false)
                );
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new ClasificadoDtos.ClasificadoOperationResponse(e.getMessage(), false)
                );
            }
        } catch (Exception e) {
            logger.error("Error al eliminar clasificado: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                new ClasificadoDtos.ClasificadoOperationResponse("Error interno del servidor", false)
            );
        }
    }

    // ========== ENDPOINTS DE ADMINISTRACIÓN ==========

    /**
     * Obtiene clasificados pendientes de aprobación.
     * Solo accesible para administradores.
     */
    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClasificadoDtos.ClasificadoListResponse> obtenerClasificadosPendientes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        logger.info("Solicitud de clasificados pendientes - página: {}, tamaño: {}", page, size);
        
        try {
            ClasificadoDtos.ClasificadoListResponse response = 
                clasificadoService.obtenerClasificadosPendientes(page, size);
            
            logger.info("Se retornaron {} clasificados pendientes en página {}", 
                       response.getTotalElementos(), page);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error al obtener clasificados pendientes: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Aprueba un clasificado pendiente.
     * Solo accesible para administradores.
     * Cambia el estado de PENDIENTE_A_CONFIRMAR a ACTIVO.
     */
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClasificadoDtos.ClasificadoOperationResponse> aprobarClasificado(@PathVariable String id) {
        logger.info("Solicitud de aprobación de clasificado: {}", id);
        
        try {
            UUID clasificadoId = UUID.fromString(id);
            
            ClasificadoDtos.ClasificadoOperationResponse response = 
                clasificadoService.aprobarClasificado(clasificadoId);
            
            logger.info("Clasificado aprobado exitosamente: {}", response.getClasificado().getNombre());
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Error de validación al aprobar clasificado: {}", e.getMessage());
            // Distinguir entre diferentes tipos de errores
            if (e.getMessage().contains("No se encontró el clasificado")) {
                return ResponseEntity.notFound().build();
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new ClasificadoDtos.ClasificadoOperationResponse(e.getMessage(), false)
                );
            }
        } catch (Exception e) {
            logger.error("Error al aprobar clasificado: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                new ClasificadoDtos.ClasificadoOperationResponse("Error interno del servidor", false)
            );
        }
    }

    // ========== ENDPOINT DE SALUD ==========

    /**
     * Endpoint de salud del controlador.
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("ClasificadoController is healthy");
    }
}
