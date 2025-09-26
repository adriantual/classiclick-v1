package com.classiclick.v2.repository;

import com.classiclick.v2.models.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio para la entidad Usuario.
 * Proporciona métodos de acceso a datos para operaciones de autenticación y gestión de usuarios.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {
    
    /**
     * Busca un usuario por su correo electrónico.
     * 
     * @param correo el correo electrónico del usuario
     * @return Optional con el usuario encontrado o vacío si no existe
     */
    Optional<Usuario> findByCorreo(String correo);
    
    /**
     * Busca un usuario por su nombre de usuario.
     * 
     * @param nombreUsuario el nombre de usuario
     * @return Optional con el usuario encontrado o vacío si no existe
     */
    Optional<Usuario> findByNombreUsuario(String nombreUsuario);
    
    /**
     * Verifica si existe un usuario con el correo electrónico dado.
     * 
     * @param correo el correo electrónico a verificar
     * @return true si existe un usuario con ese correo, false en caso contrario
     */
    boolean existsByCorreo(String correo);
    
    /**
     * Verifica si existe un usuario con el nombre de usuario dado.
     * 
     * @param nombreUsuario el nombre de usuario a verificar
     * @return true si existe un usuario con ese nombre, false en caso contrario
     */
    boolean existsByNombreUsuario(String nombreUsuario);
    
    /**
     * Obtiene todos los usuarios paginados ordenados por fecha de creación.
     * 
     * @param pageable configuración de paginación
     * @return página de usuarios
     */
    Page<Usuario> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
