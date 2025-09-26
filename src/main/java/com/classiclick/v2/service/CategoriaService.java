package com.classiclick.v2.service;

import com.classiclick.v2.dto.categories.CategoriaDtos;
import com.classiclick.v2.models.Categoria;
import com.classiclick.v2.repository.CategoriaRepository;
import com.classiclick.v2.repository.ClasificadoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Servicio para gestión de categorías.
 * Implementa la lógica de negocio para operaciones CRUD de categorías
 * con validación de unicidad y bloqueo por uso.
 */
@Service
@Transactional
public class CategoriaService {

    private static final Logger logger = LoggerFactory.getLogger(CategoriaService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final CategoriaRepository categoriaRepository;
    private final ClasificadoRepository clasificadoRepository;

    @Autowired
    public CategoriaService(CategoriaRepository categoriaRepository, ClasificadoRepository clasificadoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.clasificadoRepository = clasificadoRepository;
    }

    /**
     * Crea una nueva categoría.
     * Valida que el nombre sea único antes de persistir.
     * 
     * @param request datos de la categoría a crear
     * @return respuesta con la categoría creada
     * @throws IllegalArgumentException si el nombre ya existe
     */
    public CategoriaDtos.CategoriaOperationResponse crearCategoria(CategoriaDtos.CreateCategoriaRequest request) {
        logger.info("Creando nueva categoría: {}", request.getNombre());

        // Validar unicidad del nombre
        if (categoriaRepository.existsByNombre(request.getNombre())) {
            String mensaje = "Ya existe una categoría con el nombre: " + request.getNombre();
            logger.warn(mensaje);
            throw new IllegalArgumentException(mensaje);
        }

        // Crear y persistir la categoría
        Categoria categoria = new Categoria(request.getNombre());
        categoria = categoriaRepository.save(categoria);

        logger.info("Categoría creada exitosamente con ID: {}", categoria.getId());

        // Mapear a DTO de respuesta
        CategoriaDtos.CategoriaResponse response = mapearACategoriaResponse(categoria);
        return new CategoriaDtos.CategoriaOperationResponse(
            "Categoría creada exitosamente", 
            true, 
            response
        );
    }

    /**
     * Obtiene todas las categorías ordenadas alfabéticamente.
     * 
     * @return lista de todas las categorías
     */
    @Transactional(readOnly = true)
    public List<CategoriaDtos.CategoriaResponse> obtenerTodasLasCategorias() {
        logger.info("Obteniendo todas las categorías");
        
        List<Categoria> categorias = categoriaRepository.findAllByOrderByNombreAsc();
        logger.info("Se encontraron {} categorías", categorias.size());
        
        return categorias.stream()
                .map(this::mapearACategoriaResponse)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene una categoría por su ID.
     * 
     * @param id ID de la categoría
     * @return categoría encontrada
     * @throws IllegalArgumentException si no se encuentra la categoría
     */
    @Transactional(readOnly = true)
    public CategoriaDtos.CategoriaResponse obtenerCategoriaPorId(UUID id) {
        logger.info("Obteniendo categoría con ID: {}", id);
        
        Optional<Categoria> categoriaOpt = categoriaRepository.findById(id);
        if (categoriaOpt.isEmpty()) {
            String mensaje = "No se encontró la categoría con ID: " + id;
            logger.warn(mensaje);
            throw new IllegalArgumentException(mensaje);
        }

        Categoria categoria = categoriaOpt.get();
        logger.info("Categoría encontrada: {}", categoria.getNombre());
        
        return mapearACategoriaResponse(categoria);
    }

    /**
     * Actualiza una categoría existente.
     * Valida que el nuevo nombre sea único (si es diferente al actual).
     * 
     * @param id ID de la categoría a actualizar
     * @param request nuevos datos de la categoría
     * @return respuesta con la categoría actualizada
     * @throws IllegalArgumentException si no se encuentra la categoría o el nombre ya existe
     */
    public CategoriaDtos.CategoriaOperationResponse actualizarCategoria(UUID id, CategoriaDtos.UpdateCategoriaRequest request) {
        logger.info("Actualizando categoría con ID: {} a nombre: {}", id, request.getNombre());

        // Buscar la categoría existente
        Optional<Categoria> categoriaOpt = categoriaRepository.findById(id);
        if (categoriaOpt.isEmpty()) {
            String mensaje = "No se encontró la categoría con ID: " + id;
            logger.warn(mensaje);
            throw new IllegalArgumentException(mensaje);
        }

        Categoria categoria = categoriaOpt.get();
        String nombreAnterior = categoria.getNombre();

        // Validar unicidad del nombre solo si es diferente al actual
        if (!nombreAnterior.equals(request.getNombre()) && 
            categoriaRepository.existsByNombre(request.getNombre())) {
            String mensaje = "Ya existe una categoría con el nombre: " + request.getNombre();
            logger.warn(mensaje);
            throw new IllegalArgumentException(mensaje);
        }

        // Actualizar y persistir
        categoria.setNombre(request.getNombre());
        categoria = categoriaRepository.save(categoria);

        logger.info("Categoría actualizada exitosamente. Nombre anterior: {}, nuevo: {}", 
                   nombreAnterior, categoria.getNombre());

        // Mapear a DTO de respuesta
        CategoriaDtos.CategoriaResponse response = mapearACategoriaResponse(categoria);
        return new CategoriaDtos.CategoriaOperationResponse(
            "Categoría actualizada exitosamente", 
            true, 
            response
        );
    }

    /**
     * Elimina una categoría.
     * BLOQUEA la eliminación si la categoría tiene clasificados asociados.
     * 
     * @param id ID de la categoría a eliminar
     * @return respuesta de la operación
     * @throws IllegalArgumentException si no se encuentra la categoría
     * @throws IllegalStateException si la categoría tiene clasificados asociados
     */
    public CategoriaDtos.CategoriaOperationResponse eliminarCategoria(UUID id) {
        logger.info("Eliminando categoría con ID: {}", id);

        // Buscar la categoría existente
        Optional<Categoria> categoriaOpt = categoriaRepository.findById(id);
        if (categoriaOpt.isEmpty()) {
            String mensaje = "No se encontró la categoría con ID: " + id;
            logger.warn(mensaje);
            throw new IllegalArgumentException(mensaje);
        }

        Categoria categoria = categoriaOpt.get();

        // BLOQUEAR eliminación si tiene clasificados asociados
        long cantidadClasificados = clasificadoRepository.countByCategoriaIdAndDeletedAtIsNull(id);
        if (cantidadClasificados > 0) {
            String mensaje = String.format(
                "No se puede eliminar la categoría '%s' porque tiene %d clasificados asociados", 
                categoria.getNombre(), 
                cantidadClasificados
            );
            logger.warn(mensaje);
            throw new IllegalStateException(mensaje);
        }

        // Eliminar la categoría
        categoriaRepository.delete(categoria);
        logger.info("Categoría '{}' eliminada exitosamente", categoria.getNombre());

        return new CategoriaDtos.CategoriaOperationResponse(
            "Categoría eliminada exitosamente", 
            true
        );
    }

    /**
     * Verifica si existe una categoría con el nombre dado.
     * 
     * @param nombre nombre de la categoría a verificar
     * @return true si existe, false en caso contrario
     */
    @Transactional(readOnly = true)
    public boolean existeCategoriaConNombre(String nombre) {
        logger.debug("Verificando existencia de categoría con nombre: {}", nombre);
        return categoriaRepository.existsByNombre(nombre);
    }

    /**
     * Obtiene una categoría por su nombre.
     * 
     * @param nombre nombre de la categoría
     * @return categoría encontrada o null si no existe
     */
    @Transactional(readOnly = true)
    public CategoriaDtos.CategoriaResponse obtenerCategoriaPorNombre(String nombre) {
        logger.info("Obteniendo categoría con nombre: {}", nombre);
        
        Optional<Categoria> categoriaOpt = categoriaRepository.findByNombre(nombre);
        if (categoriaOpt.isEmpty()) {
            String mensaje = "No se encontró la categoría con nombre: " + nombre;
            logger.warn(mensaje);
            throw new IllegalArgumentException(mensaje);
        }

        Categoria categoria = categoriaOpt.get();
        logger.info("Categoría encontrada con ID: {}", categoria.getId());
        
        return mapearACategoriaResponse(categoria);
    }

    /**
     * Mapea una entidad Categoria a su DTO de respuesta.
     * 
     * @param categoria entidad a mapear
     * @return DTO de respuesta
     */
    private CategoriaDtos.CategoriaResponse mapearACategoriaResponse(Categoria categoria) {
        CategoriaDtos.CategoriaResponse response = new CategoriaDtos.CategoriaResponse();
        response.setId(categoria.getId().toString());
        response.setNombre(categoria.getNombre());
        
        if (categoria.getCreatedAt() != null) {
            response.setCreatedAt(categoria.getCreatedAt().format(DATE_FORMATTER));
        }
        
        if (categoria.getUpdatedAt() != null) {
            response.setUpdatedAt(categoria.getUpdatedAt().format(DATE_FORMATTER));
        }

        // Contar clasificados asociados (sin soft delete)
        long cantidadClasificados = clasificadoRepository.countByCategoriaIdAndDeletedAtIsNull(categoria.getId());
        response.setCantidadClasificados(cantidadClasificados);

        return response;
    }
}
