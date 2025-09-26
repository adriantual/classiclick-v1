package com.classiclick.v2.service;

import com.classiclick.v2.dto.users.UserDtos;
import com.classiclick.v2.models.Rol;
import com.classiclick.v2.models.Usuario;
import com.classiclick.v2.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Servicio para gestión de perfil de usuario.
 * Implementa la lógica de negocio para operaciones de perfil de usuario
 * con validación de ownership y seguridad en cambio de contraseñas.
 */
@Service
@Transactional
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Obtiene el perfil completo de un usuario.
     * Solo el propio usuario puede ver su perfil.
     * 
     * @param usuarioId ID del usuario del cual obtener el perfil
     * @return perfil completo del usuario
     * @throws IllegalArgumentException si no se encuentra el usuario
     */
    @Transactional(readOnly = true)
    public UserDtos.UserProfileResponse obtenerPerfilUsuario(UUID usuarioId) {
        logger.info("Obteniendo perfil del usuario: {}", usuarioId);

        Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);
        if (usuarioOpt.isEmpty()) {
            String mensaje = "No se encontró el usuario con ID: " + usuarioId;
            logger.warn(mensaje);
            throw new IllegalArgumentException(mensaje);
        }

        Usuario usuario = usuarioOpt.get();
        logger.info("Perfil encontrado para usuario: {} ({})", usuario.getNombreUsuario(), usuario.getNombreCompleto());

        return mapearAUserProfileResponse(usuario);
    }

    /**
     * Actualiza el perfil de un usuario.
     * Solo el propio usuario puede actualizar su perfil.
     * Valida unicidad de correo y nombre de usuario.
     * 
     * @param usuarioId ID del usuario a actualizar
     * @param request datos actualizados del perfil
     * @return respuesta de la operación con el perfil actualizado
     * @throws IllegalArgumentException si no se encuentra el usuario, no es el propietario, o hay conflictos de unicidad
     */
    public UserDtos.UpdateResponse actualizarPerfilUsuario(UUID usuarioId, UserDtos.UpdateUserRequest request) {
        logger.info("Actualizando perfil del usuario: {}", usuarioId);

        // Buscar el usuario existente
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);
        if (usuarioOpt.isEmpty()) {
            String mensaje = "No se encontró el usuario con ID: " + usuarioId;
            logger.warn(mensaje);
            throw new IllegalArgumentException(mensaje);
        }

        Usuario usuario = usuarioOpt.get();

        // Validar unicidad de correo (si cambió)
        if (!usuario.getCorreo().equals(request.getCorreo())) {
            if (usuarioRepository.existsByCorreo(request.getCorreo())) {
                String mensaje = "El correo ya está registrado por otro usuario";
                logger.warn("Usuario {} intentó usar correo ya existente: {}", usuarioId, request.getCorreo());
                throw new IllegalArgumentException(mensaje);
            }
        }

        // Validar unicidad de nombre de usuario (si cambió)
        if (!usuario.getNombreUsuario().equals(request.getNombreUsuario())) {
            if (usuarioRepository.existsByNombreUsuario(request.getNombreUsuario())) {
                String mensaje = "El nombre de usuario ya está en uso por otro usuario";
                logger.warn("Usuario {} intentó usar nombre de usuario ya existente: {}", usuarioId, request.getNombreUsuario());
                throw new IllegalArgumentException(mensaje);
            }
        }

        // Actualizar los datos del usuario
        usuario.setNombre(request.getNombre());
        usuario.setApellido(request.getApellido());
        usuario.setCorreo(request.getCorreo());
        usuario.setTelefono(request.getTelefono());
        usuario.setNombreUsuario(request.getNombreUsuario());

        // Persistir los cambios
        usuario = usuarioRepository.save(usuario);

        logger.info("Perfil actualizado exitosamente para usuario: {} ({})", 
                   usuario.getNombreUsuario(), usuario.getNombreCompleto());

        return new UserDtos.UpdateResponse("Perfil actualizado exitosamente", true);
    }

    /**
     * Cambia la contraseña de un usuario.
     * Valida que la contraseña actual sea correcta y que la nueva contraseña
     * sea diferente a la actual.
     * 
     * @param usuarioId ID del usuario que cambia la contraseña
     * @param request datos del cambio de contraseña
     * @return respuesta de la operación
     * @throws IllegalArgumentException si no se encuentra el usuario, la contraseña actual es incorrecta, 
     *                                  las contraseñas no coinciden, o la nueva contraseña es igual a la actual
     */
    public UserDtos.UpdateResponse cambiarContraseña(UUID usuarioId, UserDtos.ChangePasswordRequest request) {
        logger.info("Cambiando contraseña del usuario: {}", usuarioId);

        // Validar que las contraseñas coincidan
        if (!request.contraseñasCoinciden()) {
            String mensaje = "La nueva contraseña y su confirmación no coinciden";
            logger.warn("Usuario {} intentó cambiar contraseña con confirmación incorrecta", usuarioId);
            throw new IllegalArgumentException(mensaje);
        }

        // Validar que la nueva contraseña sea diferente a la actual
        if (!request.contraseñaCambiada()) {
            String mensaje = "La nueva contraseña debe ser diferente a la contraseña actual";
            logger.warn("Usuario {} intentó usar la misma contraseña", usuarioId);
            throw new IllegalArgumentException(mensaje);
        }

        // Buscar el usuario existente
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);
        if (usuarioOpt.isEmpty()) {
            String mensaje = "No se encontró el usuario con ID: " + usuarioId;
            logger.warn(mensaje);
            throw new IllegalArgumentException(mensaje);
        }

        Usuario usuario = usuarioOpt.get();

        // Validar que la contraseña actual sea correcta
        if (!passwordEncoder.matches(request.getContraseñaActual(), usuario.getContraseñaHash())) {
            String mensaje = "La contraseña actual es incorrecta";
            logger.warn("Usuario {} intentó cambiar contraseña con contraseña actual incorrecta", usuarioId);
            throw new IllegalArgumentException(mensaje);
        }

        // Generar hash de la nueva contraseña
        String nuevaContraseñaHash = passwordEncoder.encode(request.getNuevaContraseña());

        // Actualizar la contraseña
        usuario.setContraseñaHash(nuevaContraseñaHash);

        // Persistir los cambios
        usuario = usuarioRepository.save(usuario);

        logger.info("Contraseña cambiada exitosamente para usuario: {}", usuario.getNombreUsuario());

        return new UserDtos.UpdateResponse("Contraseña cambiada exitosamente", true);
    }

    /**
     * Verifica si un usuario existe por su ID.
     * 
     * @param usuarioId ID del usuario a verificar
     * @return true si el usuario existe, false en caso contrario
     */
    @Transactional(readOnly = true)
    public boolean existeUsuario(UUID usuarioId) {
        logger.debug("Verificando existencia del usuario: {}", usuarioId);
        return usuarioRepository.existsById(usuarioId);
    }

    /**
     * Obtiene un usuario por su ID (método interno para uso del servicio).
     * 
     * @param usuarioId ID del usuario
     * @return usuario encontrado
     * @throws IllegalArgumentException si no se encuentra el usuario
     */
    @Transactional(readOnly = true)
    public Usuario obtenerUsuarioPorId(UUID usuarioId) {
        logger.debug("Obteniendo usuario por ID: {}", usuarioId);

        Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);
        if (usuarioOpt.isEmpty()) {
            String mensaje = "No se encontró el usuario con ID: " + usuarioId;
            logger.warn(mensaje);
            throw new IllegalArgumentException(mensaje);
        }

        return usuarioOpt.get();
    }

    /**
     * Mapea una entidad Usuario a su DTO de respuesta de perfil.
     * 
     * @param usuario entidad a mapear
     * @return DTO de respuesta de perfil
     */
    private UserDtos.UserProfileResponse mapearAUserProfileResponse(Usuario usuario) {
        UserDtos.UserProfileResponse response = new UserDtos.UserProfileResponse();
        response.setId(usuario.getId().toString());
        response.setNombre(usuario.getNombre());
        response.setApellido(usuario.getApellido());
        response.setCorreo(usuario.getCorreo());
        response.setTelefono(usuario.getTelefono());
        response.setNombreUsuario(usuario.getNombreUsuario());
        response.setRol(usuario.getRol().toString());
        response.setNombreCompleto(usuario.getNombreCompleto());

        if (usuario.getCreatedAt() != null) {
            response.setCreatedAt(usuario.getCreatedAt().format(DATE_FORMATTER));
        }

        if (usuario.getUpdatedAt() != null) {
            response.setUpdatedAt(usuario.getUpdatedAt().format(DATE_FORMATTER));
        }

        return response;
    }

    /**
     * Obtiene una lista paginada de todos los usuarios.
     * Solo accesible para administradores.
     * 
     * @param page número de página (0-based)
     * @param size tamaño de página
     * @return lista paginada de usuarios
     */
    @Transactional(readOnly = true)
    public UserDtos.UserListResponse obtenerTodosLosUsuarios(int page, int size) {
        logger.info("Obteniendo lista de usuarios - página: {}, tamaño: {}", page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<Usuario> usuariosPage = usuarioRepository.findAllByOrderByCreatedAtDesc(pageable);

        List<UserDtos.UserSummaryResponse> usuarios = usuariosPage.getContent().stream()
                .map(this::mapearAUserSummaryResponse)
                .collect(Collectors.toList());

        UserDtos.UserListResponse response = new UserDtos.UserListResponse(
                usuarios,
                usuariosPage.getTotalElements(),
                usuariosPage.getTotalPages(),
                usuariosPage.getNumber(),
                usuariosPage.getSize(),
                usuariosPage.isFirst(),
                usuariosPage.isLast()
        );

        logger.info("Se retornaron {} usuarios en página {}", response.getTotalElementos(), page);
        return response;
    }

    /**
     * Cambia el rol de un usuario.
     * Solo accesible para administradores.
     * 
     * @param usuarioId ID del usuario a modificar
     * @param request datos del cambio de rol
     * @return respuesta de la operación
     * @throws IllegalArgumentException si no se encuentra el usuario o el rol es inválido
     */
    public UserDtos.UpdateResponse cambiarRolUsuario(UUID usuarioId, UserDtos.ChangeRoleRequest request) {
        logger.info("Cambiando rol del usuario {} a {}", usuarioId, request.getRol());

        // Validar que el rol sea válido
        Rol nuevoRol;
        try {
            nuevoRol = Rol.valueOf(request.getRol().toUpperCase());
        } catch (IllegalArgumentException e) {
            String mensaje = "Rol inválido: " + request.getRol() + ". Roles válidos: VENDEDOR, ADMIN";
            logger.warn(mensaje);
            throw new IllegalArgumentException(mensaje);
        }

        // Buscar el usuario existente
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);
        if (usuarioOpt.isEmpty()) {
            String mensaje = "No se encontró el usuario con ID: " + usuarioId;
            logger.warn(mensaje);
            throw new IllegalArgumentException(mensaje);
        }

        Usuario usuario = usuarioOpt.get();
        Rol rolAnterior = usuario.getRol();

        // Validar que no se esté cambiando al mismo rol
        if (rolAnterior.equals(nuevoRol)) {
            String mensaje = "El usuario ya tiene el rol " + nuevoRol;
            logger.warn("Usuario {} ya tiene el rol {}", usuarioId, nuevoRol);
            throw new IllegalArgumentException(mensaje);
        }

        // Actualizar el rol
        usuario.setRol(nuevoRol);

        // Persistir los cambios
        usuario = usuarioRepository.save(usuario);

        logger.info("Rol cambiado exitosamente para usuario {}: {} → {}", 
                   usuario.getNombreUsuario(), rolAnterior, nuevoRol);

        return new UserDtos.UpdateResponse(
                "Rol cambiado exitosamente de " + rolAnterior + " a " + nuevoRol, true);
    }

    /**
     * Mapea una entidad Usuario a su DTO de resumen para listados.
     * 
     * @param usuario entidad a mapear
     * @return DTO de resumen de usuario
     */
    private UserDtos.UserSummaryResponse mapearAUserSummaryResponse(Usuario usuario) {
        UserDtos.UserSummaryResponse response = new UserDtos.UserSummaryResponse();
        response.setId(usuario.getId().toString());
        response.setNombre(usuario.getNombre());
        response.setApellido(usuario.getApellido());
        response.setCorreo(usuario.getCorreo());
        response.setNombreUsuario(usuario.getNombreUsuario());
        response.setRol(usuario.getRol().toString());
        response.setNombreCompleto(usuario.getNombreCompleto());

        if (usuario.getCreatedAt() != null) {
            response.setCreatedAt(usuario.getCreatedAt().format(DATE_FORMATTER));
        }

        return response;
    }
}
