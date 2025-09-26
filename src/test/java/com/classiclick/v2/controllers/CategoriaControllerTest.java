package com.classiclick.v2.controllers;

import com.classiclick.v2.dto.categories.CategoriaDtos;
import com.classiclick.v2.service.CategoriaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Tests unitarios para CategoriaController.
 * Valida la lógica del controlador sin dependencias de Spring Security.
 */
@ExtendWith(MockitoExtension.class)
class CategoriaControllerTest {

    @Mock
    private CategoriaService categoriaService;

    @InjectMocks
    private CategoriaController categoriaController;

    private UUID categoriaId;
    private CategoriaDtos.CategoriaResponse categoriaResponse;
    private CategoriaDtos.CreateCategoriaRequest createRequest;
    private CategoriaDtos.UpdateCategoriaRequest updateRequest;

    @BeforeEach
    void setUp() {
        categoriaId = UUID.randomUUID();
        
        categoriaResponse = new CategoriaDtos.CategoriaResponse();
        categoriaResponse.setId(categoriaId.toString());
        categoriaResponse.setNombre("Electrodomésticos");
        categoriaResponse.setCreatedAt("2025-01-19 10:00:00");
        categoriaResponse.setUpdatedAt("2025-01-19 10:00:00");
        categoriaResponse.setCantidadClasificados(5L);

        createRequest = new CategoriaDtos.CreateCategoriaRequest("Nueva Categoría");
        updateRequest = new CategoriaDtos.UpdateCategoriaRequest("Categoría Actualizada");
    }

    // ========== TESTS DE ENDPOINTS ==========

