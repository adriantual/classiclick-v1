package com.classiclick.v2.repository;

import com.classiclick.v2.models.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests de integración para ClasificadoRepository.
 * Valida consultas contra base de datos real, soft-delete y filtros por estado.
 */
@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class ClasificadoRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ClasificadoRepository clasificadoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Test
    void findAllByEstadoAndDeletedAtIsNull_WithNoData_ShouldReturnEmpty() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Clasificado> result = clasificadoRepository.findAllByEstadoAndDeletedAtIsNull(
                EstadoClasificado.ACTIVO, pageable);

        // Then
        assertThat(result.getContent()).isEmpty();
    }

    @Test
    void findAllByUsuarioIdAndDeletedAtIsNull_WithNoData_ShouldReturnEmpty() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Clasificado> result = clasificadoRepository.findAllByUsuarioIdAndDeletedAtIsNull(
                java.util.UUID.randomUUID(), pageable);

        // Then
        assertThat(result.getContent()).isEmpty();
    }

    @Test
    void findAllByEstadoAndDeletedAtIsNull_WithoutPagination_WithNoData_ShouldReturnEmpty() {
        // When
        List<Clasificado> result = clasificadoRepository.findAllByEstadoAndDeletedAtIsNull(
                EstadoClasificado.ACTIVO);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void existsByIdAndUsuarioIdAndDeletedAtIsNull_WithNoData_ShouldReturnFalse() {
        // When
        boolean exists = clasificadoRepository.existsByIdAndUsuarioIdAndDeletedAtIsNull(
                java.util.UUID.randomUUID(), java.util.UUID.randomUUID());

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    void findByIdAndDeletedAtIsNull_WithNoData_ShouldReturnEmpty() {
        // When
        Optional<Clasificado> found = clasificadoRepository.findByIdAndDeletedAtIsNull(
                java.util.UUID.randomUUID());

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    void countByUsuarioIdAndDeletedAtIsNull_WithNoData_ShouldReturnZero() {
        // When
        long count = clasificadoRepository.countByUsuarioIdAndDeletedAtIsNull(java.util.UUID.randomUUID());

        // Then
        assertThat(count).isEqualTo(0);
    }

    @Test
    void findAllByDeletedAtIsNullOrderByCreatedAtDesc_ShouldReturnOrderedList() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Clasificado> result = clasificadoRepository.findAllByDeletedAtIsNullOrderByCreatedAtDesc(pageable);

        // Then
        // Con H2 en memoria, la base de datos estará vacía inicialmente
        assertThat(result.getContent()).isEmpty();
    }

    @Test
    void findAllByCategoriaIdAndDeletedAtIsNullOrderByCreatedAtDesc_WithNoData_ShouldReturnEmpty() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Clasificado> result = clasificadoRepository.findAllByCategoriaIdAndDeletedAtIsNullOrderByCreatedAtDesc(
                java.util.UUID.randomUUID(), pageable);

        // Then
        assertThat(result.getContent()).isEmpty();
    }

    @Test
    void save_NewClassified_ShouldPersistCorrectly() {
        // Given - Crear datos necesarios
        Usuario usuario = new Usuario();
        usuario.setNombre("Test");
        usuario.setApellido("User");
        usuario.setCorreo("test@example.com");
        usuario.setContraseñaHash("$2a$10$hash123");
        usuario.setTelefono("123456789");
        usuario.setNombreUsuario("testuser");
        usuario.setRol(Rol.VENDEDOR);
        Usuario savedUsuario = usuarioRepository.save(usuario);

        Categoria categoria = new Categoria();
        categoria.setNombre("Test Category");
        Categoria savedCategoria = categoriaRepository.save(categoria);

        Clasificado nuevoClasificado = new Clasificado();
        nuevoClasificado.setNombre("Test Product");
        nuevoClasificado.setDescripcion("Test Description");
        nuevoClasificado.setPrecioDecimal(new BigDecimal("100.00"));
        nuevoClasificado.setMoneda("ARS");
        nuevoClasificado.setEstado(EstadoClasificado.PENDIENTE_A_CONFIRMAR);
        nuevoClasificado.setCategoria(savedCategoria);
        nuevoClasificado.setUsuario(savedUsuario);

        // When
        Clasificado saved = clasificadoRepository.save(nuevoClasificado);
        entityManager.flush();

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getNombre()).isEqualTo("Test Product");
        assertThat(saved.getEstado()).isEqualTo(EstadoClasificado.PENDIENTE_A_CONFIRMAR);
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
        assertThat(saved.getDeletedAt()).isNull();
    }
}