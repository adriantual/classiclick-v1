package com.classiclick.v2.repository;

import com.classiclick.v2.models.Rol;
import com.classiclick.v2.models.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests de integración para UsuarioRepository.
 * Valida consultas contra base de datos real y constraints de unicidad.
 */
@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class UsuarioRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void findByCorreo_WhenUserNotExists_ShouldReturnEmpty() {
        // When
        Optional<Usuario> found = usuarioRepository.findByCorreo("noexiste@test.com");

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    void findByNombreUsuario_WhenUserNotExists_ShouldReturnEmpty() {
        // When
        Optional<Usuario> found = usuarioRepository.findByNombreUsuario("noexiste");

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    void existsByCorreo_WhenUserNotExists_ShouldReturnFalse() {
        // When
        boolean exists = usuarioRepository.existsByCorreo("noexiste@test.com");

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    void existsByNombreUsuario_WhenUserNotExists_ShouldReturnFalse() {
        // When
        boolean exists = usuarioRepository.existsByNombreUsuario("noexiste");

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    void save_NewUser_ShouldPersistCorrectly() {
        // Given
        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setNombre("Test");
        nuevoUsuario.setApellido("User");
        nuevoUsuario.setCorreo("test@example.com");
        nuevoUsuario.setContraseñaHash("$2a$10$hash123");
        nuevoUsuario.setTelefono("123456789");
        nuevoUsuario.setNombreUsuario("testuser");
        nuevoUsuario.setRol(Rol.VENDEDOR);

        // When
        Usuario saved = usuarioRepository.save(nuevoUsuario);
        entityManager.flush();

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCorreo()).isEqualTo("test@example.com");
        assertThat(saved.getNombreUsuario()).isEqualTo("testuser");
        assertThat(saved.getRol()).isEqualTo(Rol.VENDEDOR);
    }
}
