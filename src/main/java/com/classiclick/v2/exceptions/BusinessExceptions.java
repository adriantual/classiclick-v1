package com.classiclick.v2.exceptions;

/**
 * Excepciones de negocio personalizadas para el sistema de clasificados.
 * Estas excepciones representan reglas de negocio que no se pueden cumplir.
 */
public class BusinessExceptions {

    /**
     * Excepción lanzada cuando se intenta eliminar una categoría que tiene clasificados asociados.
     */
    public static class CategoriaConClasificadosException extends RuntimeException {
        public CategoriaConClasificadosException(String nombreCategoria) {
            super(String.format("No se puede eliminar la categoría '%s' porque tiene clasificados asociados", nombreCategoria));
        }
    }

    /**
     * Excepción lanzada cuando un usuario intenta realizar una operación que no tiene permitida.
     */
    public static class OperacionNoPermitidaException extends RuntimeException {
        public OperacionNoPermitidaException(String mensaje) {
            super(mensaje);
        }

        public OperacionNoPermitidaException(String operacion, String recurso) {
            super(String.format("No tiene permisos para %s el %s", operacion, recurso));
        }
    }

    /**
     * Excepción lanzada cuando se busca un recurso que no existe.
     */
    public static class RecursoNoEncontradoException extends RuntimeException {
        public RecursoNoEncontradoException(String tipoRecurso, String identificador) {
            super(String.format("%s con ID '%s' no encontrado", tipoRecurso, identificador));
        }

        public RecursoNoEncontradoException(String tipoRecurso, String campo, String valor) {
            super(String.format("%s con %s '%s' no encontrado", tipoRecurso, campo, valor));
        }
    }

    /**
     * Excepción lanzada cuando hay un conflicto de unicidad (ej: correo duplicado).
     */
    public static class RecursoDuplicadoException extends RuntimeException {
        public RecursoDuplicadoException(String tipoRecurso, String campo, String valor) {
            super(String.format("%s con %s '%s' ya existe", tipoRecurso, campo, valor));
        }
    }

    /**
     * Excepción lanzada cuando se intenta realizar una operación en un estado inválido.
     */
    public static class EstadoInvalidoException extends RuntimeException {
        public EstadoInvalidoException(String operacion, String estadoActual, String estadoRequerido) {
            super(String.format("No se puede %s. Estado actual: %s, estado requerido: %s", 
                operacion, estadoActual, estadoRequerido));
        }
    }

    /**
     * Excepción lanzada cuando se intenta acceder a un recurso que no pertenece al usuario.
     */
    public static class RecursoNoPerteneceAlUsuarioException extends RuntimeException {
        public RecursoNoPerteneceAlUsuarioException(String tipoRecurso, String identificador) {
            super(String.format("El %s con ID '%s' no pertenece al usuario autenticado", tipoRecurso, identificador));
        }
    }

    /**
     * Excepción lanzada cuando se intenta realizar una operación que viola reglas de negocio.
     */
    public static class ReglaNegocioVioladaException extends RuntimeException {
        public ReglaNegocioVioladaException(String mensaje) {
            super(mensaje);
        }
    }
}

