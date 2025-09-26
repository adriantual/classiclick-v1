package com.classiclick.v2.images;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Servicio para manejo de imágenes de clasificados.
 * Valida tipo, tamaño y guarda archivos en disco con nombres únicos.
 */
@Service
public class ImageService {

    private static final Logger logger = LoggerFactory.getLogger(ImageService.class);

    @Value("${storage.images.root:/uploads/classifieds}")
    private String imagesRootPath;

    // Tipos MIME permitidos
    private static final List<String> ALLOWED_MIME_TYPES = Arrays.asList(
            "image/jpeg",
            "image/jpg", 
            "image/png"
    );

    // Tamaño máximo en bytes (2MB)
    private static final long MAX_FILE_SIZE = 2 * 1024 * 1024;

    /**
     * Guarda una imagen de clasificado en disco y retorna la URL pública.
     * 
     * @param file archivo de imagen a guardar
     * @param clasificadoId ID del clasificado al que pertenece la imagen
     * @return URL pública donde se puede acceder a la imagen
     * @throws IllegalArgumentException si el archivo no cumple las validaciones
     * @throws IOException si ocurre error al escribir el archivo
     */
    public String saveImage(MultipartFile file, UUID clasificadoId) throws IOException {
        logger.info("Iniciando guardado de imagen para clasificado ID: {}", clasificadoId);

        // Validar archivo
        validateImageFile(file);

        // Crear directorio del clasificado si no existe
        Path clasificadoDir = Paths.get(imagesRootPath, clasificadoId.toString());
        Files.createDirectories(clasificadoDir);

        // Generar nombre único para el archivo
        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename);
        String uniqueFilename = UUID.randomUUID().toString() + "." + extension;

        // Ruta completa del archivo
        Path filePath = clasificadoDir.resolve(uniqueFilename);

        // Guardar archivo en disco
        Files.copy(file.getInputStream(), filePath);

        // Generar URL pública
        String publicUrl = "/public/images/classifieds/" + clasificadoId + "/" + uniqueFilename;

        logger.info("Imagen guardada exitosamente: {} -> URL pública: {}", filePath, publicUrl);

        return publicUrl;
    }

    /**
     * Valida que el archivo cumpla con los requisitos de imagen.
     * 
     * @param file archivo a validar
     * @throws IllegalArgumentException si el archivo no cumple las validaciones
     */
    private void validateImageFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("El archivo de imagen no puede estar vacío");
        }

        // Validar tamaño
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                String.format("El archivo es demasiado grande. Máximo permitido: %d MB, recibido: %.2f MB",
                    MAX_FILE_SIZE / (1024 * 1024), file.getSize() / (1024.0 * 1024.0))
            );
        }

        // Validar tipo MIME
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException(
                String.format("Tipo de archivo no permitido: %s. Tipos permitidos: %s", 
                    contentType, ALLOWED_MIME_TYPES)
            );
        }

        // Validar extensión
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !isValidImageExtension(originalFilename)) {
            throw new IllegalArgumentException(
                String.format("Extensión de archivo no válida: %s. Extensiones permitidas: .jpg, .jpeg, .png", 
                    originalFilename)
            );
        }

        logger.debug("Validación de imagen exitosa: {} ({} bytes, tipo: {})", 
            originalFilename, file.getSize(), contentType);
    }

    /**
     * Obtiene la extensión de un archivo.
     * 
     * @param filename nombre del archivo
     * @return extensión (sin el punto)
     */
    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            throw new IllegalArgumentException("El archivo debe tener una extensión válida");
        }
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }

    /**
     * Valida que la extensión del archivo sea válida para imágenes.
     * 
     * @param filename nombre del archivo
     * @return true si la extensión es válida
     */
    private boolean isValidImageExtension(String filename) {
        String extension = getFileExtension(filename);
        return Arrays.asList("jpg", "jpeg", "png").contains(extension);
    }

    /**
     * Elimina una imagen del disco.
     * 
     * @param imageUrl URL pública de la imagen a eliminar
     * @return true si la imagen fue eliminada exitosamente
     */
    public boolean deleteImage(String imageUrl) {
        try {
            if (imageUrl == null || !imageUrl.startsWith("/public/images/classifieds/")) {
                logger.warn("URL de imagen inválida para eliminación: {}", imageUrl);
                return false;
            }

            // Convertir URL pública a ruta física
            String relativePath = imageUrl.substring("/public/images/".length());
            Path filePath = Paths.get(imagesRootPath, relativePath);

            if (Files.exists(filePath)) {
                Files.delete(filePath);
                logger.info("Imagen eliminada exitosamente: {}", filePath);
                return true;
            } else {
                logger.warn("Imagen no encontrada para eliminación: {}", filePath);
                return false;
            }
        } catch (IOException e) {
            logger.error("Error al eliminar imagen: {}", imageUrl, e);
            return false;
        }
    }

    /**
     * Verifica si una URL de imagen es válida.
     * 
     * @param imageUrl URL a verificar
     * @return true si la URL es válida
     */
    public boolean isValidImageUrl(String imageUrl) {
        return imageUrl != null && 
               imageUrl.startsWith("/public/images/classifieds/") && 
               (imageUrl.endsWith(".jpg") || imageUrl.endsWith(".jpeg") || imageUrl.endsWith(".png"));
    }
}