    @Test
    void obtenerTodasLasCategorias_ConDatosValidos_DeberiaRetornar200() {
        // Given
        List<CategoriaDtos.CategoriaResponse> categorias = Arrays.asList(categoriaResponse);
        when(categoriaService.obtenerTodasLasCategorias()).thenReturn(categorias);

        // When
        ResponseEntity<List<CategoriaDtos.CategoriaResponse>> response = categoriaController.obtenerTodasLasCategorias();

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getNombre()).isEqualTo("Electrodomésticos");
    }

    @Test
    void crearCategoria_ConDatosValidos_DeberiaRetornar201() {
        // Given
        CategoriaDtos.CategoriaOperationResponse response = new CategoriaDtos.CategoriaOperationResponse(
            "Categoría creada exitosamente", true, categoriaResponse
        );
        when(categoriaService.crearCategoria(any(CategoriaDtos.CreateCategoriaRequest.class)))
                .thenReturn(response);

        // When
        ResponseEntity<CategoriaDtos.CategoriaOperationResponse> result = categoriaController.crearCategoria(createRequest);

        // Then
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(result.getBody().getMensaje()).isEqualTo("Categoría creada exitosamente");
        assertThat(result.getBody().isExito()).isTrue();
        assertThat(result.getBody().getCategoria().getNombre()).isEqualTo("Electrodomésticos");
    }

    @Test
    void crearCategoria_ConNombreDuplicado_DeberiaRetornar409() {
        // Given
        when(categoriaService.crearCategoria(any(CategoriaDtos.CreateCategoriaRequest.class)))
                .thenThrow(new IllegalArgumentException("Ya existe una categoría con el nombre: Nueva Categoría"));

        // When
        ResponseEntity<CategoriaDtos.CategoriaOperationResponse> result = categoriaController.crearCategoria(createRequest);

        // Then
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(result.getBody().getMensaje()).isEqualTo("Ya existe una categoría con el nombre: Nueva Categoría");
        assertThat(result.getBody().isExito()).isFalse();
    }

    @Test
    void obtenerCategoriaPorId_ConIdValido_DeberiaRetornar200() {
        // Given
        when(categoriaService.obtenerCategoriaPorId(categoriaId)).thenReturn(categoriaResponse);

        // When
        ResponseEntity<CategoriaDtos.CategoriaResponse> result = categoriaController.obtenerCategoriaPorId(categoriaId);

        // Then
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody().getId()).isEqualTo(categoriaId.toString());
        assertThat(result.getBody().getNombre()).isEqualTo("Electrodomésticos");
        assertThat(result.getBody().getCantidadClasificados()).isEqualTo(5L);
    }

    @Test
    void obtenerCategoriaPorId_ConIdInexistente_DeberiaRetornar404() {
        // Given
        when(categoriaService.obtenerCategoriaPorId(categoriaId))
                .thenThrow(new IllegalArgumentException("No se encontró la categoría con ID: " + categoriaId));

        // When
        ResponseEntity<CategoriaDtos.CategoriaResponse> result = categoriaController.obtenerCategoriaPorId(categoriaId);

        // Then
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void actualizarCategoria_ConDatosValidos_DeberiaRetornar200() {
        // Given
        CategoriaDtos.CategoriaOperationResponse response = new CategoriaDtos.CategoriaOperationResponse(
            "Categoría actualizada exitosamente", true, categoriaResponse
        );
        when(categoriaService.actualizarCategoria(eq(categoriaId), any(CategoriaDtos.UpdateCategoriaRequest.class)))
                .thenReturn(response);

        // When
        ResponseEntity<CategoriaDtos.CategoriaOperationResponse> result = categoriaController.actualizarCategoria(categoriaId, updateRequest);

        // Then
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody().getMensaje()).isEqualTo("Categoría actualizada exitosamente");
        assertThat(result.getBody().isExito()).isTrue();
        assertThat(result.getBody().getCategoria().getNombre()).isEqualTo("Electrodomésticos");
    }

    @Test
    void actualizarCategoria_ConIdInexistente_DeberiaRetornar404() {
        // Given
        when(categoriaService.actualizarCategoria(eq(categoriaId), any(CategoriaDtos.UpdateCategoriaRequest.class)))
                .thenThrow(new IllegalArgumentException("No se encontró la categoría con ID: " + categoriaId));

        // When
        ResponseEntity<CategoriaDtos.CategoriaOperationResponse> result = categoriaController.actualizarCategoria(categoriaId, updateRequest);

        // Then
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void actualizarCategoria_ConNombreDuplicado_DeberiaRetornar409() {
        // Given
        when(categoriaService.actualizarCategoria(eq(categoriaId), any(CategoriaDtos.UpdateCategoriaRequest.class)))
                .thenThrow(new IllegalArgumentException("Ya existe una categoría con el nombre: Categoría Actualizada"));

        // When
        ResponseEntity<CategoriaDtos.CategoriaOperationResponse> result = categoriaController.actualizarCategoria(categoriaId, updateRequest);

        // Then
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(result.getBody().getMensaje()).isEqualTo("Ya existe una categoría con el nombre: Categoría Actualizada");
        assertThat(result.getBody().isExito()).isFalse();
    }

    @Test
    void eliminarCategoria_ConIdValido_DeberiaRetornar200() {
        // Given
        CategoriaDtos.CategoriaOperationResponse response = new CategoriaDtos.CategoriaOperationResponse(
            "Categoría eliminada exitosamente", true
        );
        when(categoriaService.eliminarCategoria(categoriaId)).thenReturn(response);

        // When
        ResponseEntity<CategoriaDtos.CategoriaOperationResponse> result = categoriaController.eliminarCategoria(categoriaId);

        // Then
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody().getMensaje()).isEqualTo("Categoría eliminada exitosamente");
        assertThat(result.getBody().isExito()).isTrue();
    }

    @Test
    void eliminarCategoria_ConIdInexistente_DeberiaRetornar404() {
        // Given
        when(categoriaService.eliminarCategoria(categoriaId))
                .thenThrow(new IllegalArgumentException("No se encontró la categoría con ID: " + categoriaId));

        // When
        ResponseEntity<CategoriaDtos.CategoriaOperationResponse> result = categoriaController.eliminarCategoria(categoriaId);

        // Then
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void eliminarCategoria_ConClasificadosAsociados_DeberiaRetornar409() {
        // Given
        when(categoriaService.eliminarCategoria(categoriaId))
                .thenThrow(new IllegalStateException("No se puede eliminar la categoría 'Electrodomésticos' porque tiene 5 clasificados asociados"));

        // When
        ResponseEntity<CategoriaDtos.CategoriaOperationResponse> result = categoriaController.eliminarCategoria(categoriaId);

        // Then
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(result.getBody().getMensaje()).isEqualTo("No se puede eliminar la categoría 'Electrodomésticos' porque tiene 5 clasificados asociados");
        assertThat(result.getBody().isExito()).isFalse();
    }

    @Test
    void health_DeberiaRetornar200() {
        // When
        ResponseEntity<String> result = categoriaController.health();

        // Then
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isEqualTo("CategoriaController está funcionando correctamente");
    }
}
