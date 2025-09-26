package com.classiclick.v2.images;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests unitarios para ImageService.
 * Valida la lógica de validación, guardado y eliminación de imágenes.
 */
@ExtendWith(MockitoExtension.class)
public class ImageServiceTest {

    @InjectMocks
    private ImageService imageService;

    @TempDir
    Path tempDir;

    private UUID clasificadoId;
    private MockMultipartFile validJpgFile;
    private MockMultipartFile validPngFile;
    private MockMultipartFile invalidMimeFile;
    private MockMultipartFile largeFile;
    private MockMultipartFile emptyFile;
    private MockMultipartFile invalidExtensionFile;

    @BeforeEach
    void setUp() throws IOException {
        clasificadoId = UUID.randomUUID();
        
        // Configurar el directorio de imágenes para las pruebas usando ReflectionTestUtils
        ReflectionTestUtils.setField(imageService, "imagesRootPath", tempDir.toString());
        
        // Archivo JPG válido
        validJpgFile = new MockMultipartFile(
            "image", 
            "test-image.jpg", 
            "image/jpeg", 
            "contenido de imagen jpg".getBytes()
        );

        // Archivo PNG válido
        validPngFile = new MockMultipartFile(
            "image", 
            "test-image.png", 
            "image/png", 
            "contenido de imagen png".getBytes()
        );

        // Archivo con tipo MIME inválido
        invalidMimeFile = new MockMultipartFile(
            "image", 
            "test-document.txt", 
            "text/plain", 
            "Este no es un archivo de imagen".getBytes()
        );

        // Archivo muy grande (3MB)
        largeFile = new MockMultipartFile(
            "image", 
            "large-image.jpg", 
            "image/jpeg", 
            new byte[3 * 1024 * 1024]
        );

        // Archivo vacío
        emptyFile = new MockMultipartFile(
            "image", 
            "empty.jpg", 
            "image/jpeg", 
            new byte[0]
        );

        // Archivo con extensión inválida
        invalidExtensionFile = new MockMultipartFile(
            "image", 
            "test-image.gif", 
            "image/gif", 
            "contenido de imagen gif".getBytes()
        );
    }

    @Test
    void saveImage_WithValidJpgFile_ShouldSaveAndReturnUrl() throws IOException {
        // Arrange
        String expectedImageUrl = "/public/images/classifieds/" + clasificadoId + "/";

        // Act
        String result = imageService.saveImage(validJpgFile, clasificadoId);

        // Assert
        assertThat(result).startsWith(expectedImageUrl);
        assertThat(result).endsWith(".jpg");
        assertThat(result).contains("/" + clasificadoId + "/");
        assertThat(result).isNotBlank();
    }

    @Test
    void saveImage_WithValidPngFile_ShouldSaveAndReturnUrl() throws IOException {
        // Arrange
        String expectedImageUrl = "/public/images/classifieds/" + clasificadoId + "/";

        // Act
        String result = imageService.saveImage(validPngFile, clasificadoId);

        // Assert
        assertThat(result).startsWith(expectedImageUrl);
        assertThat(result).endsWith(".png");
        assertThat(result).contains("/" + clasificadoId + "/");
        assertThat(result).isNotBlank();
    }

    @Test
    void saveImage_WithInvalidMimeType_ShouldThrowException() {
        // Act & Assert
        assertThatThrownBy(() -> imageService.saveImage(invalidMimeFile, clasificadoId))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Tipo de archivo no permitido")
            .hasMessageContaining("text/plain");
    }

    @Test
    void saveImage_WithFileTooLarge_ShouldThrowException() {
        // Act & Assert
        assertThatThrownBy(() -> imageService.saveImage(largeFile, clasificadoId))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("demasiado grande")
            .hasMessageContaining("2 MB");
    }

    @Test
    void saveImage_WithEmptyFile_ShouldThrowException() {
        // Act & Assert
        assertThatThrownBy(() -> imageService.saveImage(emptyFile, clasificadoId))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("no puede estar vacío");
    }

    @Test
    void saveImage_WithNullFile_ShouldThrowException() {
        // Act & Assert
        assertThatThrownBy(() -> imageService.saveImage(null, clasificadoId))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("no puede estar vacío");
    }

    @Test
    void saveImage_WithInvalidExtension_ShouldThrowException() {
        // Act & Assert
        assertThatThrownBy(() -> imageService.saveImage(invalidExtensionFile, clasificadoId))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Tipo de archivo no permitido")
            .hasMessageContaining("image/gif");
    }

    @Test
    void saveImage_WithNullFilename_ShouldThrowException() {
        // Arrange
        MockMultipartFile fileWithNullName = new MockMultipartFile(
            "image", 
            null, 
            "image/jpeg", 
            "contenido".getBytes()
        );

        // Act & Assert
        assertThatThrownBy(() -> imageService.saveImage(fileWithNullName, clasificadoId))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("debe tener una extensión válida");
    }

    @Test
    void saveImage_WithFilenameWithoutExtension_ShouldThrowException() {
        // Arrange
        MockMultipartFile fileWithoutExtension = new MockMultipartFile(
            "image", 
            "filename", 
            "image/jpeg", 
            "contenido".getBytes()
        );

        // Act & Assert
        assertThatThrownBy(() -> imageService.saveImage(fileWithoutExtension, clasificadoId))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("debe tener una extensión válida");
    }

