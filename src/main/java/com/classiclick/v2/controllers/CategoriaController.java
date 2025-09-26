package com.classiclick.v2.controllers;

import com.classiclick.v2.dto.categories.CategoriaDtos;
import com.classiclick.v2.service.CategoriaService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controlador REST para gestión de categorías.
 * Solo accesible para usuarios con rol ADMIN.
 * 
 * Endpoints disponibles:
 * - GET /api/categories - Listar todas las categorías
 * - POST /api/categories - Crear nueva categoría
 * - GET /api/categories/{id} - Obtener categoría por ID
 * - PATCH /api/categories/{id} - Actualizar categoría
 * - DELETE /api/categories/{id} - Eliminar categoría
 */
@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
@PreAuthorize("hasRole('ADMIN')")
public class CategoriaController {

    private static final Logger logger = LoggerFactory.getLogger(CategoriaController.class);

    private final CategoriaService categoriaService;

    @Autowired
    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    /**
     * Obtiene todas las categorías ordenadas alfabéticamente.
     * 
     * @return lista de todas las categorías
     */
    @GetMapping
    public ResponseEntity<List<CategoriaDtos.CategoriaResponse>> obtenerTodasLasCategorias() {
        logger.info("Solicitud GET /api/categories - Obteniendo todas las categorías");
        
        try {
            List<CategoriaDtos.CategoriaResponse> categorias = categoriaService.obtenerTodasLasCategorias();
            logger.info("Se retornan {} categorías", categorias.size());
            
            return ResponseEntity.ok(categorias);
        } catch (Exception e) {
            logger.error("Error al obtener todas las categorías", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Crea una nueva categoría.
     * 
     * @param request datos de la categoría a crear
     * @return respuesta con la categoría creada
     */
    @PostMapping
    public ResponseEntity<CategoriaDtos.CategoriaOperationResponse> crearCategoria(
            @Valid @RequestBody CategoriaDtos.CreateCategoriaRequest request) {
        logger.info("Solicitud POST /api/categories - Creando categoría: {}", request.getNombre());
        
        try {
            CategoriaDtos.CategoriaOperationResponse response = categoriaService.crearCategoria(request);
            logger.info("Categoría creada exitosamente: {}", request.getNombre());
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            logger.warn("Error de validación al crear categoría: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                new CategoriaDtos.CategoriaOperationResponse(e.getMessage(), false)
            );
        } catch (Exception e) {
            logger.error("Error inesperado al crear categoría", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                new CategoriaDtos.CategoriaOperationResponse("Error interno del servidor", false)
            );
        }
    }

    /**
     * Obtiene una categoría por su ID.
     * 
     * @param id ID de la categoría
     * @return categoría encontrada
     */
    @GetMapping("/{id}")
    public ResponseEntity<CategoriaDtos.CategoriaResponse> obtenerCategoriaPorId(@PathVariable UUID id) {
        logger.info("Solicitud GET /api/categories/{} - Obteniendo categoría por ID", id);
        
        try {
            CategoriaDtos.CategoriaResponse categoria = categoriaService.obtenerCategoriaPorId(id);
            logger.info("Categoría encontrada: {}", categoria.getNombre());
            
            return ResponseEntity.ok(categoria);
        } catch (IllegalArgumentException e) {
            logger.warn("Categoría no encontrada: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error inesperado al obtener categoría por ID", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Actualiza una categoría existente.
     * 
     * @param id ID de la categoría a actualizar
     * @param request nuevos datos de la categoría
     * @return respuesta con la categoría actualizada
     */
    @PatchMapping("/{id}")
    public ResponseEntity<CategoriaDtos.CategoriaOperationResponse> actualizarCategoria(
            @PathVariable UUID id,
            @Valid @RequestBody CategoriaDtos.UpdateCategoriaRequest request) {
        logger.info("Solicitud PATCH /api/categories/{} - Actualizando categoría a: {}", id, request.getNombre());
        
        try {
            CategoriaDtos.CategoriaOperationResponse response = categoriaService.actualizarCategoria(id, request);
            logger.info("Categoría actualizada exitosamente: {}", request.getNombre());
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.warn("Error de validación al actualizar categoría: {}", e.getMessage());
            // Distinguir entre categoría no encontrada (404) y nombre duplicado (409)
            if (e.getMessage().contains("No se encontró la categoría")) {
                return ResponseEntity.notFound().build();
            } else {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    new CategoriaDtos.CategoriaOperationResponse(e.getMessage(), false)
                );
            }
        } catch (Exception e) {
            logger.error("Error inesperado al actualizar categoría", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                new CategoriaDtos.CategoriaOperationResponse("Error interno del servidor", false)
            );
        }
    }

    /**
     * Elimina una categoría.
     * BLOQUEA la eliminación si la categoría tiene clasificados asociados.
     * 
     * @param id ID de la categoría a eliminar
     * @return respuesta de la operación
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<CategoriaDtos.CategoriaOperationResponse> eliminarCategoria(@PathVariable UUID id) {
        logger.info("Solicitud DELETE /api/categories/{} - Eliminando categoría", id);
        
        try {
            CategoriaDtos.CategoriaOperationResponse response = categoriaService.eliminarCategoria(id);
            logger.info("Categoría eliminada exitosamente");
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.warn("Categoría no encontrada: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            logger.warn("No se puede eliminar la categoría: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                new CategoriaDtos.CategoriaOperationResponse(e.getMessage(), false)
            );
        } catch (Exception e) {
            logger.error("Error inesperado al eliminar categoría", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                new CategoriaDtos.CategoriaOperationResponse("Error interno del servidor", false)
            );
        }
    }

    /**
     * Endpoint de salud del controlador.
     * 
     * @return mensaje de estado
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        logger.debug("Solicitud GET /api/categories/health - Verificando salud del controlador");
        return ResponseEntity.ok("CategoriaController está funcionando correctamente");
    }
}
