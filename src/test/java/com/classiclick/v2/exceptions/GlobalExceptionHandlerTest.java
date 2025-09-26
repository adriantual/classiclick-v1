package com.classiclick.v2.exceptions;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import jakarta.validation.ConstraintViolationException;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Tests unitarios para el GlobalExceptionHandler.
 * Valida que los errores se mapean correctamente a códigos HTTP y respuestas JSON.
 */
@SpringBootTest
@DisplayName("GlobalExceptionHandler Tests")
class GlobalExceptionHandlerTest {

    @Autowired
    private GlobalExceptionHandler globalExceptionHandler;

    @Test
    @DisplayName("Error de validación - Debe devolver código 400 con detalles")
    void errorDeValidacion_debeDevolverCodigo400ConDetalles() {
        // Given
        IllegalArgumentException exception = new IllegalArgumentException("Error de validación");
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/test/validation-error");

        // When
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
            globalExceptionHandler.handleIllegalArgumentException(exception, request);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getMessage()).isEqualTo("Error de validación");
        assertThat(response.getBody().getDetails()).isEqualTo("Error de validación");
        assertThat(response.getBody().getTimestamp()).isNotNull();
        assertThat(response.getBody().getPath()).isEqualTo("/test/validation-error");
    }

    @Test
    @DisplayName("Error de autenticación - Debe devolver código 401")
    void errorDeAutenticacion_debeDevolverCodigo401() {
        // Given
        BadCredentialsException exception = new BadCredentialsException("Credenciales inválidas");
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/test/auth-error");

        // When
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
            globalExceptionHandler.handleAuthenticationException(exception, request);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody().getMessage()).isEqualTo("Error de autenticación");
        assertThat(response.getBody().getDetails()).isEqualTo("Credenciales inválidas o sesión expirada");
        assertThat(response.getBody().getTimestamp()).isNotNull();
        assertThat(response.getBody().getPath()).isEqualTo("/test/auth-error");
    }

    @Test
    @DisplayName("Error de autorización - Debe devolver código 403")
    void errorDeAutorizacion_debeDevolverCodigo403() {
        // Given
        AccessDeniedException exception = new AccessDeniedException("Acceso denegado");
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/test/authorization-error");

        // When
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
            globalExceptionHandler.handleAccessDeniedException(exception, request);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody().getMessage()).isEqualTo("Acceso denegado");
        assertThat(response.getBody().getDetails()).isEqualTo("No tiene permisos para realizar esta operación");
        assertThat(response.getBody().getTimestamp()).isNotNull();
        assertThat(response.getBody().getPath()).isEqualTo("/test/authorization-error");
    }

    @Test
    @DisplayName("CategoriaConClasificadosException - Debe devolver código 409")
    void categoriaConClasificadosException_debeDevolverCodigo409() {
        // Given
        BusinessExceptions.CategoriaConClasificadosException exception = 
            new BusinessExceptions.CategoriaConClasificadosException("Electrodomésticos");
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/test/categoria-con-clasificados-error");

        // When
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
            globalExceptionHandler.handleCategoriaConClasificadosException(exception, request);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().getMessage()).isEqualTo("No se puede eliminar la categoría");
        assertThat(response.getBody().getDetails()).isEqualTo("No se puede eliminar la categoría 'Electrodomésticos' porque tiene clasificados asociados");
        assertThat(response.getBody().getTimestamp()).isNotNull();
        assertThat(response.getBody().getPath()).isEqualTo("/test/categoria-con-clasificados-error");
    }

    @Test
    @DisplayName("RecursoNoEncontradoException - Debe devolver código 404")
    void recursoNoEncontradoException_debeDevolverCodigo404() {
        // Given
        BusinessExceptions.RecursoNoEncontradoException exception = 
            new BusinessExceptions.RecursoNoEncontradoException("Usuario", "123");
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/test/recurso-no-encontrado-error");

        // When
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
            globalExceptionHandler.handleRecursoNoEncontradoException(exception, request);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().getMessage()).isEqualTo("Recurso no encontrado");
        assertThat(response.getBody().getDetails()).isEqualTo("Usuario con ID '123' no encontrado");
        assertThat(response.getBody().getTimestamp()).isNotNull();
        assertThat(response.getBody().getPath()).isEqualTo("/test/recurso-no-encontrado-error");
    }

    @Test
    @DisplayName("RecursoDuplicadoException - Debe devolver código 409")
    void recursoDuplicadoException_debeDevolverCodigo409() {
        // Given
        BusinessExceptions.RecursoDuplicadoException exception = 
            new BusinessExceptions.RecursoDuplicadoException("Usuario", "correo", "test@test.com");
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/test/recurso-duplicado-error");

        // When
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
            globalExceptionHandler.handleRecursoDuplicadoException(exception, request);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().getMessage()).isEqualTo("Recurso duplicado");
        assertThat(response.getBody().getDetails()).isEqualTo("Usuario con correo 'test@test.com' ya existe");
        assertThat(response.getBody().getTimestamp()).isNotNull();
        assertThat(response.getBody().getPath()).isEqualTo("/test/recurso-duplicado-error");
    }

    @Test
    @DisplayName("OperacionNoPermitidaException - Debe devolver código 403")
    void operacionNoPermitidaException_debeDevolverCodigo403() {
        // Given
        BusinessExceptions.OperacionNoPermitidaException exception = 
            new BusinessExceptions.OperacionNoPermitidaException("No tiene permisos para esta operación");
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/test/operacion-no-permitida-error");

        // When
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
            globalExceptionHandler.handleOperacionNoPermitidaException(exception, request);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody().getMessage()).isEqualTo("Operación no permitida");
        assertThat(response.getBody().getDetails()).isEqualTo("No tiene permisos para esta operación");
        assertThat(response.getBody().getTimestamp()).isNotNull();
        assertThat(response.getBody().getPath()).isEqualTo("/test/operacion-no-permitida-error");
    }

    @Test
    @DisplayName("EstadoInvalidoException - Debe devolver código 400")
    void estadoInvalidoException_debeDevolverCodigo400() {
        // Given
        BusinessExceptions.EstadoInvalidoException exception = 
            new BusinessExceptions.EstadoInvalidoException("aprobar", "VENDIDO", "PENDIENTE_A_CONFIRMAR");
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/test/estado-invalido-error");

        // When
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
            globalExceptionHandler.handleEstadoInvalidoException(exception, request);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getMessage()).isEqualTo("Estado inválido");
        assertThat(response.getBody().getDetails()).isEqualTo("No se puede aprobar. Estado actual: VENDIDO, estado requerido: PENDIENTE_A_CONFIRMAR");
        assertThat(response.getBody().getTimestamp()).isNotNull();
        assertThat(response.getBody().getPath()).isEqualTo("/test/estado-invalido-error");
    }

    @Test
    @DisplayName("RecursoNoPerteneceAlUsuarioException - Debe devolver código 403")
    void recursoNoPerteneceAlUsuarioException_debeDevolverCodigo403() {
        // Given
        BusinessExceptions.RecursoNoPerteneceAlUsuarioException exception = 
            new BusinessExceptions.RecursoNoPerteneceAlUsuarioException("clasificado", "456");
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/test/recurso-no-pertenece-error");

        // When
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
            globalExceptionHandler.handleRecursoNoPerteneceAlUsuarioException(exception, request);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody().getMessage()).isEqualTo("Acceso denegado");
        assertThat(response.getBody().getDetails()).isEqualTo("El clasificado con ID '456' no pertenece al usuario autenticado");
        assertThat(response.getBody().getTimestamp()).isNotNull();
        assertThat(response.getBody().getPath()).isEqualTo("/test/recurso-no-pertenece-error");
    }

    @Test
    @DisplayName("ReglaNegocioVioladaException - Debe devolver código 422")
    void reglaNegocioVioladaException_debeDevolverCodigo422() {
        // Given
        BusinessExceptions.ReglaNegocioVioladaException exception = 
            new BusinessExceptions.ReglaNegocioVioladaException("Regla de negocio violada");
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/test/regla-negocio-violada-error");

        // When
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
            globalExceptionHandler.handleReglaNegocioVioladaException(exception, request);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(response.getBody().getMessage()).isEqualTo("Regla de negocio violada");
        assertThat(response.getBody().getDetails()).isEqualTo("Regla de negocio violada");
        assertThat(response.getBody().getTimestamp()).isNotNull();
        assertThat(response.getBody().getPath()).isEqualTo("/test/regla-negocio-violada-error");
    }

    @Test
    @DisplayName("MaxUploadSizeExceededException - Debe devolver código 413")
    void maxUploadSizeExceededException_debeDevolverCodigo413() {
        // Given
        MaxUploadSizeExceededException exception = new MaxUploadSizeExceededException(2097152L);
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/test/max-upload-size-error");

        // When
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
            globalExceptionHandler.handleMaxUploadSizeExceededException(exception, request);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.PAYLOAD_TOO_LARGE);
        assertThat(response.getBody().getMessage()).isEqualTo("Archivo demasiado grande");
        assertThat(response.getBody().getDetails()).isEqualTo("El archivo excede el tamaño máximo permitido (2MB)");
        assertThat(response.getBody().getTimestamp()).isNotNull();
        assertThat(response.getBody().getPath()).isEqualTo("/test/max-upload-size-error");
    }

    @Test
    @DisplayName("Error genérico - Debe devolver código 500")
    void errorGenerico_debeDevolverCodigo500() {
        // Given
        RuntimeException exception = new RuntimeException("Error genérico");
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/test/generic-error");

        // When
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
            globalExceptionHandler.handleGenericException(exception, request);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().getMessage()).isEqualTo("Error interno del servidor");
        assertThat(response.getBody().getDetails()).isEqualTo("Ha ocurrido un error inesperado. Por favor, intente nuevamente.");
        assertThat(response.getBody().getTimestamp()).isNotNull();
        assertThat(response.getBody().getPath()).isEqualTo("/test/generic-error");
    }

    @Test
    @DisplayName("ConstraintViolationException - Debe devolver código 400 con lista de errores")
    void constraintViolationException_debeDevolverCodigo400ConListaDeErrores() {
        // Given
        ConstraintViolationException exception = new ConstraintViolationException("Campo requerido", Set.of());
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/test/constraint-violation-error");

        // When
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
            globalExceptionHandler.handleConstraintViolation(exception, request);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getMessage()).isEqualTo("Error de validación");
        assertThat(response.getBody().getDetails()).isEqualTo("Los datos enviados no cumplen con las restricciones");
        assertThat(response.getBody().getValidationErrors()).isNotNull();
        assertThat(response.getBody().getTimestamp()).isNotNull();
        assertThat(response.getBody().getPath()).isEqualTo("/test/constraint-violation-error");
    }

    @Test
    @DisplayName("Estructura de respuesta - Debe tener todos los campos requeridos")
    void estructuraDeRespuesta_debeTenerTodosLosCamposRequeridos() {
        // Given
        IllegalArgumentException exception = new IllegalArgumentException("Error de validación");
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/test/validation-error");

        // When
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
            globalExceptionHandler.handleIllegalArgumentException(exception, request);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getTimestamp()).isNotNull();
        assertThat(response.getBody().getPath()).isEqualTo("/test/validation-error");
        assertThat(response.getBody().getMessage()).isEqualTo("Error de validación");
        assertThat(response.getBody().getDetails()).isEqualTo("Error de validación");
        assertThat(response.getBody().getValidationErrors()).isNotNull();
    }

    @Test
    @DisplayName("Timestamp - Debe estar en formato ISO")
    void timestamp_debeEstarEnFormatoISO() {
        // Given
        IllegalArgumentException exception = new IllegalArgumentException("Error de validación");
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/test/validation-error");

        // When
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
            globalExceptionHandler.handleIllegalArgumentException(exception, request);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getTimestamp()).isNotNull();
        assertThat(response.getBody().getTimestamp().toString()).matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}.*");
    }
}