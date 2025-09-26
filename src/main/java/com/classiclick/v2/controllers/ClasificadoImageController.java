package com.classiclick.v2.controllers;

import com.classiclick.v2.images.ImageService;
import com.classiclick.v2.service.ClasificadoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Controlador REST para manejo de imágenes de clasificados.
 * Permite a los propietarios subir imágenes a sus clasificados.
 */
@RestController
@RequestMapping("/api/classifieds")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class ClasificadoImageController {

    private static final Logger logger = LoggerFactory.getLogger(ClasificadoImageController.class);

    @Autowired
    private ImageService imageService;

    @Autowired
    private ClasificadoService clasificadoService;

    /**
     * Sube una imagen para un clasificado específico.
     * Solo el propietario del clasificado puede subir imágenes.
     * 
     * @param clasificadoId ID del clasificado
     * @param image archivo de imagen a subir
     * @return ResponseEntity con la URL de la imagen subida o mensaje de error
     */
    @PostMapping("/{id}/image")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> uploadImage(
            @PathVariable("id") UUID clasificadoId,
            @RequestParam("image") MultipartFile image) {
        
        logger.info("Solicitud de subida de imagen para clasificado ID: {}", clasificadoId);

        try {
            // Validar que el archivo no esté vacío
            if (image == null || image.isEmpty()) {
                logger.warn("Intento de subir archivo vacío para clasificado: {}", clasificadoId);
                return ResponseEntity.badRequest()
                    .body(createErrorResponse("El archivo de imagen no puede estar vacío"));
            }

            // Verificar que el clasificado existe y obtener información del usuario autenticado
            // Esto se manejará en el servicio para validar ownership
            logger.debug("Verificando ownership del clasificado {} para subida de imagen", clasificadoId);

            // Guardar imagen usando ImageService
            String imageUrl = imageService.saveImage(image, clasificadoId);
            logger.info("Imagen guardada exitosamente para clasificado {}: {}", clasificadoId, imageUrl);

            // Actualizar el clasificado con la URL de la imagen
            clasificadoService.updateImageUrl(clasificadoId, imageUrl);

            // Respuesta exitosa
            Map<String, Object> response = new HashMap<>();
            response.put("imagen_url", imageUrl);
            response.put("mensaje", "Imagen subida exitosamente");
            response.put("clasificado_id", clasificadoId);

            logger.info("Imagen subida y clasificado actualizado exitosamente para ID: {}", clasificadoId);
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            logger.warn("Error de validación al subir imagen para clasificado {}: {}", clasificadoId, e.getMessage());
            return ResponseEntity.badRequest()
                .body(createErrorResponse("Error de validación: " + e.getMessage()));
        } catch (SecurityException e) {
            logger.warn("Error de autorización al subir imagen para clasificado {}: {}", clasificadoId, e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(createErrorResponse("No tienes permisos para subir imágenes a este clasificado"));
        } catch (Exception e) {
            logger.error("Error interno al subir imagen para clasificado {}: {}", clasificadoId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createErrorResponse("Error interno del servidor"));
        }
    }

    /**
     * Endpoint de salud del controlador.
     * 
     * @return ResponseEntity con estado del servicio
     */
    @GetMapping("/images/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("servicio", "ClasificadoImageController");
        response.put("estado", "activo");
        response.put("timestamp", System.currentTimeMillis());
        
        logger.debug("Health check del ClasificadoImageController");
        return ResponseEntity.ok(response);
    }

    /**
     * Crea una respuesta de error estandarizada.
     * 
     * @param mensaje mensaje de error
     * @return Map con la estructura de error
     */
    private Map<String, Object> createErrorResponse(String mensaje) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("error", true);
        errorResponse.put("mensaje", mensaje);
        errorResponse.put("timestamp", System.currentTimeMillis());
        return errorResponse;
    }
}

