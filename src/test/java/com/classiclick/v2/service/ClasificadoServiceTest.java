package com.classiclick.v2.service;

import com.classiclick.v2.dto.classifieds.ClasificadoDtos;
import com.classiclick.v2.models.Clasificado;
import com.classiclick.v2.models.Categoria;
import com.classiclick.v2.models.Usuario;
import com.classiclick.v2.models.EstadoClasificado;
import com.classiclick.v2.models.Rol;
import com.classiclick.v2.repository.ClasificadoRepository;
import com.classiclick.v2.repository.CategoriaRepository;
import com.classiclick.v2.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios para ClasificadoService.
 * Valida la lógica de negocio para gestión de clasificados con ownership y estados.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ClasificadoService Tests")
class ClasificadoServiceTest {

    @Mock
    private ClasificadoRepository clasificadoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ClasificadoService clasificadoService;

    private Clasificado clasificadoEjemplo;
    private Categoria categoriaEjemplo;
    private Usuario vendedorEjemplo;
    private Usuario adminEjemplo;
    private UUID clasificadoId;
    private UUID categoriaId;
    private UUID vendedorId;
    private UUID adminId;

    @BeforeEach
    void setUp() {
        // IDs de ejemplo
        clasificadoId = UUID.randomUUID();
        categoriaId = UUID.randomUUID();
        vendedorId = UUID.randomUUID();
        adminId = UUID.randomUUID();

        // Categoría de ejemplo
        categoriaEjemplo = new Categoria("Electrodomésticos");
        categoriaEjemplo.setId(categoriaId);

        // Vendedor de ejemplo
        vendedorEjemplo = new Usuario();
        vendedorEjemplo.setId(vendedorId);
        vendedorEjemplo.setNombre("Juan");
        vendedorEjemplo.setApellido("Pérez");
        vendedorEjemplo.setRol(Rol.VENDEDOR);

        // Admin de ejemplo
        adminEjemplo = new Usuario();
        adminEjemplo.setId(adminId);
        adminEjemplo.setNombre("Admin");
        adminEjemplo.setApellido("Sistema");
        adminEjemplo.setRol(Rol.ADMIN);

        // Clasificado de ejemplo
        clasificadoEjemplo = new Clasificado();
        clasificadoEjemplo.setId(clasificadoId);
        clasificadoEjemplo.setNombre("iPhone 13 Pro");
        clasificadoEjemplo.setDescripcion("iPhone en excelente estado");
        clasificadoEjemplo.setPrecioDecimal(new BigDecimal("450000.00"));
        clasificadoEjemplo.setMoneda("ARS");
        clasificadoEjemplo.setEstado(EstadoClasificado.ACTIVO);
        clasificadoEjemplo.setCategoria(categoriaEjemplo);
        clasificadoEjemplo.setUsuario(vendedorEjemplo);
        clasificadoEjemplo.setCreatedAt(ZonedDateTime.now().minusDays(1));
        clasificadoEjemplo.setUpdatedAt(ZonedDateTime.now());
    }

    @Test
    @DisplayName("Debería crear clasificado con estado PENDIENTE para VENDEDOR")
    void deberiaCrearClasificadoConEstadoPendienteParaVendedor() {
        // Given
        ClasificadoDtos.CreateClasificadoRequest request = new ClasificadoDtos.CreateClasificadoRequest(
            "Nuevo Producto", "Descripción del producto", new BigDecimal("100000.00"), categoriaId.toString());

        when(categoriaRepository.findById(categoriaId)).thenReturn(Optional.of(categoriaEjemplo));
        when(usuarioRepository.findById(vendedorId)).thenReturn(Optional.of(vendedorEjemplo));
        when(clasificadoRepository.save(any(Clasificado.class))).thenReturn(clasificadoEjemplo);

        // When
        ClasificadoDtos.ClasificadoOperationResponse response = clasificadoService.crearClasificado(request, vendedorId);

        // Then
        assertThat(response.isExito()).isTrue();
        assertThat(response.getMensaje()).isEqualTo("Clasificado creado exitosamente");
        assertThat(response.getClasificado()).isNotNull();

        verify(categoriaRepository).findById(categoriaId);
        verify(usuarioRepository).findById(vendedorId);
        verify(clasificadoRepository).save(argThat(clasificado -> 
            clasificado.getEstado() == EstadoClasificado.PENDIENTE_A_CONFIRMAR));
    }

