package com.classiclick.v2.dto.categories;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * DTOs para gestión de categorías
 */
public class CategoriaDtos {

    /**
     * DTO para respuesta de categoría completa
     */
    public static class CategoriaResponse {
        @NotNull
        private String id;

        @NotBlank
        private String nombre;

        private String createdAt;
        private String updatedAt;
        private Long cantidadClasificados;

        // Constructores
        public CategoriaResponse() {}

        public CategoriaResponse(String id, String nombre, String createdAt, String updatedAt) {
            this.id = id;
            this.nombre = nombre;
            this.createdAt = createdAt;
            this.updatedAt = updatedAt;
        }

        public CategoriaResponse(String id, String nombre, String createdAt, String updatedAt, Long cantidadClasificados) {
            this.id = id;
            this.nombre = nombre;
            this.createdAt = createdAt;
            this.updatedAt = updatedAt;
            this.cantidadClasificados = cantidadClasificados;
        }

        // Getters y Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }

        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

        public String getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

        public Long getCantidadClasificados() { return cantidadClasificados; }
        public void setCantidadClasificados(Long cantidadClasificados) { this.cantidadClasificados = cantidadClasificados; }
    }

    /**
     * DTO para solicitud de creación de categoría
     */
    public static class CreateCategoriaRequest {
        @NotBlank(message = "El nombre de la categoría es obligatorio")
        @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres")
        private String nombre;

        // Constructores
        public CreateCategoriaRequest() {}

        public CreateCategoriaRequest(String nombre) {
            this.nombre = nombre;
        }

        // Getters y Setters
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
    }

    /**
     * DTO para solicitud de actualización de categoría
     */
    public static class UpdateCategoriaRequest {
        @NotBlank(message = "El nombre de la categoría es obligatorio")
        @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres")
        private String nombre;

        // Constructores
        public UpdateCategoriaRequest() {}

        public UpdateCategoriaRequest(String nombre) {
            this.nombre = nombre;
        }

        // Getters y Setters
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
    }

    /**
     * DTO para respuesta de listado de categorías
     */
    public static class CategoriaListResponse {
        private List<CategoriaResponse> categorias;
        private int totalElementos;
        private int totalPaginas;
        private int paginaActual;
        private int tamañoPagina;
        private boolean primeraPagina;
        private boolean ultimaPagina;

        // Constructores
        public CategoriaListResponse() {}

        public CategoriaListResponse(List<CategoriaResponse> categorias, int totalElementos, 
                                   int totalPaginas, int paginaActual, int tamañoPagina, 
                                   boolean primeraPagina, boolean ultimaPagina) {
            this.categorias = categorias;
            this.totalElementos = totalElementos;
            this.totalPaginas = totalPaginas;
            this.paginaActual = paginaActual;
            this.tamañoPagina = tamañoPagina;
            this.primeraPagina = primeraPagina;
            this.ultimaPagina = ultimaPagina;
        }

        // Getters y Setters
        public List<CategoriaResponse> getCategorias() { return categorias; }
        public void setCategorias(List<CategoriaResponse> categorias) { this.categorias = categorias; }

        public int getTotalElementos() { return totalElementos; }
        public void setTotalElementos(int totalElementos) { this.totalElementos = totalElementos; }

        public int getTotalPaginas() { return totalPaginas; }
        public void setTotalPaginas(int totalPaginas) { this.totalPaginas = totalPaginas; }

        public int getPaginaActual() { return paginaActual; }
        public void setPaginaActual(int paginaActual) { this.paginaActual = paginaActual; }

        public int getTamañoPagina() { return tamañoPagina; }
        public void setTamañoPagina(int tamañoPagina) { this.tamañoPagina = tamañoPagina; }

        public boolean isPrimeraPagina() { return primeraPagina; }
        public void setPrimeraPagina(boolean primeraPagina) { this.primeraPagina = primeraPagina; }

        public boolean isUltimaPagina() { return ultimaPagina; }
        public void setUltimaPagina(boolean ultimaPagina) { this.ultimaPagina = ultimaPagina; }
    }

    /**
     * DTO para respuesta de operación exitosa en categorías
     */
    public static class CategoriaOperationResponse {
        @NotBlank
        private String mensaje;

        private boolean exito;
        private CategoriaResponse categoria;

        // Constructores
        public CategoriaOperationResponse() {}

        public CategoriaOperationResponse(String mensaje, boolean exito) {
            this.mensaje = mensaje;
            this.exito = exito;
        }

        public CategoriaOperationResponse(String mensaje, boolean exito, CategoriaResponse categoria) {
            this.mensaje = mensaje;
            this.exito = exito;
            this.categoria = categoria;
        }

        // Getters y Setters
        public String getMensaje() { return mensaje; }
        public void setMensaje(String mensaje) { this.mensaje = mensaje; }

        public boolean isExito() { return exito; }
        public void setExito(boolean exito) { this.exito = exito; }

        public CategoriaResponse getCategoria() { return categoria; }
        public void setCategoria(CategoriaResponse categoria) { this.categoria = categoria; }
    }
}
