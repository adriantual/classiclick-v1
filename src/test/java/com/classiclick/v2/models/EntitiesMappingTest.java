package com.classiclick.v2.models;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test de mapeos básicos de entidades JPA.
 * Valida que las entidades se crean correctamente y los métodos de utilidad funcionan.
 */
class EntitiesMappingTest {

    private Usuario usuario;
    private Categoria categoria;

    @BeforeEach
    void setUp() {
        // Crear usuario de prueba
        usuario = new Usuario();
        usuario.setNombre("Juan");
        usuario.setApellido("Pérez");
        usuario.setCorreo("juan.perez@test.com");
        usuario.setContraseñaHash("$2a$10$hash");
        usuario.setTelefono("123456789");
        usuario.setNombreUsuario("jperez");
        usuario.setRol(Rol.VENDEDOR);

        // Crear categoría de prueba
        categoria = new Categoria();
        categoria.setNombre("Electrodomésticos");
    }

    @Test
    @DisplayName("Debería crear Usuario correctamente")
    void shouldCreateUsuario() {
        // Given - usuario ya creado en setUp

        // When & Then
        assertThat(usuario.getNombre()).isEqualTo("Juan");
        assertThat(usuario.getApellido()).isEqualTo("Pérez");
        assertThat(usuario.getCorreo()).isEqualTo("juan.perez@test.com");
        assertThat(usuario.getNombreUsuario()).isEqualTo("jperez");
        assertThat(usuario.getRol()).isEqualTo(Rol.VENDEDOR);
        assertThat(usuario.getTelefono()).isEqualTo("123456789");
        assertThat(usuario.getContraseñaHash()).isEqualTo("$2a$10$hash");
    }

    @Test
    @DisplayName("Debería crear Categoria correctamente")
    void shouldCreateCategoria() {
        // Given - categoría ya creada en setUp

        // When & Then
        assertThat(categoria.getNombre()).isEqualTo("Electrodomésticos");
    }

    @Test
    @DisplayName("Debería crear Clasificado correctamente")
    void shouldCreateClasificado() {
        // Given
        Clasificado clasificado = new Clasificado();
        clasificado.setNombre("Laptop Dell");
        clasificado.setDescripcion("Laptop Dell en excelente estado");
        clasificado.setPrecioDecimal(new BigDecimal("150000.00"));
        clasificado.setMoneda("ARS");
        clasificado.setEstado(EstadoClasificado.PENDIENTE_A_CONFIRMAR);
        clasificado.setCategoria(categoria);
        clasificado.setUsuario(usuario);

        // When & Then
        assertThat(clasificado.getNombre()).isEqualTo("Laptop Dell");
        assertThat(clasificado.getDescripcion()).isEqualTo("Laptop Dell en excelente estado");
        assertThat(clasificado.getPrecioDecimal()).isEqualTo(new BigDecimal("150000.00"));
        assertThat(clasificado.getMoneda()).isEqualTo("ARS");
        assertThat(clasificado.getEstado()).isEqualTo(EstadoClasificado.PENDIENTE_A_CONFIRMAR);
        assertThat(clasificado.getCategoria()).isEqualTo(categoria);
        assertThat(clasificado.getUsuario()).isEqualTo(usuario);
        assertThat(clasificado.getDeletedAt()).isNull();
    }

    @Test
    @DisplayName("Debería mapear enums correctamente")
    void shouldMapEnumsCorrectly() {
        // Given
        Usuario adminUsuario = new Usuario();
        adminUsuario.setNombre("Admin");
        adminUsuario.setApellido("User");
        adminUsuario.setCorreo("admin@test.com");
        adminUsuario.setContraseñaHash("$2a$10$hash");
        adminUsuario.setNombreUsuario("admin");
        adminUsuario.setRol(Rol.ADMIN);

        Clasificado clasificado = new Clasificado();
        clasificado.setNombre("Test Product");
        clasificado.setDescripcion("Test Description");
        clasificado.setPrecioDecimal(new BigDecimal("1000.00"));
        clasificado.setMoneda("ARS");
        clasificado.setEstado(EstadoClasificado.ACTIVO);
        clasificado.setCategoria(categoria);
        clasificado.setUsuario(adminUsuario);

        // When & Then
        assertThat(adminUsuario.getRol()).isEqualTo(Rol.ADMIN);
        assertThat(clasificado.getEstado()).isEqualTo(EstadoClasificado.ACTIVO);
    }


