package com.classiclick.v2.repository;

import com.classiclick.v2.models.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio para la entidad Categoria.
 * Proporciona métodos de acceso a datos para operaciones de gestión de categorías.
 */
@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, UUID> {
    
    /**
     * Busca una categoría por su nombre.
     * 
     * @param nombre el nombre de la categoría
     * @return Optional con la categoría encontrada o vacío si no existe
     */
    Optional<Categoria> findByNombre(String nombre);
    
    /**
     * Verifica si existe una categoría con el nombre dado.
     * 
     * @param nombre el nombre de la categoría a verificar
     * @return true si existe una categoría con ese nombre, false en caso contrario
     */
    boolean existsByNombre(String nombre);
    
    /**
     * Obtiene todas las categorías ordenadas alfabéticamente por nombre.
     * 
     * @return lista de categorías ordenadas por nombre
     */
    List<Categoria> findAllByOrderByNombreAsc();
}
