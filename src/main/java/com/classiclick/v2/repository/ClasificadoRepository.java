package com.classiclick.v2.repository;

import com.classiclick.v2.models.Clasificado;
import com.classiclick.v2.models.EstadoClasificado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio para la entidad Clasificado.
 * Proporciona métodos de acceso a datos para operaciones de gestión de clasificados
 * con soporte para soft-delete y filtros por estado y propietario.
 */
@Repository
public interface ClasificadoRepository extends JpaRepository<Clasificado, UUID> {
    
    /**
     * Busca todos los clasificados activos (no eliminados) con un estado específico.
     * Utilizado para listados públicos y filtros por estado.
     * 
     * @param estado el estado del clasificado
     * @param pageable configuración de paginación
     * @return página de clasificados que cumplen los criterios
     */
    Page<Clasificado> findAllByEstadoAndDeletedAtIsNull(EstadoClasificado estado, Pageable pageable);
    
    /**
     * Busca todos los clasificados de un usuario específico que no han sido eliminados.
     * 
     * @param usuarioId el ID del usuario propietario
     * @param pageable configuración de paginación
     * @return página de clasificados del usuario
     */
    Page<Clasificado> findAllByUsuarioIdAndDeletedAtIsNull(UUID usuarioId, Pageable pageable);
    
    /**
     * Busca todos los clasificados con un estado específico que no han sido eliminados.
     * Utilizado para aprobaciones de administradores.
     * 
     * @param estado el estado del clasificado
     * @return lista de clasificados que cumplen los criterios
     */
    List<Clasificado> findAllByEstadoAndDeletedAtIsNull(EstadoClasificado estado);
    
    /**
     * Verifica si existe un clasificado con el ID dado, perteneciente al usuario especificado
     * y que no ha sido eliminado. Utilizado para validación de ownership.
     * 
     * @param id el ID del clasificado
     * @param usuarioId el ID del usuario propietario
     * @return true si existe y pertenece al usuario, false en caso contrario
     */
    boolean existsByIdAndUsuarioIdAndDeletedAtIsNull(UUID id, UUID usuarioId);
    
    /**
     * Busca un clasificado por su ID que no ha sido eliminado.
     * 
     * @param id el ID del clasificado
     * @return Optional con el clasificado encontrado o vacío si no existe o está eliminado
     */
    Optional<Clasificado> findByIdAndDeletedAtIsNull(UUID id);
    
    /**
     * Cuenta cuántos clasificados activos (no eliminados) tiene un usuario.
     * 
     * @param usuarioId el ID del usuario
     * @return número de clasificados activos del usuario
     */
    long countByUsuarioIdAndDeletedAtIsNull(UUID usuarioId);
    
    /**
     * Busca todos los clasificados activos ordenados por fecha de creación descendente.
     * Utilizado para listados públicos con ordenamiento.
     * 
     * @param pageable configuración de paginación
     * @return página de clasificados activos ordenados
     */
    Page<Clasificado> findAllByDeletedAtIsNullOrderByCreatedAtDesc(Pageable pageable);
    
    /**
     * Busca clasificados activos por categoría.
     * 
     * @param categoriaId el ID de la categoría
     * @param pageable configuración de paginación
     * @return página de clasificados de la categoría especificada
     */
    Page<Clasificado> findAllByCategoriaIdAndDeletedAtIsNullOrderByCreatedAtDesc(UUID categoriaId, Pageable pageable);
    
    /**
     * Cuenta cuántos clasificados activos (no eliminados) tiene una categoría.
     * Utilizado para validar si se puede eliminar una categoría.
     * 
     * @param categoriaId el ID de la categoría
     * @return número de clasificados activos de la categoría
     */
    long countByCategoriaIdAndDeletedAtIsNull(UUID categoriaId);
}
