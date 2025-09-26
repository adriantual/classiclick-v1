package com.classiclick.v2.controllers;

import com.classiclick.v2.images.ImageService;
import com.classiclick.v2.service.ClasificadoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios para ClasificadoImageController.
 * Valida la lógica del controlador con diferentes escenarios.
 */
@ExtendWith(MockitoExtension.class)
public class ClasificadoImageControllerTest {

    @InjectMocks
    private ClasificadoImageController controller;

    @Mock
    private ImageService imageService;

    @Mock
    private ClasificadoService clasificadoService;

    private UUID clasificadoId;
    private MockMultipartFile validImageFile;
    private MockMultipartFile invalidImageFile;
    private MockMultipartFile largeImageFile;

    @BeforeEach
    void setUp() {
        clasificadoId = UUID.randomUUID();
        
        // Archivo de imagen válido (JPG, 1KB)
        validImageFile = new MockMultipartFile(
            "image", 
            "test-image.jpg", 
            "image/jpeg", 
            "contenido de imagen de prueba".getBytes()
        );

        // Archivo inválido (no es imagen)
        invalidImageFile = new MockMultipartFile(
            "image", 
            "test-document.txt", 
            "text/plain", 
            "Este no es un archivo de imagen".getBytes()
        );

        // Archivo muy grande (simulado)
        largeImageFile = new MockMultipartFile(
            "image", 
            "large-image.jpg", 
            "image/jpeg", 
            new byte[3 * 1024 * 1024] // 3MB, mayor al límite de 2MB
        );
    }

    @Test
    void uploadImage_WithValidImage_ShouldReturnSuccess() throws Exception {
        // Arrange
        String expectedImageUrl = "/public/images/classifieds/" + clasificadoId + "/abc123.jpg";
        
        when(imageService.saveImage(any(), eq(clasificadoId)))
            .thenReturn(expectedImageUrl);
        doNothing()
            .when(clasificadoService).updateImageUrl(eq(clasificadoId), eq(expectedImageUrl));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.uploadImage(clasificadoId, validImageFile);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedImageUrl, response.getBody().get("imagen_url"));
        assertEquals("Imagen subida exitosamente", response.getBody().get("mensaje"));
        assertEquals(clasificadoId, response.getBody().get("clasificado_id"));

        // Verify
        verify(imageService, times(1)).saveImage(validImageFile, clasificadoId);
        verify(clasificadoService, times(1)).updateImageUrl(clasificadoId, expectedImageUrl);
    }

    @Test
    void uploadImage_WithEmptyFile_ShouldReturnBadRequest() throws Exception {
        // Arrange
        MockMultipartFile emptyFile = new MockMultipartFile(
            "image", 
            "empty.jpg", 
            "image/jpeg", 
            new byte[0]
        );

        // Act
        ResponseEntity<Map<String, Object>> response = controller.uploadImage(clasificadoId, emptyFile);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue((Boolean) response.getBody().get("error"));
        assertEquals("El archivo de imagen no puede estar vacío", response.getBody().get("mensaje"));

        // Verify
        verify(imageService, never()).saveImage(any(), any());
        verify(clasificadoService, never()).updateImageUrl(any(), any());
    }

    @Test
    void uploadImage_WithInvalidFileType_ShouldReturnBadRequest() throws Exception {
        // Arrange
        when(imageService.saveImage(any(), eq(clasificadoId)))
            .thenThrow(new IllegalArgumentException("Tipo de archivo no permitido: text/plain"));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.uploadImage(clasificadoId, invalidImageFile);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue((Boolean) response.getBody().get("error"));
        assertEquals("Error de validación: Tipo de archivo no permitido: text/plain", response.getBody().get("mensaje"));

        // Verify
        verify(imageService, times(1)).saveImage(invalidImageFile, clasificadoId);
        verify(clasificadoService, never()).updateImageUrl(any(), any());
    }

    @Test
    void uploadImage_WithLargeFile_ShouldReturnBadRequest() throws Exception {
        // Arrange
        when(imageService.saveImage(any(), eq(clasificadoId)))
            .thenThrow(new IllegalArgumentException("El archivo es demasiado grande. Máximo permitido: 2 MB, recibido: 3.00 MB"));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.uploadImage(clasificadoId, largeImageFile);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue((Boolean) response.getBody().get("error"));
        assertEquals("Error de validación: El archivo es demasiado grande. Máximo permitido: 2 MB, recibido: 3.00 MB", response.getBody().get("mensaje"));

        // Verify
        verify(imageService, times(1)).saveImage(largeImageFile, clasificadoId);
        verify(clasificadoService, never()).updateImageUrl(any(), any());
    }

    @Test
    void uploadImage_WithNonExistentClasificado_ShouldReturnBadRequest() throws Exception {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();
        String expectedImageUrl = "/public/images/classifieds/" + nonExistentId + "/abc123.jpg";
        
        when(imageService.saveImage(any(), eq(nonExistentId)))
            .thenReturn(expectedImageUrl);
        doThrow(new IllegalArgumentException("Clasificado no encontrado"))
            .when(clasificadoService).updateImageUrl(eq(nonExistentId), eq(expectedImageUrl));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.uploadImage(nonExistentId, validImageFile);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue((Boolean) response.getBody().get("error"));
        assertEquals("Error de validación: Clasificado no encontrado", response.getBody().get("mensaje"));

        // Verify
        verify(imageService, times(1)).saveImage(validImageFile, nonExistentId);
        verify(clasificadoService, times(1)).updateImageUrl(nonExistentId, expectedImageUrl);
    }

    @Test
    void uploadImage_WithServiceException_ShouldReturnInternalServerError() throws Exception {
        // Arrange
        when(imageService.saveImage(any(), eq(clasificadoId)))
            .thenThrow(new RuntimeException("Error de acceso al sistema de archivos"));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.uploadImage(clasificadoId, validImageFile);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue((Boolean) response.getBody().get("error"));
        assertEquals("Error interno del servidor", response.getBody().get("mensaje"));

        // Verify
        verify(imageService, times(1)).saveImage(validImageFile, clasificadoId);
        verify(clasificadoService, never()).updateImageUrl(any(), any());
    }

    @Test
    void uploadImage_WithNullFile_ShouldReturnBadRequest() throws Exception {
        // Act
        ResponseEntity<Map<String, Object>> response = controller.uploadImage(clasificadoId, null);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue((Boolean) response.getBody().get("error"));
        assertEquals("El archivo de imagen no puede estar vacío", response.getBody().get("mensaje"));

        // Verify
        verify(imageService, never()).saveImage(any(), any());
        verify(clasificadoService, never()).updateImageUrl(any(), any());
    }

    @Test
    void health_ShouldReturnOk() throws Exception {
        // Act
        ResponseEntity<Map<String, Object>> response = controller.health();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("ClasificadoImageController", response.getBody().get("servicio"));
        assertEquals("activo", response.getBody().get("estado"));
        assertNotNull(response.getBody().get("timestamp"));
    }
}