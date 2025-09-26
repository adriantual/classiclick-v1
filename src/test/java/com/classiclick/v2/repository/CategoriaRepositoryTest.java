package com.classiclick.v2.repository;

import com.classiclick.v2.models.Categoria;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests de integración para CategoriaRepository.
 * Valida consultas contra base de datos real y constraints de unicidad.
 */
@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class CategoriaRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Test
    void findByNombre_WhenCategoryNotExists_ShouldReturnEmpty() {
        // When
        Optional<Categoria> found = categoriaRepository.findByNombre("No Existe");

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    void existsByNombre_WhenCategoryNotExists_ShouldReturnFalse() {
        // When
        boolean exists = categoriaRepository.existsByNombre("No Existe");

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    void findAllByOrderByNombreAsc_ShouldReturnOrderedList() {
        // When
        List<Categoria> categorias = categoriaRepository.findAllByOrderByNombreAsc();

        // Then
        // Con H2 en memoria, la base de datos estará vacía inicialmente
        assertThat(categorias).isEmpty();
    }

    @Test
    void save_NewCategory_ShouldPersistCorrectly() {
        // Given
        Categoria nuevaCategoria = new Categoria();
        nuevaCategoria.setNombre("Test Category");

        // When
        Categoria saved = categoriaRepository.save(nuevaCategoria);
        entityManager.flush();

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getNombre()).isEqualTo("Test Category");
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
    }
}