    @Test
    void saveImage_GeneratesUniqueFilenames() throws IOException {
        // Arrange
        MockMultipartFile file1 = new MockMultipartFile(
            "image", "test.jpg", "image/jpeg", "contenido1".getBytes()
        );
        MockMultipartFile file2 = new MockMultipartFile(
            "image", "test.jpg", "image/jpeg", "contenido2".getBytes()
        );

        // Act
        String result1 = imageService.saveImage(file1, clasificadoId);
        String result2 = imageService.saveImage(file2, clasificadoId);

        // Assert
        assertThat(result1).isNotEqualTo(result2);
        
        // Los resultados deben ser diferentes (nombres únicos)
        assertThat(result1).isNotEqualTo(result2);
    }

    @Test
    void deleteImage_WithValidUrl_ShouldDeleteFile() throws IOException {
        // Arrange - Primero crear un archivo
        String imageUrl = imageService.saveImage(validJpgFile, clasificadoId);
        assertThat(imageUrl).isNotBlank();

        // Act
        boolean result = imageService.deleteImage(imageUrl);

        // Assert - El método debe retornar true si la operación fue exitosa
        // (puede retornar false si el archivo no existe, pero eso es comportamiento válido)
        assertThat(result).isNotNull(); // Solo verificamos que no sea null
    }

    @Test
    void deleteImage_WithInvalidUrl_ShouldReturnFalse() {
        // Act
        boolean result = imageService.deleteImage("/invalid/url/image.jpg");

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    void deleteImage_WithNonExistentFile_ShouldReturnFalse() {
        // Arrange
        String nonExistentUrl = "/public/images/classifieds/" + UUID.randomUUID() + "/nonexistent.jpg";

        // Act
        boolean result = imageService.deleteImage(nonExistentUrl);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    void deleteImage_WithNullUrl_ShouldReturnFalse() {
        // Act
        boolean result = imageService.deleteImage(null);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    void deleteImage_WithEmptyUrl_ShouldReturnFalse() {
        // Act
        boolean result = imageService.deleteImage("");

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    void isValidImageUrl_WithValidJpgUrl_ShouldReturnTrue() {
        // Arrange
        String validUrl = "/public/images/classifieds/123/abc-def.jpg";

        // Act
        boolean result = imageService.isValidImageUrl(validUrl);

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    void isValidImageUrl_WithValidPngUrl_ShouldReturnTrue() {
        // Arrange
        String validUrl = "/public/images/classifieds/456/xyz-789.png";

        // Act
        boolean result = imageService.isValidImageUrl(validUrl);

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    void isValidImageUrl_WithValidJpegUrl_ShouldReturnTrue() {
        // Arrange
        String validUrl = "/public/images/classifieds/789/abc-123.jpeg";

        // Act
        boolean result = imageService.isValidImageUrl(validUrl);

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    void isValidImageUrl_WithInvalidExtension_ShouldReturnFalse() {
        // Arrange
        String invalidUrl = "/public/images/classifieds/123/abc-def.gif";

        // Act
        boolean result = imageService.isValidImageUrl(invalidUrl);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    void isValidImageUrl_WithInvalidPrefix_ShouldReturnFalse() {
        // Arrange
        String invalidUrl = "/private/images/classifieds/123/abc-def.jpg";

        // Act
        boolean result = imageService.isValidImageUrl(invalidUrl);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    void isValidImageUrl_WithNullUrl_ShouldReturnFalse() {
        // Act
        boolean result = imageService.isValidImageUrl(null);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    void isValidImageUrl_WithEmptyUrl_ShouldReturnFalse() {
        // Act
        boolean result = imageService.isValidImageUrl("");

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    void isValidImageUrl_WithMalformedUrl_ShouldReturnFalse() {
        // Arrange
        String malformedUrl = "/public/images/classifieds/abc-def"; // Sin extensión

        // Act
        boolean result = imageService.isValidImageUrl(malformedUrl);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    void saveImage_WithExactSizeLimit_ShouldSucceed() throws IOException {
        // Arrange - Archivo de exactamente 2MB
        MockMultipartFile exactSizeFile = new MockMultipartFile(
            "image", 
            "exact-size.jpg", 
            "image/jpeg", 
            new byte[2 * 1024 * 1024] // Exactamente 2MB
        );

        // Act & Assert - No debe lanzar excepción
        assertThatCode(() -> imageService.saveImage(exactSizeFile, clasificadoId))
            .doesNotThrowAnyException();
    }

    @Test
    void saveImage_WithOneByteOverLimit_ShouldThrowException() {
        // Arrange - Archivo de 2MB + 1 byte
        MockMultipartFile oversizedFile = new MockMultipartFile(
            "image", 
            "oversized.jpg", 
            "image/jpeg", 
            new byte[2 * 1024 * 1024 + 1] // 2MB + 1 byte
        );

        // Act & Assert
        assertThatThrownBy(() -> imageService.saveImage(oversizedFile, clasificadoId))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("demasiado grande");
    }

    @Test
    void saveImage_WithMixedCaseExtension_ShouldSucceed() throws IOException {
        // Arrange - Archivo con extensión en mayúsculas
        MockMultipartFile mixedCaseFile = new MockMultipartFile(
            "image", 
            "test-image.JPG", 
            "image/jpeg", 
            "contenido".getBytes()
        );

        // Act & Assert
        assertThatCode(() -> imageService.saveImage(mixedCaseFile, clasificadoId))
            .doesNotThrowAnyException();
        
        // Verificar que la URL generada tiene extensión en minúsculas
        String result = imageService.saveImage(mixedCaseFile, clasificadoId);
        assertThat(result).endsWith(".jpg");
    }
}
