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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Servicio para gestión de clasificados.
 * Implementa la lógica de negocio para operaciones CRUD de clasificados
 * con validación de ownership, estados y aprobación según roles.
 */
@Service
@Transactional
public class ClasificadoService {

    private static final Logger logger = LoggerFactory.getLogger(ClasificadoService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ClasificadoRepository clasificadoRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;

    @Autowired
    public ClasificadoService(ClasificadoRepository clasificadoRepository, 
                             CategoriaRepository categoriaRepository,
                             UsuarioRepository usuarioRepository) {
        this.clasificadoRepository = clasificadoRepository;
        this.categoriaRepository = categoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Crea un nuevo clasificado.
     * El estado inicial depende del rol del usuario:
     * - VENDEDOR: PENDIENTE_A_CONFIRMAR (necesita aprobación)
     * - ADMIN: ACTIVO (no necesita aprobación)
     * 
     * @param request datos del clasificado a crear
     * @param usuarioId ID del usuario que crea el clasificado
     * @return respuesta con el clasificado creado
     * @throws IllegalArgumentException si no se encuentra la categoría o el usuario
     */
    public ClasificadoDtos.ClasificadoOperationResponse crearClasificado(ClasificadoDtos.CreateClasificadoRequest request, UUID usuarioId) {
        logger.info("Creando nuevo clasificado '{}' para usuario: {}", request.getNombre(), usuarioId);

        // Validar que la categoría existe
        UUID categoriaId = UUID.fromString(request.getCategoriaId());
        Optional<Categoria> categoriaOpt = categoriaRepository.findById(categoriaId);
        if (categoriaOpt.isEmpty()) {
            String mensaje = "No se encontró la categoría con ID: " + categoriaId;
            logger.warn(mensaje);
            throw new IllegalArgumentException(mensaje);
        }

        // Validar que el usuario existe
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);
        if (usuarioOpt.isEmpty()) {
            String mensaje = "No se encontró el usuario con ID: " + usuarioId;
            logger.warn(mensaje);
            throw new IllegalArgumentException(mensaje);
        }

        Categoria categoria = categoriaOpt.get();
        Usuario usuario = usuarioOpt.get();

        // Crear el clasificado
        Clasificado clasificado = new Clasificado(
            request.getNombre(),
            request.getDescripcion(),
            request.getPrecioDecimal(),
            "ARS", // Moneda fija ARS
            categoria,
            usuario
        );

        // Establecer imagen si se proporciona
        if (request.getImagenUrl() != null && !request.getImagenUrl().trim().isEmpty()) {
            clasificado.setImagenUrl(request.getImagenUrl());
        }

        // Determinar estado inicial según el rol del usuario
        if (usuario.getRol() == Rol.ADMIN) {
            clasificado.setEstado(EstadoClasificado.ACTIVO);
            logger.info("Clasificado creado por ADMIN - estado inicial: ACTIVO");
        } else {
            clasificado.setEstado(EstadoClasificado.PENDIENTE_A_CONFIRMAR);
            logger.info("Clasificado creado por VENDEDOR - estado inicial: PENDIENTE_A_CONFIRMAR");
        }

        // Persistir el clasificado
        clasificado = clasificadoRepository.save(clasificado);

        logger.info("Clasificado creado exitosamente con ID: {} y estado: {}", 
                   clasificado.getId(), clasificado.getEstado());

        // Mapear a DTO de respuesta
        ClasificadoDtos.ClasificadoResponse response = mapearAClasificadoResponse(clasificado);
        return new ClasificadoDtos.ClasificadoOperationResponse(
            "Clasificado creado exitosamente", 
            true, 
            response
        );
    }

    /**
     * Obtiene clasificados públicos (solo ACTIVOS y no eliminados).
     * 
     * @param page número de página (0-based)
     * @param size tamaño de página
     * @return página de clasificados públicos
     */
    @Transactional(readOnly = true)
    public ClasificadoDtos.ClasificadoListResponse obtenerClasificadosPublicos(int page, int size) {
        logger.info("Obteniendo clasificados públicos - página: {}, tamaño: {}", page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Clasificado> clasificadosPage = clasificadoRepository.findAllByEstadoAndDeletedAtIsNull(
            EstadoClasificado.ACTIVO, pageable);

        logger.info("Se encontraron {} clasificados públicos en página {}", 
                   clasificadosPage.getTotalElements(), page);

        return mapearAClasificadoListResponse(clasificadosPage);
    }

    /**
     * Obtiene clasificados de un usuario específico (todos los estados, no eliminados).
     * 
     * @param usuarioId ID del usuario propietario
     * @param page número de página (0-based)
     * @param size tamaño de página
     * @return página de clasificados del usuario
     */
    @Transactional(readOnly = true)
    public ClasificadoDtos.ClasificadoListResponse obtenerClasificadosPorUsuario(UUID usuarioId, int page, int size) {
        logger.info("Obteniendo clasificados del usuario: {} - página: {}, tamaño: {}", usuarioId, page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Clasificado> clasificadosPage = clasificadoRepository.findAllByUsuarioIdAndDeletedAtIsNull(usuarioId, pageable);

        logger.info("Se encontraron {} clasificados del usuario {} en página {}", 
                   clasificadosPage.getTotalElements(), usuarioId, page);

        return mapearAClasificadoListResponse(clasificadosPage);
    }

    /**
     * Obtiene clasificados pendientes de aprobación (solo para ADMIN).
     * 
     * @param page número de página (0-based)
     * @param size tamaño de página
     * @return página de clasificados pendientes
     */
    @Transactional(readOnly = true)
    public ClasificadoDtos.ClasificadoListResponse obtenerClasificadosPendientes(int page, int size) {
        logger.info("Obteniendo clasificados pendientes - página: {}, tamaño: {}", page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "createdAt"));
        Page<Clasificado> clasificadosPage = clasificadoRepository.findAllByEstadoAndDeletedAtIsNull(
            EstadoClasificado.PENDIENTE_A_CONFIRMAR, pageable);

        logger.info("Se encontraron {} clasificados pendientes en página {}", 
                   clasificadosPage.getTotalElements(), page);

        return mapearAClasificadoListResponse(clasificadosPage);
    }

    /**
     * Obtiene un clasificado por su ID.
     * Las reglas de visibilidad dependen del contexto:
     * - Público: solo si está ACTIVO y no eliminado
     * - Propietario: puede ver cualquier estado
     * - Admin: puede ver cualquier estado
     * 
     * @param id ID del clasificado
     * @param usuarioId ID del usuario que solicita (null para público)
     * @param esAdmin si el usuario es administrador
     * @return clasificado encontrado
     * @throws IllegalArgumentException si no se encuentra o no tiene permisos
     */
    @Transactional(readOnly = true)
    public ClasificadoDtos.ClasificadoResponse obtenerClasificadoPorId(UUID id, UUID usuarioId, boolean esAdmin) {
        logger.info("Obteniendo clasificado con ID: {} para usuario: {} (admin: {})", id, usuarioId, esAdmin);

        Optional<Clasificado> clasificadoOpt = clasificadoRepository.findByIdAndDeletedAtIsNull(id);
        if (clasificadoOpt.isEmpty()) {
            String mensaje = "No se encontró el clasificado con ID: " + id;
            logger.warn(mensaje);
            throw new IllegalArgumentException(mensaje);
        }

        Clasificado clasificado = clasificadoOpt.get();

        // Validar permisos de acceso
        boolean esPropietario = clasificado.getUsuario().getId().equals(usuarioId);
        boolean esVisiblePublicamente = clasificado.esVisiblePublicamente();

        if (!esPropietario && !esAdmin && !esVisiblePublicamente) {
            String mensaje = "No tiene permisos para acceder a este clasificado";
            logger.warn("Usuario {} intentó acceder a clasificado {} sin permisos", usuarioId, id);
            throw new IllegalArgumentException(mensaje);
        }

        logger.info("Clasificado encontrado: {} (estado: {})", clasificado.getNombre(), clasificado.getEstado());

        return mapearAClasificadoResponse(clasificado);
    }

    /**
     * Actualiza un clasificado existente.
     * Solo el propietario puede editar su clasificado.
     * 
     * @param id ID del clasificado a actualizar
     * @param request nuevos datos del clasificado
     * @param usuarioId ID del usuario que solicita la actualización
     * @return respuesta con el clasificado actualizado
     * @throws IllegalArgumentException si no se encuentra o no es el propietario
     */
    public ClasificadoDtos.ClasificadoOperationResponse actualizarClasificado(UUID id, 
                                                                             ClasificadoDtos.UpdateClasificadoRequest request, 
                                                                             UUID usuarioId) {
        logger.info("Actualizando clasificado con ID: {} por usuario: {}", id, usuarioId);

        // Buscar el clasificado existente
        Optional<Clasificado> clasificadoOpt = clasificadoRepository.findByIdAndDeletedAtIsNull(id);
        if (clasificadoOpt.isEmpty()) {
            String mensaje = "No se encontró el clasificado con ID: " + id;
            logger.warn(mensaje);
            throw new IllegalArgumentException(mensaje);
        }

        Clasificado clasificado = clasificadoOpt.get();

        // Validar ownership - solo el propietario puede editar
        if (!clasificado.getUsuario().getId().equals(usuarioId)) {
            String mensaje = "No tiene permisos para editar este clasificado";
            logger.warn("Usuario {} intentó editar clasificado {} que pertenece a {}", 
                       usuarioId, id, clasificado.getUsuario().getId());
            throw new IllegalArgumentException(mensaje);
        }

        // Validar que la nueva categoría existe
        UUID categoriaId = UUID.fromString(request.getCategoriaId());
        Optional<Categoria> categoriaOpt = categoriaRepository.findById(categoriaId);
        if (categoriaOpt.isEmpty()) {
            String mensaje = "No se encontró la categoría con ID: " + categoriaId;
            logger.warn(mensaje);
            throw new IllegalArgumentException(mensaje);
        }

        // Actualizar los datos
        clasificado.setNombre(request.getNombre());
        clasificado.setDescripcion(request.getDescripcion());
        clasificado.setPrecioDecimal(request.getPrecioDecimal());
        clasificado.setCategoria(categoriaOpt.get());

        if (request.getImagenUrl() != null) {
            clasificado.setImagenUrl(request.getImagenUrl());
        }

        // Persistir los cambios
        clasificado = clasificadoRepository.save(clasificado);

        logger.info("Clasificado actualizado exitosamente: {}", clasificado.getNombre());

        // Mapear a DTO de respuesta
        ClasificadoDtos.ClasificadoResponse response = mapearAClasificadoResponse(clasificado);
        return new ClasificadoDtos.ClasificadoOperationResponse(
            "Clasificado actualizado exitosamente", 
            true, 
            response
        );
    }

    /**
     * Cambia el estado de un clasificado.
     * Solo el propietario puede cambiar el estado a VENDIDO o DESACTIVADO.
     * 
     * @param id ID del clasificado
     * @param request nuevo estado
     * @param usuarioId ID del usuario que solicita el cambio
     * @return respuesta de la operación
     * @throws IllegalArgumentException si no se encuentra, no es el propietario o el estado no es válido
     */
    public ClasificadoDtos.ClasificadoOperationResponse cambiarEstadoClasificado(UUID id, 
                                                                                ClasificadoDtos.ChangeStatusRequest request, 
                                                                                UUID usuarioId) {
        logger.info("Cambiando estado del clasificado {} a {} por usuario: {}", id, request.getEstado(), usuarioId);

        // Validar que el estado es válido para cambio manual
        if (!request.esEstadoValidoParaCambio()) {
            String mensaje = "Estado no válido para cambio manual: " + request.getEstado();
            logger.warn(mensaje);
            throw new IllegalArgumentException(mensaje);
        }

        // Buscar el clasificado existente
        Optional<Clasificado> clasificadoOpt = clasificadoRepository.findByIdAndDeletedAtIsNull(id);
        if (clasificadoOpt.isEmpty()) {
            String mensaje = "No se encontró el clasificado con ID: " + id;
            logger.warn(mensaje);
            throw new IllegalArgumentException(mensaje);
        }

        Clasificado clasificado = clasificadoOpt.get();

        // Validar ownership - solo el propietario puede cambiar el estado
        if (!clasificado.getUsuario().getId().equals(usuarioId)) {
            String mensaje = "No tiene permisos para cambiar el estado de este clasificado";
            logger.warn("Usuario {} intentó cambiar estado de clasificado {} que pertenece a {}", 
                       usuarioId, id, clasificado.getUsuario().getId());
            throw new IllegalArgumentException(mensaje);
        }

        // Cambiar el estado
        EstadoClasificado nuevoEstado = EstadoClasificado.valueOf(request.getEstado());
        clasificado.setEstado(nuevoEstado);

        // Persistir los cambios
        clasificado = clasificadoRepository.save(clasificado);

        logger.info("Estado del clasificado {} cambiado exitosamente a {}", 
                   clasificado.getNombre(), nuevoEstado);

        // Mapear a DTO de respuesta
        ClasificadoDtos.ClasificadoResponse response = mapearAClasificadoResponse(clasificado);
        return new ClasificadoDtos.ClasificadoOperationResponse(
            "Estado del clasificado actualizado exitosamente", 
            true, 
            response
        );
    }

    /**
     * Aprueba un clasificado pendiente (solo para ADMIN).
     * Cambia el estado de PENDIENTE_A_CONFIRMAR a ACTIVO.
     * 
     * @param id ID del clasificado a aprobar
     * @return respuesta de la operación
     * @throws IllegalArgumentException si no se encuentra o no está pendiente
     */
    public ClasificadoDtos.ClasificadoOperationResponse aprobarClasificado(UUID id) {
        logger.info("Aprobando clasificado con ID: {}", id);

        // Buscar el clasificado existente
        Optional<Clasificado> clasificadoOpt = clasificadoRepository.findByIdAndDeletedAtIsNull(id);
        if (clasificadoOpt.isEmpty()) {
            String mensaje = "No se encontró el clasificado con ID: " + id;
            logger.warn(mensaje);
            throw new IllegalArgumentException(mensaje);
        }

        Clasificado clasificado = clasificadoOpt.get();

        // Validar que está pendiente de aprobación
        if (!clasificado.estaPendiente()) {
            String mensaje = "El clasificado no está pendiente de aprobación. Estado actual: " + clasificado.getEstado();
            logger.warn(mensaje);
            throw new IllegalArgumentException(mensaje);
        }

        // Aprobar el clasificado
        clasificado.activar();

        // Persistir los cambios
        clasificado = clasificadoRepository.save(clasificado);

        logger.info("Clasificado '{}' aprobado exitosamente", clasificado.getNombre());

        // Mapear a DTO de respuesta
        ClasificadoDtos.ClasificadoResponse response = mapearAClasificadoResponse(clasificado);
        return new ClasificadoDtos.ClasificadoOperationResponse(
            "Clasificado aprobado exitosamente", 
            true, 
            response
        );
    }

    /**
     * Elimina un clasificado (soft delete).
     * Solo el propietario puede eliminar su clasificado.
     * 
     * @param id ID del clasificado a eliminar
     * @param usuarioId ID del usuario que solicita la eliminación
     * @return respuesta de la operación
     * @throws IllegalArgumentException si no se encuentra o no es el propietario
     */
    public ClasificadoDtos.ClasificadoOperationResponse eliminarClasificado(UUID id, UUID usuarioId) {
        logger.info("Eliminando clasificado con ID: {} por usuario: {}", id, usuarioId);

        // Buscar el clasificado existente
        Optional<Clasificado> clasificadoOpt = clasificadoRepository.findByIdAndDeletedAtIsNull(id);
        if (clasificadoOpt.isEmpty()) {
            String mensaje = "No se encontró el clasificado con ID: " + id;
            logger.warn(mensaje);
            throw new IllegalArgumentException(mensaje);
        }

        Clasificado clasificado = clasificadoOpt.get();

        // Validar ownership - solo el propietario puede eliminar
        if (!clasificado.getUsuario().getId().equals(usuarioId)) {
            String mensaje = "No tiene permisos para eliminar este clasificado";
            logger.warn("Usuario {} intentó eliminar clasificado {} que pertenece a {}", 
                       usuarioId, id, clasificado.getUsuario().getId());
            throw new IllegalArgumentException(mensaje);
        }

        // Eliminar lógicamente
        clasificado.eliminarLogicamente();

        // Persistir los cambios
        clasificado = clasificadoRepository.save(clasificado);

        logger.info("Clasificado '{}' eliminado exitosamente", clasificado.getNombre());

        return new ClasificadoDtos.ClasificadoOperationResponse(
            "Clasificado eliminado exitosamente", 
            true
        );
    }

    /**
     * Actualiza la URL de imagen de un clasificado.
     * Solo el propietario puede actualizar la imagen de su clasificado.
     * 
     * @param clasificadoId ID del clasificado
     * @param imageUrl nueva URL de imagen
     * @throws IllegalArgumentException si el clasificado no existe
     * @throws SecurityException si el usuario no es propietario
     */
    public void updateImageUrl(UUID clasificadoId, String imageUrl) {
        logger.info("Actualizando URL de imagen para clasificado: {}", clasificadoId);
        
        Optional<Clasificado> clasificadoOpt = clasificadoRepository.findByIdAndDeletedAtIsNull(clasificadoId);
        if (clasificadoOpt.isEmpty()) {
            logger.warn("Clasificado no encontrado para actualización de imagen: {}", clasificadoId);
            throw new IllegalArgumentException("Clasificado no encontrado");
        }
        
        Clasificado clasificado = clasificadoOpt.get();
        
        // Actualizar URL de imagen
        clasificado.setImagenUrl(imageUrl);
        clasificadoRepository.save(clasificado);
        
        logger.info("URL de imagen actualizada exitosamente para clasificado '{}': {}", 
                   clasificado.getNombre(), imageUrl);
    }

    /**
     * Mapea una entidad Clasificado a su DTO de respuesta completa.
     * 
     * @param clasificado entidad a mapear
     * @return DTO de respuesta
     */
    private ClasificadoDtos.ClasificadoResponse mapearAClasificadoResponse(Clasificado clasificado) {
        ClasificadoDtos.ClasificadoResponse response = new ClasificadoDtos.ClasificadoResponse();
        response.setId(clasificado.getId().toString());
        response.setNombre(clasificado.getNombre());
        response.setDescripcion(clasificado.getDescripcion());
        response.setPrecioDecimal(clasificado.getPrecioDecimal());
        response.setMoneda(clasificado.getMoneda());
        response.setImagenUrl(clasificado.getImagenUrl());
        response.setEstado(clasificado.getEstado().toString());
        response.setCategoriaId(clasificado.getCategoria().getId().toString());
        response.setUsuarioId(clasificado.getUsuario().getId().toString());

        if (clasificado.getCreatedAt() != null) {
            response.setCreatedAt(clasificado.getCreatedAt().format(DATE_FORMATTER));
        }

        if (clasificado.getUpdatedAt() != null) {
            response.setUpdatedAt(clasificado.getUpdatedAt().format(DATE_FORMATTER));
        }

        if (clasificado.getDeletedAt() != null) {
            response.setDeletedAt(clasificado.getDeletedAt().format(DATE_FORMATTER));
        }

        return response;
    }

    /**
     * Mapea una página de entidades Clasificado a su DTO de listado.
     * 
     * @param clasificadosPage página de clasificados
     * @return DTO de listado
     */
    private ClasificadoDtos.ClasificadoListResponse mapearAClasificadoListResponse(Page<Clasificado> clasificadosPage) {
        List<ClasificadoDtos.ClasificadoSummaryResponse> clasificados = clasificadosPage.getContent()
                .stream()
                .map(this::mapearAClasificadoSummaryResponse)
                .collect(Collectors.toList());

        return new ClasificadoDtos.ClasificadoListResponse(
            clasificados,
            (int) clasificadosPage.getTotalElements(),
            clasificadosPage.getTotalPages(),
            clasificadosPage.getNumber(),
            clasificadosPage.getSize(),
            clasificadosPage.isFirst(),
            clasificadosPage.isLast()
        );
    }

    /**
     * Mapea una entidad Clasificado a su DTO de resumen para listados.
     * 
     * @param clasificado entidad a mapear
     * @return DTO de resumen
     */
    private ClasificadoDtos.ClasificadoSummaryResponse mapearAClasificadoSummaryResponse(Clasificado clasificado) {
        ClasificadoDtos.ClasificadoSummaryResponse response = new ClasificadoDtos.ClasificadoSummaryResponse();
        response.setId(clasificado.getId().toString());
        response.setNombre(clasificado.getNombre());
        response.setPrecioDecimal(clasificado.getPrecioDecimal());
        response.setMoneda(clasificado.getMoneda());
        response.setImagenUrl(clasificado.getImagenUrl());
        response.setEstado(clasificado.getEstado().toString());
        response.setCategoriaId(clasificado.getCategoria().getId().toString());
        response.setCategoriaNombre(clasificado.getCategoria().getNombre());
        response.setUsuarioId(clasificado.getUsuario().getId().toString());
        response.setUsuarioNombre(clasificado.getUsuario().getNombreCompleto());

        if (clasificado.getCreatedAt() != null) {
            response.setCreatedAt(clasificado.getCreatedAt().format(DATE_FORMATTER));
        }

        return response;
    }
}