    @Test
    @DisplayName("Debería crear clasificado con estado ACTIVO para ADMIN")
    void deberiaCrearClasificadoConEstadoActivoParaAdmin() {
        // Given
        ClasificadoDtos.CreateClasificadoRequest request = new ClasificadoDtos.CreateClasificadoRequest(
            "Producto Admin", "Descripción del producto", new BigDecimal("200000.00"), categoriaId.toString());

        when(categoriaRepository.findById(categoriaId)).thenReturn(Optional.of(categoriaEjemplo));
        when(usuarioRepository.findById(adminId)).thenReturn(Optional.of(adminEjemplo));
        when(clasificadoRepository.save(any(Clasificado.class))).thenReturn(clasificadoEjemplo);

        // When
        ClasificadoDtos.ClasificadoOperationResponse response = clasificadoService.crearClasificado(request, adminId);

        // Then
        assertThat(response.isExito()).isTrue();
        assertThat(response.getMensaje()).isEqualTo("Clasificado creado exitosamente");

        verify(clasificadoRepository).save(argThat(clasificado -> 
            clasificado.getEstado() == EstadoClasificado.ACTIVO));
    }

    @Test
    @DisplayName("Debería fallar al crear clasificado con categoría inexistente")
    void deberiaFallarAlCrearClasificadoConCategoriaInexistente() {
        // Given
        UUID categoriaInexistente = UUID.randomUUID();
        ClasificadoDtos.CreateClasificadoRequest request = new ClasificadoDtos.CreateClasificadoRequest(
            "Producto", "Descripción", new BigDecimal("100000.00"), categoriaInexistente.toString());

        when(categoriaRepository.findById(categoriaInexistente)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> clasificadoService.crearClasificado(request, vendedorId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("No se encontró la categoría con ID: " + categoriaInexistente);

        verify(categoriaRepository).findById(categoriaInexistente);
        verify(clasificadoRepository, never()).save(any(Clasificado.class));
    }

    @Test
    @DisplayName("Debería obtener clasificados públicos correctamente")
    void deberiaObtenerClasificadosPublicos() {
        // Given
        List<Clasificado> clasificados = Arrays.asList(clasificadoEjemplo);
        Page<Clasificado> page = new PageImpl<>(clasificados, PageRequest.of(0, 10), 1);

        when(clasificadoRepository.findAllByEstadoAndDeletedAtIsNull(eq(EstadoClasificado.ACTIVO), any(Pageable.class)))
                .thenReturn(page);

        // When
        ClasificadoDtos.ClasificadoListResponse response = clasificadoService.obtenerClasificadosPublicos(0, 10);

        // Then
        assertThat(response.getClasificados()).hasSize(1);
        assertThat(response.getTotalElementos()).isEqualTo(1);
        assertThat(response.getClasificados().get(0).getNombre()).isEqualTo("iPhone 13 Pro");

        verify(clasificadoRepository).findAllByEstadoAndDeletedAtIsNull(eq(EstadoClasificado.ACTIVO), any(Pageable.class));
    }

    @Test
    @DisplayName("Debería obtener clasificados del usuario correctamente")
    void deberiaObtenerClasificadosDelUsuario() {
        // Given
        List<Clasificado> clasificados = Arrays.asList(clasificadoEjemplo);
        Page<Clasificado> page = new PageImpl<>(clasificados, PageRequest.of(0, 10), 1);

        when(clasificadoRepository.findAllByUsuarioIdAndDeletedAtIsNull(eq(vendedorId), any(Pageable.class)))
                .thenReturn(page);

        // When
        ClasificadoDtos.ClasificadoListResponse response = clasificadoService.obtenerClasificadosPorUsuario(vendedorId, 0, 10);

        // Then
        assertThat(response.getClasificados()).hasSize(1);
        assertThat(response.getTotalElementos()).isEqualTo(1);

        verify(clasificadoRepository).findAllByUsuarioIdAndDeletedAtIsNull(eq(vendedorId), any(Pageable.class));
    }

    @Test
    @DisplayName("Debería obtener clasificado por ID para propietario")
    void deberiaObtenerClasificadoPorIdParaPropietario() {
        // Given
        when(clasificadoRepository.findByIdAndDeletedAtIsNull(clasificadoId)).thenReturn(Optional.of(clasificadoEjemplo));

        // When
        ClasificadoDtos.ClasificadoResponse response = clasificadoService.obtenerClasificadoPorId(clasificadoId, vendedorId, false);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(clasificadoId.toString());
        assertThat(response.getNombre()).isEqualTo("iPhone 13 Pro");

        verify(clasificadoRepository).findByIdAndDeletedAtIsNull(clasificadoId);
    }

    @Test
    @DisplayName("Debería obtener clasificado por ID para admin")
    void deberiaObtenerClasificadoPorIdParaAdmin() {
        // Given
        when(clasificadoRepository.findByIdAndDeletedAtIsNull(clasificadoId)).thenReturn(Optional.of(clasificadoEjemplo));

        // When
        ClasificadoDtos.ClasificadoResponse response = clasificadoService.obtenerClasificadoPorId(clasificadoId, adminId, true);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(clasificadoId.toString());

        verify(clasificadoRepository).findByIdAndDeletedAtIsNull(clasificadoId);
    }

    @Test
    @DisplayName("Debería fallar al obtener clasificado sin permisos")
    void deberiaFallarAlObtenerClasificadoSinPermisos() {
        // Given
        UUID otroUsuarioId = UUID.randomUUID();
        clasificadoEjemplo.setEstado(EstadoClasificado.PENDIENTE_A_CONFIRMAR); // No visible públicamente

        when(clasificadoRepository.findByIdAndDeletedAtIsNull(clasificadoId)).thenReturn(Optional.of(clasificadoEjemplo));

        // When & Then
        assertThatThrownBy(() -> clasificadoService.obtenerClasificadoPorId(clasificadoId, otroUsuarioId, false))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("No tiene permisos para acceder a este clasificado");

        verify(clasificadoRepository).findByIdAndDeletedAtIsNull(clasificadoId);
    }

    @Test
    @DisplayName("Debería actualizar clasificado por propietario")
    void deberiaActualizarClasificadoPorPropietario() {
        // Given
        ClasificadoDtos.UpdateClasificadoRequest request = new ClasificadoDtos.UpdateClasificadoRequest(
            "iPhone 13 Pro Actualizado", "Nueva descripción", new BigDecimal("500000.00"), categoriaId.toString());

        when(clasificadoRepository.findByIdAndDeletedAtIsNull(clasificadoId)).thenReturn(Optional.of(clasificadoEjemplo));
        when(categoriaRepository.findById(categoriaId)).thenReturn(Optional.of(categoriaEjemplo));
        when(clasificadoRepository.save(any(Clasificado.class))).thenReturn(clasificadoEjemplo);

        // When
        ClasificadoDtos.ClasificadoOperationResponse response = clasificadoService.actualizarClasificado(clasificadoId, request, vendedorId);

        // Then
        assertThat(response.isExito()).isTrue();
        assertThat(response.getMensaje()).isEqualTo("Clasificado actualizado exitosamente");

        verify(clasificadoRepository).findByIdAndDeletedAtIsNull(clasificadoId);
        verify(categoriaRepository).findById(categoriaId);
        verify(clasificadoRepository).save(any(Clasificado.class));
    }

    @Test
    @DisplayName("Debería fallar al actualizar clasificado de otro usuario")
    void deberiaFallarAlActualizarClasificadoDeOtroUsuario() {
        // Given
        UUID otroUsuarioId = UUID.randomUUID();
        ClasificadoDtos.UpdateClasificadoRequest request = new ClasificadoDtos.UpdateClasificadoRequest(
            "Nombre Actualizado", "Descripción", new BigDecimal("100000.00"), categoriaId.toString());

        when(clasificadoRepository.findByIdAndDeletedAtIsNull(clasificadoId)).thenReturn(Optional.of(clasificadoEjemplo));

        // When & Then
        assertThatThrownBy(() -> clasificadoService.actualizarClasificado(clasificadoId, request, otroUsuarioId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("No tiene permisos para editar este clasificado");

        verify(clasificadoRepository).findByIdAndDeletedAtIsNull(clasificadoId);
        verify(clasificadoRepository, never()).save(any(Clasificado.class));
    }

    @Test
    @DisplayName("Debería cambiar estado a VENDIDO por propietario")
    void deberiaCambiarEstadoAVendidoPorPropietario() {
        // Given
        ClasificadoDtos.ChangeStatusRequest request = new ClasificadoDtos.ChangeStatusRequest("VENDIDO");

        when(clasificadoRepository.findByIdAndDeletedAtIsNull(clasificadoId)).thenReturn(Optional.of(clasificadoEjemplo));
        when(clasificadoRepository.save(any(Clasificado.class))).thenReturn(clasificadoEjemplo);

        // When
        ClasificadoDtos.ClasificadoOperationResponse response = clasificadoService.cambiarEstadoClasificado(clasificadoId, request, vendedorId);

        // Then
        assertThat(response.isExito()).isTrue();
        assertThat(response.getMensaje()).isEqualTo("Estado del clasificado actualizado exitosamente");

        verify(clasificadoRepository).findByIdAndDeletedAtIsNull(clasificadoId);
        verify(clasificadoRepository).save(argThat(clasificado -> 
            clasificado.getEstado() == EstadoClasificado.VENDIDO));
    }

    @Test
    @DisplayName("Debería cambiar estado a DESACTIVADO por propietario")
    void deberiaCambiarEstadoADesactivadoPorPropietario() {
        // Given
        ClasificadoDtos.ChangeStatusRequest request = new ClasificadoDtos.ChangeStatusRequest("DESACTIVADO");

        when(clasificadoRepository.findByIdAndDeletedAtIsNull(clasificadoId)).thenReturn(Optional.of(clasificadoEjemplo));
        when(clasificadoRepository.save(any(Clasificado.class))).thenReturn(clasificadoEjemplo);

        // When
        ClasificadoDtos.ClasificadoOperationResponse response = clasificadoService.cambiarEstadoClasificado(clasificadoId, request, vendedorId);

        // Then
        assertThat(response.isExito()).isTrue();

        verify(clasificadoRepository).save(argThat(clasificado -> 
            clasificado.getEstado() == EstadoClasificado.DESACTIVADO));
    }

    @Test
    @DisplayName("Debería fallar al cambiar estado con estado inválido")
    void deberiaFallarAlCambiarEstadoConEstadoInvalido() {
        // Given
        ClasificadoDtos.ChangeStatusRequest request = new ClasificadoDtos.ChangeStatusRequest("ACTIVO");

        // When & Then
        assertThatThrownBy(() -> clasificadoService.cambiarEstadoClasificado(clasificadoId, request, vendedorId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Estado no válido para cambio manual: ACTIVO");

        verify(clasificadoRepository, never()).save(any(Clasificado.class));
    }

    @Test
    @DisplayName("Debería fallar al cambiar estado de clasificado de otro usuario")
    void deberiaFallarAlCambiarEstadoDeClasificadoDeOtroUsuario() {
        // Given
        UUID otroUsuarioId = UUID.randomUUID();
        ClasificadoDtos.ChangeStatusRequest request = new ClasificadoDtos.ChangeStatusRequest("VENDIDO");

        when(clasificadoRepository.findByIdAndDeletedAtIsNull(clasificadoId)).thenReturn(Optional.of(clasificadoEjemplo));

        // When & Then
        assertThatThrownBy(() -> clasificadoService.cambiarEstadoClasificado(clasificadoId, request, otroUsuarioId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("No tiene permisos para cambiar el estado de este clasificado");

        verify(clasificadoRepository).findByIdAndDeletedAtIsNull(clasificadoId);
        verify(clasificadoRepository, never()).save(any(Clasificado.class));
    }

    @Test
    @DisplayName("Debería aprobar clasificado pendiente")
    void deberiaAprobarClasificadoPendiente() {
        // Given
        clasificadoEjemplo.setEstado(EstadoClasificado.PENDIENTE_A_CONFIRMAR);

        when(clasificadoRepository.findByIdAndDeletedAtIsNull(clasificadoId)).thenReturn(Optional.of(clasificadoEjemplo));
        when(clasificadoRepository.save(any(Clasificado.class))).thenReturn(clasificadoEjemplo);

        // When
        ClasificadoDtos.ClasificadoOperationResponse response = clasificadoService.aprobarClasificado(clasificadoId);

        // Then
        assertThat(response.isExito()).isTrue();
        assertThat(response.getMensaje()).isEqualTo("Clasificado aprobado exitosamente");

        verify(clasificadoRepository).findByIdAndDeletedAtIsNull(clasificadoId);
        verify(clasificadoRepository).save(argThat(clasificado -> 
            clasificado.getEstado() == EstadoClasificado.ACTIVO));
    }

    @Test
    @DisplayName("Debería fallar al aprobar clasificado que no está pendiente")
    void deberiaFallarAlAprobarClasificadoQueNoEstaPendiente() {
        // Given
        clasificadoEjemplo.setEstado(EstadoClasificado.ACTIVO);

        when(clasificadoRepository.findByIdAndDeletedAtIsNull(clasificadoId)).thenReturn(Optional.of(clasificadoEjemplo));

        // When & Then
        assertThatThrownBy(() -> clasificadoService.aprobarClasificado(clasificadoId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El clasificado no está pendiente de aprobación. Estado actual: ACTIVO");

        verify(clasificadoRepository).findByIdAndDeletedAtIsNull(clasificadoId);
        verify(clasificadoRepository, never()).save(any(Clasificado.class));
    }

    @Test
    @DisplayName("Debería eliminar clasificado por propietario")
    void deberiaEliminarClasificadoPorPropietario() {
        // Given
        when(clasificadoRepository.findByIdAndDeletedAtIsNull(clasificadoId)).thenReturn(Optional.of(clasificadoEjemplo));
        when(clasificadoRepository.save(any(Clasificado.class))).thenReturn(clasificadoEjemplo);

        // When
        ClasificadoDtos.ClasificadoOperationResponse response = clasificadoService.eliminarClasificado(clasificadoId, vendedorId);

        // Then
        assertThat(response.isExito()).isTrue();
        assertThat(response.getMensaje()).isEqualTo("Clasificado eliminado exitosamente");

        verify(clasificadoRepository).findByIdAndDeletedAtIsNull(clasificadoId);
        verify(clasificadoRepository).save(argThat(clasificado -> 
            clasificado.getDeletedAt() != null));
    }

    @Test
    @DisplayName("Debería fallar al eliminar clasificado de otro usuario")
    void deberiaFallarAlEliminarClasificadoDeOtroUsuario() {
        // Given
        UUID otroUsuarioId = UUID.randomUUID();

        when(clasificadoRepository.findByIdAndDeletedAtIsNull(clasificadoId)).thenReturn(Optional.of(clasificadoEjemplo));

        // When & Then
        assertThatThrownBy(() -> clasificadoService.eliminarClasificado(clasificadoId, otroUsuarioId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("No tiene permisos para eliminar este clasificado");

        verify(clasificadoRepository).findByIdAndDeletedAtIsNull(clasificadoId);
        verify(clasificadoRepository, never()).save(any(Clasificado.class));
    }

    @Test
    @DisplayName("Debería obtener clasificados pendientes correctamente")
    void deberiaObtenerClasificadosPendientes() {
        // Given
        clasificadoEjemplo.setEstado(EstadoClasificado.PENDIENTE_A_CONFIRMAR);
        List<Clasificado> clasificados = Arrays.asList(clasificadoEjemplo);
        Page<Clasificado> page = new PageImpl<>(clasificados, PageRequest.of(0, 10), 1);

        when(clasificadoRepository.findAllByEstadoAndDeletedAtIsNull(eq(EstadoClasificado.PENDIENTE_A_CONFIRMAR), any(Pageable.class)))
                .thenReturn(page);

        // When
        ClasificadoDtos.ClasificadoListResponse response = clasificadoService.obtenerClasificadosPendientes(0, 10);

        // Then
        assertThat(response.getClasificados()).hasSize(1);
        assertThat(response.getTotalElementos()).isEqualTo(1);
        assertThat(response.getClasificados().get(0).getEstado()).isEqualTo("PENDIENTE_A_CONFIRMAR");

        verify(clasificadoRepository).findAllByEstadoAndDeletedAtIsNull(eq(EstadoClasificado.PENDIENTE_A_CONFIRMAR), any(Pageable.class));
    }
}