    @Test
    @DisplayName("Debería implementar soft delete en Clasificado")
    void shouldImplementSoftDelete() {
        // Given
        Clasificado clasificado = new Clasificado();
        clasificado.setNombre("Test Product");
        clasificado.setDescripcion("Test Description");
        clasificado.setPrecioDecimal(new BigDecimal("1000.00"));
        clasificado.setMoneda("ARS");
        clasificado.setEstado(EstadoClasificado.ACTIVO);
        clasificado.setCategoria(categoria);
        clasificado.setUsuario(usuario);

        // When
        clasificado.eliminarLogicamente();

        // Then
        assertThat(clasificado.getDeletedAt()).isNotNull();
        assertThat(clasificado.estaEliminado()).isTrue();
    }

    @Test
    @DisplayName("Debería establecer relaciones correctamente")
    void shouldEstablishRelationshipsCorrectly() {
        // Given
        Clasificado clasificado = new Clasificado();
        clasificado.setNombre("Test Product");
        clasificado.setDescripcion("Test Description");
        clasificado.setPrecioDecimal(new BigDecimal("1000.00"));
        clasificado.setMoneda("ARS");
        clasificado.setEstado(EstadoClasificado.ACTIVO);
        clasificado.setCategoria(categoria);
        clasificado.setUsuario(usuario);

        // When & Then
        assertThat(clasificado.getUsuario()).isEqualTo(usuario);
        assertThat(clasificado.getCategoria()).isEqualTo(categoria);
    }

    @Test
    @DisplayName("Debería validar métodos de utilidad de Usuario")
    void shouldValidateUsuarioUtilityMethods() {
        // Given
        usuario.setRol(Rol.ADMIN);

        // When & Then
        assertThat(usuario.getNombreCompleto()).isEqualTo("Juan Pérez");
        assertThat(usuario.esAdmin()).isTrue();
        assertThat(usuario.esVendedor()).isFalse();

        // Cambiar a VENDEDOR
        usuario.setRol(Rol.VENDEDOR);
        assertThat(usuario.esAdmin()).isFalse();
        assertThat(usuario.esVendedor()).isTrue();
    }

    @Test
    @DisplayName("Debería validar métodos de utilidad de Clasificado")
    void shouldValidateClasificadoUtilityMethods() {
        // Given
        Clasificado clasificado = new Clasificado();
        clasificado.setNombre("Test Product");
        clasificado.setDescripcion("Test Description");
        clasificado.setPrecioDecimal(new BigDecimal("1000.00"));
        clasificado.setMoneda("ARS");
        clasificado.setEstado(EstadoClasificado.ACTIVO);
        clasificado.setCategoria(categoria);
        clasificado.setUsuario(usuario);

        // When & Then
        assertThat(clasificado.estaActivo()).isTrue();
        assertThat(clasificado.estaVendido()).isFalse();
        assertThat(clasificado.estaPendiente()).isFalse();
        assertThat(clasificado.estaDesactivado()).isFalse();
        assertThat(clasificado.estaEliminado()).isFalse();
        assertThat(clasificado.esVisiblePublicamente()).isTrue();
        assertThat(clasificado.getPrecioFormateado()).isEqualTo("$1.000,00 ARS");

        // Probar cambio de estado
        clasificado.marcarComoVendido();
        assertThat(clasificado.estaVendido()).isTrue();
        assertThat(clasificado.esVisiblePublicamente()).isFalse();

        clasificado.desactivar();
        assertThat(clasificado.estaDesactivado()).isTrue();

        clasificado.activar();
        assertThat(clasificado.estaActivo()).isTrue();
    }

    @Test
    @DisplayName("Debería validar métodos de utilidad de Categoria")
    void shouldValidateCategoriaUtilityMethods() {
        // Given
        Clasificado clasificado1 = new Clasificado();
        clasificado1.setNombre("Product 1");
        clasificado1.setDescripcion("Description 1");
        clasificado1.setPrecioDecimal(new BigDecimal("1000.00"));
        clasificado1.setMoneda("ARS");
        clasificado1.setEstado(EstadoClasificado.ACTIVO);
        clasificado1.setCategoria(categoria);
        clasificado1.setUsuario(usuario);

        Clasificado clasificado2 = new Clasificado();
        clasificado2.setNombre("Product 2");
        clasificado2.setDescripcion("Description 2");
        clasificado2.setPrecioDecimal(new BigDecimal("2000.00"));
        clasificado2.setMoneda("ARS");
        clasificado2.setEstado(EstadoClasificado.ACTIVO);
        clasificado2.setCategoria(categoria);
        clasificado2.setUsuario(usuario);

        // Agregar clasificados a la categoría
        categoria.getClasificados().add(clasificado1);
        categoria.getClasificados().add(clasificado2);

        // When & Then
        assertThat(categoria.getCantidadClasificados()).isEqualTo(2);
        assertThat(categoria.tieneClasificados()).isTrue();
    }
}
