package com.classiclick.v2.exceptions;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Manejador global de excepciones para el sistema de clasificados.
 * Proporciona respuestas consistentes y estructuradas para todos los tipos de errores.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Estructura de respuesta de error estándar.
     */
    public static class ErrorResponse {
        private final ZonedDateTime timestamp;
        private final String path;
        private final String message;
        private final String details;
        private final List<String> validationErrors;

        public ErrorResponse(String path, String message, String details, List<String> validationErrors) {
            this.timestamp = ZonedDateTime.now();
            this.path = path;
            this.message = message;
            this.details = details;
            this.validationErrors = validationErrors != null ? validationErrors : new ArrayList<>();
        }

        // Getters
        public ZonedDateTime getTimestamp() { return timestamp; }
        public String getPath() { return path; }
        public String getMessage() { return message; }
        public String getDetails() { return details; }
        public List<String> getValidationErrors() { return validationErrors; }
    }

    /**
     * Maneja errores de validación de Bean Validation.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException ex, WebRequest request) {
        
        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::formatFieldError)
                .collect(Collectors.toList());

        String path = request.getDescription(false).replace("uri=", "");
        ErrorResponse errorResponse = new ErrorResponse(
                path,
                "Error de validación",
                "Los datos enviados no son válidos",
                errors
        );

        logger.warn("Error de validación en {}: {}", path, errors);
        return ResponseEntity.badRequest().body(errorResponse);
    }

    /**
     * Maneja errores de validación de constraint violations.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex, WebRequest request) {
        
        List<String> errors = ex.getConstraintViolations()
                .stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.toList());

        String path = request.getDescription(false).replace("uri=", "");
        ErrorResponse errorResponse = new ErrorResponse(
                path,
                "Error de validación",
                "Los datos enviados no cumplen con las restricciones",
                errors
        );

        logger.warn("Error de constraint violation en {}: {}", path, errors);
        return ResponseEntity.badRequest().body(errorResponse);
    }

    /**
     * Maneja errores de tipo de argumento incorrecto.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, WebRequest request) {
        
        String path = request.getDescription(false).replace("uri=", "");
        String message = String.format("El parámetro '%s' debe ser de tipo %s", 
                ex.getName(), ex.getRequiredType().getSimpleName());
        
        ErrorResponse errorResponse = new ErrorResponse(
                path,
                "Error de tipo de parámetro",
                message,
                null
        );

        logger.warn("Error de tipo de parámetro en {}: {}", path, message);
        return ResponseEntity.badRequest().body(errorResponse);
    }

    /**
     * Maneja errores de autenticación.
     */
    @ExceptionHandler({AuthenticationException.class, BadCredentialsException.class})
    public ResponseEntity<ErrorResponse> handleAuthenticationException(
            Exception ex, WebRequest request) {
        
        String path = request.getDescription(false).replace("uri=", "");
        ErrorResponse errorResponse = new ErrorResponse(
                path,
                "Error de autenticación",
                "Credenciales inválidas o sesión expirada",
                null
        );

        logger.warn("Error de autenticación en {}: {}", path, ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    /**
     * Maneja errores de autorización.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(
            AccessDeniedException ex, WebRequest request) {
        
        String path = request.getDescription(false).replace("uri=", "");
        ErrorResponse errorResponse = new ErrorResponse(
                path,
                "Acceso denegado",
                "No tiene permisos para realizar esta operación",
                null
        );

        logger.warn("Error de autorización en {}: {}", path, ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }

    /**
     * Maneja excepciones de negocio - Categoría con clasificados.
     */
    @ExceptionHandler(BusinessExceptions.CategoriaConClasificadosException.class)
    public ResponseEntity<ErrorResponse> handleCategoriaConClasificadosException(
            BusinessExceptions.CategoriaConClasificadosException ex, WebRequest request) {
        
        String path = request.getDescription(false).replace("uri=", "");
        ErrorResponse errorResponse = new ErrorResponse(
                path,
                "No se puede eliminar la categoría",
                ex.getMessage(),
                null
        );

        logger.warn("Intento de eliminar categoría con clasificados en {}: {}", path, ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    /**
     * Maneja excepciones de negocio - Operación no permitida.
     */
    @ExceptionHandler(BusinessExceptions.OperacionNoPermitidaException.class)
    public ResponseEntity<ErrorResponse> handleOperacionNoPermitidaException(
            BusinessExceptions.OperacionNoPermitidaException ex, WebRequest request) {
        
        String path = request.getDescription(false).replace("uri=", "");
        ErrorResponse errorResponse = new ErrorResponse(
                path,
                "Operación no permitida",
                ex.getMessage(),
                null
        );

        logger.warn("Operación no permitida en {}: {}", path, ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }

    /**
     * Maneja excepciones de negocio - Recurso no encontrado.
     */
    @ExceptionHandler(BusinessExceptions.RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> handleRecursoNoEncontradoException(
            BusinessExceptions.RecursoNoEncontradoException ex, WebRequest request) {
        
        String path = request.getDescription(false).replace("uri=", "");
        ErrorResponse errorResponse = new ErrorResponse(
                path,
                "Recurso no encontrado",
                ex.getMessage(),
                null
        );

        logger.warn("Recurso no encontrado en {}: {}", path, ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    /**
     * Maneja excepciones de negocio - Recurso duplicado.
     */
    @ExceptionHandler(BusinessExceptions.RecursoDuplicadoException.class)
    public ResponseEntity<ErrorResponse> handleRecursoDuplicadoException(
            BusinessExceptions.RecursoDuplicadoException ex, WebRequest request) {
        
        String path = request.getDescription(false).replace("uri=", "");
        ErrorResponse errorResponse = new ErrorResponse(
                path,
                "Recurso duplicado",
                ex.getMessage(),
                null
        );

        logger.warn("Recurso duplicado en {}: {}", path, ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    /**
     * Maneja excepciones de negocio - Estado inválido.
     */
    @ExceptionHandler(BusinessExceptions.EstadoInvalidoException.class)
    public ResponseEntity<ErrorResponse> handleEstadoInvalidoException(
            BusinessExceptions.EstadoInvalidoException ex, WebRequest request) {
        
        String path = request.getDescription(false).replace("uri=", "");
        ErrorResponse errorResponse = new ErrorResponse(
                path,
                "Estado inválido",
                ex.getMessage(),
                null
        );

        logger.warn("Estado inválido en {}: {}", path, ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    /**
     * Maneja excepciones de negocio - Recurso no pertenece al usuario.
     */
    @ExceptionHandler(BusinessExceptions.RecursoNoPerteneceAlUsuarioException.class)
    public ResponseEntity<ErrorResponse> handleRecursoNoPerteneceAlUsuarioException(
            BusinessExceptions.RecursoNoPerteneceAlUsuarioException ex, WebRequest request) {
        
        String path = request.getDescription(false).replace("uri=", "");
        ErrorResponse errorResponse = new ErrorResponse(
                path,
                "Acceso denegado",
                ex.getMessage(),
                null
        );

        logger.warn("Acceso a recurso ajeno en {}: {}", path, ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }

    /**
     * Maneja excepciones de negocio - Regla de negocio violada.
     */
    @ExceptionHandler(BusinessExceptions.ReglaNegocioVioladaException.class)
    public ResponseEntity<ErrorResponse> handleReglaNegocioVioladaException(
            BusinessExceptions.ReglaNegocioVioladaException ex, WebRequest request) {
        
        String path = request.getDescription(false).replace("uri=", "");
        ErrorResponse errorResponse = new ErrorResponse(
                path,
                "Regla de negocio violada",
                ex.getMessage(),
                null
        );

        logger.warn("Regla de negocio violada en {}: {}", path, ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(errorResponse);
    }

    /**
     * Maneja errores de tamaño de archivo excedido.
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleMaxUploadSizeExceededException(
            MaxUploadSizeExceededException ex, WebRequest request) {
        
        String path = request.getDescription(false).replace("uri=", "");
        ErrorResponse errorResponse = new ErrorResponse(
                path,
                "Archivo demasiado grande",
                "El archivo excede el tamaño máximo permitido (2MB)",
                null
        );

        logger.warn("Archivo demasiado grande en {}: {}", path, ex.getMessage());
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(errorResponse);
    }

    /**
     * Maneja errores de IllegalArgumentException (conversión a excepciones de negocio).
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
            IllegalArgumentException ex, WebRequest request) {
        
        String path = request.getDescription(false).replace("uri=", "");
        String message = ex.getMessage();
        
        // Determinar el tipo de error basado en el mensaje
        HttpStatus status;
        String errorTitle;
        
        if (message.contains("no encontrado") || message.contains("No encontrado")) {
            status = HttpStatus.NOT_FOUND;
            errorTitle = "Recurso no encontrado";
        } else if (message.contains("no tiene permisos") || message.contains("No tiene permisos")) {
            status = HttpStatus.FORBIDDEN;
            errorTitle = "Acceso denegado";
        } else if (message.contains("ya existe") || message.contains("Ya existe")) {
            status = HttpStatus.CONFLICT;
            errorTitle = "Recurso duplicado";
        } else if (message.contains("No se puede eliminar") && message.contains("clasificados")) {
            status = HttpStatus.CONFLICT;
            errorTitle = "No se puede eliminar la categoría";
        } else {
            status = HttpStatus.BAD_REQUEST;
            errorTitle = "Error de validación";
        }
        
        ErrorResponse errorResponse = new ErrorResponse(
                path,
                errorTitle,
                message,
                null
        );

        logger.warn("IllegalArgumentException en {}: {}", path, message);
        return ResponseEntity.status(status).body(errorResponse);
    }


    /**
     * Maneja errores genéricos no controlados.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, WebRequest request) {
        
        String path = request.getDescription(false).replace("uri=", "");
        ErrorResponse errorResponse = new ErrorResponse(
                path,
                "Error interno del servidor",
                "Ha ocurrido un error inesperado. Por favor, intente nuevamente.",
                null
        );

        logger.error("Error interno en {}: {}", path, ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    /**
     * Formatea errores de campo para respuestas de validación.
     */
    private String formatFieldError(FieldError fieldError) {
        return String.format("Campo '%s': %s", fieldError.getField(), fieldError.getDefaultMessage());
    }
}

