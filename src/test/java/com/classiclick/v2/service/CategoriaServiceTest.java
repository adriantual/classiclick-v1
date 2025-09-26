package com.classiclick.v2.service;

import com.classiclick.v2.dto.categories.CategoriaDtos;
import com.classiclick.v2.models.Categoria;
import com.classiclick.v2.repository.CategoriaRepository;
import com.classiclick.v2.repository.ClasificadoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios para CategoriaService.
 * Valida la lógica de negocio para gestión de categorías.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CategoriaService Tests")
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private ClasificadoRepository clasificadoRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    private Categoria categoriaEjemplo;
    private UUID categoriaId;
    private String nombreCategoria;

    @BeforeEach
    void setUp() {
        categoriaId = UUID.randomUUID();
        nombreCategoria = "Electrodomésticos";
        
        categoriaEjemplo = new Categoria(nombreCategoria);
        categoriaEjemplo.setId(categoriaId);
        categoriaEjemplo.setCreatedAt(ZonedDateTime.now().minusDays(1));
        categoriaEjemplo.setUpdatedAt(ZonedDateTime.now());
    }

    @Test
    @DisplayName("Debería crear una categoría exitosamente")
    void deberiaCrearCategoriaExitosamente() {
        // Given
        CategoriaDtos.CreateCategoriaRequest request = new CategoriaDtos.CreateCategoriaRequest("Nueva Categoría");
        
        when(categoriaRepository.existsByNombre("Nueva Categoría")).thenReturn(false);
        when(categoriaRepository.save(any(Categoria.class))).thenReturn(categoriaEjemplo);
        when(clasificadoRepository.countByCategoriaIdAndDeletedAtIsNull(categoriaId)).thenReturn(0L);

        // When
        CategoriaDtos.CategoriaOperationResponse response = categoriaService.crearCategoria(request);

        // Then
        assertThat(response.isExito()).isTrue();
        assertThat(response.getMensaje()).isEqualTo("Categoría creada exitosamente");
        assertThat(response.getCategoria()).isNotNull();
        assertThat(response.getCategoria().getNombre()).isEqualTo(nombreCategoria);

        verify(categoriaRepository).existsByNombre("Nueva Categoría");
        verify(categoriaRepository).save(any(Categoria.class));
    }

    @Test
    @DisplayName("Debería fallar al crear categoría con nombre duplicado")
    void deberiaFallarAlCrearCategoriaConNombreDuplicado() {
        // Given
        CategoriaDtos.CreateCategoriaRequest request = new CategoriaDtos.CreateCategoriaRequest("Categoría Existente");
        
        when(categoriaRepository.existsByNombre("Categoría Existente")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> categoriaService.crearCategoria(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Ya existe una categoría con el nombre: Categoría Existente");

        verify(categoriaRepository).existsByNombre("Categoría Existente");
        verify(categoriaRepository, never()).save(any(Categoria.class));
    }

    @Test
    @DisplayName("Debería obtener todas las categorías ordenadas")
    void deberiaObtenerTodasLasCategorias() {
        // Given
        Categoria categoria1 = new Categoria("A - Primera");
        categoria1.setId(UUID.randomUUID());
        Categoria categoria2 = new Categoria("B - Segunda");
        categoria2.setId(UUID.randomUUID());
        
        List<Categoria> categorias = Arrays.asList(categoria1, categoria2);
        
        when(categoriaRepository.findAllByOrderByNombreAsc()).thenReturn(categorias);
        when(clasificadoRepository.countByCategoriaIdAndDeletedAtIsNull(any(UUID.class))).thenReturn(0L);

        // When
        List<CategoriaDtos.CategoriaResponse> response = categoriaService.obtenerTodasLasCategorias();

        // Then
        assertThat(response).hasSize(2);
        assertThat(response.get(0).getNombre()).isEqualTo("A - Primera");
        assertThat(response.get(1).getNombre()).isEqualTo("B - Segunda");

        verify(categoriaRepository).findAllByOrderByNombreAsc();
    }

    @Test
    @DisplayName("Debería obtener categoría por ID exitosamente")
    void deberiaObtenerCategoriaPorId() {
        // Given
        when(categoriaRepository.findById(categoriaId)).thenReturn(Optional.of(categoriaEjemplo));
        when(clasificadoRepository.countByCategoriaIdAndDeletedAtIsNull(categoriaId)).thenReturn(5L);

        // When
        CategoriaDtos.CategoriaResponse response = categoriaService.obtenerCategoriaPorId(categoriaId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(categoriaId.toString());
        assertThat(response.getNombre()).isEqualTo(nombreCategoria);
        assertThat(response.getCantidadClasificados()).isEqualTo(5L);

        verify(categoriaRepository).findById(categoriaId);
    }

    @Test
    @DisplayName("Debería fallar al obtener categoría inexistente por ID")
    void deberiaFallarAlObtenerCategoriaInexistentePorId() {
        // Given
        UUID idInexistente = UUID.randomUUID();
        when(categoriaRepository.findById(idInexistente)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> categoriaService.obtenerCategoriaPorId(idInexistente))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("No se encontró la categoría con ID: " + idInexistente);

        verify(categoriaRepository).findById(idInexistente);
    }

    @Test
    @DisplayName("Debería actualizar categoría exitosamente")
    void deberiaActualizarCategoriaExitosamente() {
        // Given
        CategoriaDtos.UpdateCategoriaRequest request = new CategoriaDtos.UpdateCategoriaRequest("Nombre Actualizado");
        Categoria categoriaActualizada = new Categoria("Nombre Actualizado");
        categoriaActualizada.setId(categoriaId);
        
        when(categoriaRepository.findById(categoriaId)).thenReturn(Optional.of(categoriaEjemplo));
        when(categoriaRepository.existsByNombre("Nombre Actualizado")).thenReturn(false);
        when(categoriaRepository.save(any(Categoria.class))).thenReturn(categoriaActualizada);
        when(clasificadoRepository.countByCategoriaIdAndDeletedAtIsNull(categoriaId)).thenReturn(0L);

        // When
        CategoriaDtos.CategoriaOperationResponse response = categoriaService.actualizarCategoria(categoriaId, request);

        // Then
        assertThat(response.isExito()).isTrue();
        assertThat(response.getMensaje()).isEqualTo("Categoría actualizada exitosamente");
        assertThat(response.getCategoria().getNombre()).isEqualTo("Nombre Actualizado");

        verify(categoriaRepository).findById(categoriaId);
        verify(categoriaRepository).existsByNombre("Nombre Actualizado");
        verify(categoriaRepository).save(any(Categoria.class));
    }

    @Test
    @DisplayName("Debería fallar al actualizar categoría con nombre duplicado")
    void deberiaFallarAlActualizarCategoriaConNombreDuplicado() {
        // Given
        CategoriaDtos.UpdateCategoriaRequest request = new CategoriaDtos.UpdateCategoriaRequest("Nombre Duplicado");
        
        when(categoriaRepository.findById(categoriaId)).thenReturn(Optional.of(categoriaEjemplo));
        when(categoriaRepository.existsByNombre("Nombre Duplicado")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> categoriaService.actualizarCategoria(categoriaId, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Ya existe una categoría con el nombre: Nombre Duplicado");

        verify(categoriaRepository).findById(categoriaId);
        verify(categoriaRepository).existsByNombre("Nombre Duplicado");
        verify(categoriaRepository, never()).save(any(Categoria.class));
    }

    @Test
    @DisplayName("Debería permitir actualizar categoría con el mismo nombre")
    void deberiaPermitirActualizarCategoriaConMismoNombre() {
        // Given
        CategoriaDtos.UpdateCategoriaRequest request = new CategoriaDtos.UpdateCategoriaRequest(nombreCategoria);
        
        when(categoriaRepository.findById(categoriaId)).thenReturn(Optional.of(categoriaEjemplo));
        when(categoriaRepository.save(any(Categoria.class))).thenReturn(categoriaEjemplo);
        when(clasificadoRepository.countByCategoriaIdAndDeletedAtIsNull(categoriaId)).thenReturn(0L);

        // When
        CategoriaDtos.CategoriaOperationResponse response = categoriaService.actualizarCategoria(categoriaId, request);

        // Then
        assertThat(response.isExito()).isTrue();
        assertThat(response.getMensaje()).isEqualTo("Categoría actualizada exitosamente");

        verify(categoriaRepository).findById(categoriaId);
        verify(categoriaRepository, never()).existsByNombre(anyString()); // No debe verificar unicidad si es el mismo nombre
        verify(categoriaRepository).save(any(Categoria.class));
    }

    @Test
    @DisplayName("Debería eliminar categoría sin clasificados asociados")
    void deberiaEliminarCategoriaSinClasificados() {
        // Given
        when(categoriaRepository.findById(categoriaId)).thenReturn(Optional.of(categoriaEjemplo));
        when(clasificadoRepository.countByCategoriaIdAndDeletedAtIsNull(categoriaId)).thenReturn(0L);

        // When
        CategoriaDtos.CategoriaOperationResponse response = categoriaService.eliminarCategoria(categoriaId);

        // Then
        assertThat(response.isExito()).isTrue();
        assertThat(response.getMensaje()).isEqualTo("Categoría eliminada exitosamente");

        verify(categoriaRepository).findById(categoriaId);
        verify(clasificadoRepository).countByCategoriaIdAndDeletedAtIsNull(categoriaId);
        verify(categoriaRepository).delete(categoriaEjemplo);
    }

    @Test
    @DisplayName("Debería bloquear eliminación de categoría con clasificados asociados")
    void deberiaBloquearEliminacionDeCategoriaConClasificados() {
        // Given
        when(categoriaRepository.findById(categoriaId)).thenReturn(Optional.of(categoriaEjemplo));
        when(clasificadoRepository.countByCategoriaIdAndDeletedAtIsNull(categoriaId)).thenReturn(3L);

        // When & Then
        assertThatThrownBy(() -> categoriaService.eliminarCategoria(categoriaId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("No se puede eliminar la categoría 'Electrodomésticos' porque tiene 3 clasificados asociados");

        verify(categoriaRepository).findById(categoriaId);
        verify(clasificadoRepository).countByCategoriaIdAndDeletedAtIsNull(categoriaId);
        verify(categoriaRepository, never()).delete(any(Categoria.class));
    }

    @Test
    @DisplayName("Debería fallar al eliminar categoría inexistente")
    void deberiaFallarAlEliminarCategoriaInexistente() {
        // Given
        UUID idInexistente = UUID.randomUUID();
        when(categoriaRepository.findById(idInexistente)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> categoriaService.eliminarCategoria(idInexistente))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("No se encontró la categoría con ID: " + idInexistente);

        verify(categoriaRepository).findById(idInexistente);
        verify(categoriaRepository, never()).delete(any(Categoria.class));
    }

    @Test
    @DisplayName("Debería verificar existencia de categoría por nombre")
    void deberiaVerificarExistenciaDeCategoriaPorNombre() {
        // Given
        when(categoriaRepository.existsByNombre("Categoría Test")).thenReturn(true);

        // When
        boolean existe = categoriaService.existeCategoriaConNombre("Categoría Test");

        // Then
        assertThat(existe).isTrue();
        verify(categoriaRepository).existsByNombre("Categoría Test");
    }

    @Test
    @DisplayName("Debería obtener categoría por nombre exitosamente")
    void deberiaObtenerCategoriaPorNombre() {
        // Given
        when(categoriaRepository.findByNombre(nombreCategoria)).thenReturn(Optional.of(categoriaEjemplo));
        when(clasificadoRepository.countByCategoriaIdAndDeletedAtIsNull(categoriaId)).thenReturn(2L);

        // When
        CategoriaDtos.CategoriaResponse response = categoriaService.obtenerCategoriaPorNombre(nombreCategoria);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(categoriaId.toString());
        assertThat(response.getNombre()).isEqualTo(nombreCategoria);
        assertThat(response.getCantidadClasificados()).isEqualTo(2L);

        verify(categoriaRepository).findByNombre(nombreCategoria);
    }

    @Test
    @DisplayName("Debería fallar al obtener categoría inexistente por nombre")
    void deberiaFallarAlObtenerCategoriaInexistentePorNombre() {
        // Given
        String nombreInexistente = "Categoría Inexistente";
        when(categoriaRepository.findByNombre(nombreInexistente)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> categoriaService.obtenerCategoriaPorNombre(nombreInexistente))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("No se encontró la categoría con nombre: " + nombreInexistente);

        verify(categoriaRepository).findByNombre(nombreInexistente);
    }
}
