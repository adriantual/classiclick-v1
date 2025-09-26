package com.classiclick.v2.exceptions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests unitarios para las excepciones de negocio personalizadas.
 * Valida que las excepciones se crean correctamente con los mensajes apropiados.
 */
@DisplayName("BusinessExceptions Tests")
class BusinessExceptionsTest {

    @Test
    @DisplayName("CategoriaConClasificadosException - Debe crear excepción con mensaje correcto")
    void categoriaConClasificadosException_debeCrearExcepcionConMensajeCorrecto() {
        // Given
        String nombreCategoria = "Electrodomésticos";

        // When
        BusinessExceptions.CategoriaConClasificadosException exception = 
            new BusinessExceptions.CategoriaConClasificadosException(nombreCategoria);

        // Then
        assertThat(exception.getMessage())
            .isEqualTo("No se puede eliminar la categoría 'Electrodomésticos' porque tiene clasificados asociados");
        assertThat(exception).isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("CategoriaConClasificadosException - Debe manejar nombre de categoría con caracteres especiales")
    void categoriaConClasificadosException_debeManejarNombreConCaracteresEspeciales() {
        // Given
        String nombreCategoria = "Hogar & Jardín";

        // When
        BusinessExceptions.CategoriaConClasificadosException exception = 
            new BusinessExceptions.CategoriaConClasificadosException(nombreCategoria);

        // Then
        assertThat(exception.getMessage())
            .isEqualTo("No se puede eliminar la categoría 'Hogar & Jardín' porque tiene clasificados asociados");
    }

    @Test
    @DisplayName("OperacionNoPermitidaException - Debe crear excepción con mensaje personalizado")
    void operacionNoPermitidaException_debeCrearExcepcionConMensajePersonalizado() {
        // Given
        String mensaje = "No tiene permisos para realizar esta operación";

        // When
        BusinessExceptions.OperacionNoPermitidaException exception = 
            new BusinessExceptions.OperacionNoPermitidaException(mensaje);

        // Then
        assertThat(exception.getMessage()).isEqualTo(mensaje);
        assertThat(exception).isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("OperacionNoPermitidaException - Debe crear excepción con operación y recurso")
    void operacionNoPermitidaException_debeCrearExcepcionConOperacionYRecurso() {
        // Given
        String operacion = "editar";
        String recurso = "clasificado";

        // When
        BusinessExceptions.OperacionNoPermitidaException exception = 
            new BusinessExceptions.OperacionNoPermitidaException(operacion, recurso);

        // Then
        assertThat(exception.getMessage())
            .isEqualTo("No tiene permisos para editar el clasificado");
    }

    @Test
    @DisplayName("RecursoNoEncontradoException - Debe crear excepción con tipo e identificador")
    void recursoNoEncontradoException_debeCrearExcepcionConTipoEIdentificador() {
        // Given
        String tipoRecurso = "Usuario";
        String identificador = "123e4567-e89b-12d3-a456-426614174000";

        // When
        BusinessExceptions.RecursoNoEncontradoException exception = 
            new BusinessExceptions.RecursoNoEncontradoException(tipoRecurso, identificador);

        // Then
        assertThat(exception.getMessage())
            .isEqualTo("Usuario con ID '123e4567-e89b-12d3-a456-426614174000' no encontrado");
        assertThat(exception).isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("RecursoNoEncontradoException - Debe crear excepción con tipo, campo y valor")
    void recursoNoEncontradoException_debeCrearExcepcionConTipoCampoYValor() {
        // Given
        String tipoRecurso = "Categoría";
        String campo = "nombre";
        String valor = "Categoría Inexistente";

        // When
        BusinessExceptions.RecursoNoEncontradoException exception = 
            new BusinessExceptions.RecursoNoEncontradoException(tipoRecurso, campo, valor);

        // Then
        assertThat(exception.getMessage())
            .isEqualTo("Categoría con nombre 'Categoría Inexistente' no encontrado");
    }

    @Test
    @DisplayName("RecursoDuplicadoException - Debe crear excepción con tipo, campo y valor")
    void recursoDuplicadoException_debeCrearExcepcionConTipoCampoYValor() {
        // Given
        String tipoRecurso = "Usuario";
        String campo = "correo";
        String valor = "usuario@ejemplo.com";

        // When
        BusinessExceptions.RecursoDuplicadoException exception = 
            new BusinessExceptions.RecursoDuplicadoException(tipoRecurso, campo, valor);

        // Then
        assertThat(exception.getMessage())
            .isEqualTo("Usuario con correo 'usuario@ejemplo.com' ya existe");
        assertThat(exception).isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("EstadoInvalidoException - Debe crear excepción con operación y estados")
    void estadoInvalidoException_debeCrearExcepcionConOperacionYEstados() {
        // Given
        String operacion = "aprobar";
        String estadoActual = "VENDIDO";
        String estadoRequerido = "PENDIENTE_A_CONFIRMAR";

        // When
        BusinessExceptions.EstadoInvalidoException exception = 
            new BusinessExceptions.EstadoInvalidoException(operacion, estadoActual, estadoRequerido);

        // Then
        assertThat(exception.getMessage())
            .isEqualTo("No se puede aprobar. Estado actual: VENDIDO, estado requerido: PENDIENTE_A_CONFIRMAR");
        assertThat(exception).isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("RecursoNoPerteneceAlUsuarioException - Debe crear excepción con tipo e identificador")
    void recursoNoPerteneceAlUsuarioException_debeCrearExcepcionConTipoEIdentificador() {
        // Given
        String tipoRecurso = "clasificado";
        String identificador = "456e7890-e89b-12d3-a456-426614174000";

        // When
        BusinessExceptions.RecursoNoPerteneceAlUsuarioException exception = 
            new BusinessExceptions.RecursoNoPerteneceAlUsuarioException(tipoRecurso, identificador);

        // Then
        assertThat(exception.getMessage())
            .isEqualTo("El clasificado con ID '456e7890-e89b-12d3-a456-426614174000' no pertenece al usuario autenticado");
        assertThat(exception).isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("ReglaNegocioVioladaException - Debe crear excepción con mensaje personalizado")
    void reglaNegocioVioladaException_debeCrearExcepcionConMensajePersonalizado() {
        // Given
        String mensaje = "No se puede cambiar el estado de un clasificado vendido";

        // When
        BusinessExceptions.ReglaNegocioVioladaException exception = 
            new BusinessExceptions.ReglaNegocioVioladaException(mensaje);

        // Then
        assertThat(exception.getMessage()).isEqualTo(mensaje);
        assertThat(exception).isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("Todas las excepciones - Deben ser instancias de RuntimeException")
    void todasLasExcepciones_debenSerInstanciasDeRuntimeException() {
        // Given & When & Then
        assertThat(new BusinessExceptions.CategoriaConClasificadosException("Test"))
            .isInstanceOf(RuntimeException.class);
        
        assertThat(new BusinessExceptions.OperacionNoPermitidaException("Test"))
            .isInstanceOf(RuntimeException.class);
        
        assertThat(new BusinessExceptions.RecursoNoEncontradoException("Test", "ID"))
            .isInstanceOf(RuntimeException.class);
        
        assertThat(new BusinessExceptions.RecursoDuplicadoException("Test", "campo", "valor"))
            .isInstanceOf(RuntimeException.class);
        
        assertThat(new BusinessExceptions.EstadoInvalidoException("op", "actual", "requerido"))
            .isInstanceOf(RuntimeException.class);
        
        assertThat(new BusinessExceptions.RecursoNoPerteneceAlUsuarioException("Test", "ID"))
            .isInstanceOf(RuntimeException.class);
        
        assertThat(new BusinessExceptions.ReglaNegocioVioladaException("Test"))
            .isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("Excepciones - Deben manejar valores nulos correctamente")
    void excepciones_debenManejarValoresNulosCorrectamente() {
        // Given & When & Then
        // Las excepciones pueden manejar valores nulos sin lanzar excepciones adicionales
        BusinessExceptions.CategoriaConClasificadosException exception1 = 
            new BusinessExceptions.CategoriaConClasificadosException(null);
        assertThat(exception1.getMessage()).contains("null");
        
        BusinessExceptions.OperacionNoPermitidaException exception2 = 
            new BusinessExceptions.OperacionNoPermitidaException(null);
        assertThat(exception2.getMessage()).isNull();
        
        BusinessExceptions.RecursoNoEncontradoException exception3 = 
            new BusinessExceptions.RecursoNoEncontradoException(null, "ID");
        assertThat(exception3.getMessage()).contains("null");
        
        BusinessExceptions.RecursoDuplicadoException exception4 = 
            new BusinessExceptions.RecursoDuplicadoException("Test", null, "valor");
        assertThat(exception4.getMessage()).contains("null");
    }

    @Test
    @DisplayName("Excepciones - Deben manejar strings vacíos correctamente")
    void excepciones_debenManejarStringsVaciosCorrectamente() {
        // Given & When & Then
        BusinessExceptions.CategoriaConClasificadosException exception1 = 
            new BusinessExceptions.CategoriaConClasificadosException("");
        assertThat(exception1.getMessage())
            .isEqualTo("No se puede eliminar la categoría '' porque tiene clasificados asociados");
        
        BusinessExceptions.OperacionNoPermitidaException exception2 = 
            new BusinessExceptions.OperacionNoPermitidaException("");
        assertThat(exception2.getMessage()).isEqualTo("");
        
        BusinessExceptions.RecursoNoEncontradoException exception3 = 
            new BusinessExceptions.RecursoNoEncontradoException("", "");
        assertThat(exception3.getMessage())
            .isEqualTo(" con ID '' no encontrado");
    }
}
