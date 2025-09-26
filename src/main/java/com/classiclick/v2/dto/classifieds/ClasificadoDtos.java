package com.classiclick.v2.dto.classifieds;

import com.classiclick.v2.dto.categories.CategoriaDtos;
import com.classiclick.v2.dto.users.UserDtos;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTOs para gestión de clasificados
 */
public class ClasificadoDtos {

    /**
     * DTO para respuesta completa de clasificado
     */
    public static class ClasificadoResponse {
        @NotNull
        private String id;

        @NotBlank
        private String nombre;

        @NotBlank
        private String descripcion;

        @NotNull
        @DecimalMin(value = "0.0", message = "El precio debe ser mayor o igual a 0")
        private BigDecimal precioDecimal;

        @NotBlank
        private String moneda;

        private String imagenUrl;

        @NotBlank
        private String estado;

        @NotNull
        private String categoriaId;
        private CategoriaDtos.CategoriaResponse categoria;

        @NotNull
        private String usuarioId;
        private UserDtos.UserProfileResponse usuario;

        private String createdAt;
        private String updatedAt;
        private String deletedAt;

        // Constructores
        public ClasificadoResponse() {}

        public ClasificadoResponse(String id, String nombre, String descripcion, BigDecimal precioDecimal, 
                                 String moneda, String imagenUrl, String estado, String categoriaId, 
                                 String usuarioId, String createdAt, String updatedAt) {
            this.id = id;
            this.nombre = nombre;
            this.descripcion = descripcion;
            this.precioDecimal = precioDecimal;
            this.moneda = moneda;
            this.imagenUrl = imagenUrl;
            this.estado = estado;
            this.categoriaId = categoriaId;
            this.usuarioId = usuarioId;
            this.createdAt = createdAt;
            this.updatedAt = updatedAt;
        }

        // Getters y Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }

        public String getDescripcion() { return descripcion; }
        public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

        public BigDecimal getPrecioDecimal() { return precioDecimal; }
        public void setPrecioDecimal(BigDecimal precioDecimal) { this.precioDecimal = precioDecimal; }

        public String getMoneda() { return moneda; }
        public void setMoneda(String moneda) { this.moneda = moneda; }

        public String getImagenUrl() { return imagenUrl; }
        public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }

        public String getEstado() { return estado; }
        public void setEstado(String estado) { this.estado = estado; }

        public String getCategoriaId() { return categoriaId; }
        public void setCategoriaId(String categoriaId) { this.categoriaId = categoriaId; }

        public CategoriaDtos.CategoriaResponse getCategoria() { return categoria; }
        public void setCategoria(CategoriaDtos.CategoriaResponse categoria) { this.categoria = categoria; }

        public String getUsuarioId() { return usuarioId; }
        public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }

        public UserDtos.UserProfileResponse getUsuario() { return usuario; }
        public void setUsuario(UserDtos.UserProfileResponse usuario) { this.usuario = usuario; }

        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

        public String getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

        public String getDeletedAt() { return deletedAt; }
        public void setDeletedAt(String deletedAt) { this.deletedAt = deletedAt; }
    }

    /**
     * DTO para resumen de clasificado en listados
     */
    public static class ClasificadoSummaryResponse {
        @NotNull
        private String id;

        @NotBlank
        private String nombre;

        @NotNull
        @DecimalMin(value = "0.0", message = "El precio debe ser mayor o igual a 0")
        private BigDecimal precioDecimal;

        @NotBlank
        private String moneda;

        private String imagenUrl;

        @NotBlank
        private String estado;

        @NotNull
        private String categoriaId;
        private String categoriaNombre;

        @NotNull
        private String usuarioId;
        private String usuarioNombre;

        private String createdAt;

        // Constructores
        public ClasificadoSummaryResponse() {}

        public ClasificadoSummaryResponse(String id, String nombre, BigDecimal precioDecimal, 
                                        String moneda, String imagenUrl, String estado, 
                                        String categoriaId, String categoriaNombre, 
                                        String usuarioId, String usuarioNombre, String createdAt) {
            this.id = id;
            this.nombre = nombre;
            this.precioDecimal = precioDecimal;
            this.moneda = moneda;
            this.imagenUrl = imagenUrl;
            this.estado = estado;
            this.categoriaId = categoriaId;
            this.categoriaNombre = categoriaNombre;
            this.usuarioId = usuarioId;
            this.usuarioNombre = usuarioNombre;
            this.createdAt = createdAt;
        }

        // Getters y Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }

        public BigDecimal getPrecioDecimal() { return precioDecimal; }
        public void setPrecioDecimal(BigDecimal precioDecimal) { this.precioDecimal = precioDecimal; }

        public String getMoneda() { return moneda; }
        public void setMoneda(String moneda) { this.moneda = moneda; }

        public String getImagenUrl() { return imagenUrl; }
        public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }

        public String getEstado() { return estado; }
        public void setEstado(String estado) { this.estado = estado; }

        public String getCategoriaId() { return categoriaId; }
        public void setCategoriaId(String categoriaId) { this.categoriaId = categoriaId; }

        public String getCategoriaNombre() { return categoriaNombre; }
        public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }

        public String getUsuarioId() { return usuarioId; }
        public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }

        public String getUsuarioNombre() { return usuarioNombre; }
        public void setUsuarioNombre(String usuarioNombre) { this.usuarioNombre = usuarioNombre; }

        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    }

    /**
     * DTO para solicitud de creación de clasificado
     */
    public static class CreateClasificadoRequest {
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
        private String nombre;

        @NotBlank(message = "La descripción es obligatoria")
        @Size(min = 10, max = 1000, message = "La descripción debe tener entre 10 y 1000 caracteres")
        private String descripcion;

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.0", message = "El precio debe ser mayor o igual a 0")
        private BigDecimal precioDecimal;

        @NotNull(message = "La categoría es obligatoria")
        private String categoriaId;

        private String imagenUrl;

        // Constructores
        public CreateClasificadoRequest() {}

        public CreateClasificadoRequest(String nombre, String descripcion, BigDecimal precioDecimal, String categoriaId) {
            this.nombre = nombre;
            this.descripcion = descripcion;
            this.precioDecimal = precioDecimal;
            this.categoriaId = categoriaId;
        }

        public CreateClasificadoRequest(String nombre, String descripcion, BigDecimal precioDecimal, 
                                      String categoriaId, String imagenUrl) {
            this.nombre = nombre;
            this.descripcion = descripcion;
            this.precioDecimal = precioDecimal;
            this.categoriaId = categoriaId;
            this.imagenUrl = imagenUrl;
        }

        // Getters y Setters
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }

        public String getDescripcion() { return descripcion; }
        public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

        public BigDecimal getPrecioDecimal() { return precioDecimal; }
        public void setPrecioDecimal(BigDecimal precioDecimal) { this.precioDecimal = precioDecimal; }

        public String getCategoriaId() { return categoriaId; }
        public void setCategoriaId(String categoriaId) { this.categoriaId = categoriaId; }

        public String getImagenUrl() { return imagenUrl; }
        public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }
    }

    /**
     * DTO para solicitud de actualización de clasificado
     */
    public static class UpdateClasificadoRequest {
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
        private String nombre;

        @NotBlank(message = "La descripción es obligatoria")
        @Size(min = 10, max = 1000, message = "La descripción debe tener entre 10 y 1000 caracteres")
        private String descripcion;

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.0", message = "El precio debe ser mayor o igual a 0")
        private BigDecimal precioDecimal;

        @NotNull(message = "La categoría es obligatoria")
        private String categoriaId;

        private String imagenUrl;

        // Constructores
        public UpdateClasificadoRequest() {}

        public UpdateClasificadoRequest(String nombre, String descripcion, BigDecimal precioDecimal, String categoriaId) {
            this.nombre = nombre;
            this.descripcion = descripcion;
            this.precioDecimal = precioDecimal;
            this.categoriaId = categoriaId;
        }

        public UpdateClasificadoRequest(String nombre, String descripcion, BigDecimal precioDecimal, 
                                      String categoriaId, String imagenUrl) {
            this.nombre = nombre;
            this.descripcion = descripcion;
            this.precioDecimal = precioDecimal;
            this.categoriaId = categoriaId;
            this.imagenUrl = imagenUrl;
        }

        // Getters y Setters
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }

        public String getDescripcion() { return descripcion; }
        public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

        public BigDecimal getPrecioDecimal() { return precioDecimal; }
        public void setPrecioDecimal(BigDecimal precioDecimal) { this.precioDecimal = precioDecimal; }

        public String getCategoriaId() { return categoriaId; }
        public void setCategoriaId(String categoriaId) { this.categoriaId = categoriaId; }

        public String getImagenUrl() { return imagenUrl; }
        public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }
    }

    /**
     * DTO para solicitud de cambio de estado
     */
    public static class ChangeStatusRequest {
        @NotBlank(message = "El estado es obligatorio")
        private String estado;

        // Constructores
        public ChangeStatusRequest() {}

        public ChangeStatusRequest(String estado) {
            this.estado = estado;
        }

        // Getters y Setters
        public String getEstado() { return estado; }
        public void setEstado(String estado) { this.estado = estado; }

        /**
         * Valida que el estado sea uno de los permitidos para cambio manual
         * @return true si el estado es válido para cambio manual
         */
        public boolean esEstadoValidoParaCambio() {
            return "VENDIDO".equals(estado) || "DESACTIVADO".equals(estado);
        }
    }

    /**
     * DTO para respuesta de listado de clasificados
     */
    public static class ClasificadoListResponse {
        private List<ClasificadoSummaryResponse> clasificados;
        private int totalElementos;
        private int totalPaginas;
        private int paginaActual;
        private int tamañoPagina;
        private boolean primeraPagina;
        private boolean ultimaPagina;

        // Constructores
        public ClasificadoListResponse() {}

        public ClasificadoListResponse(List<ClasificadoSummaryResponse> clasificados, int totalElementos, 
                                     int totalPaginas, int paginaActual, int tamañoPagina, 
                                     boolean primeraPagina, boolean ultimaPagina) {
            this.clasificados = clasificados;
            this.totalElementos = totalElementos;
            this.totalPaginas = totalPaginas;
            this.paginaActual = paginaActual;
            this.tamañoPagina = tamañoPagina;
            this.primeraPagina = primeraPagina;
            this.ultimaPagina = ultimaPagina;
        }

        // Getters y Setters
        public List<ClasificadoSummaryResponse> getClasificados() { return clasificados; }
        public void setClasificados(List<ClasificadoSummaryResponse> clasificados) { this.clasificados = clasificados; }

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
     * DTO para respuesta de operación exitosa en clasificados
     */
    public static class ClasificadoOperationResponse {
        @NotBlank
        private String mensaje;

        private boolean exito;
        private ClasificadoResponse clasificado;

        // Constructores
        public ClasificadoOperationResponse() {}

        public ClasificadoOperationResponse(String mensaje, boolean exito) {
            this.mensaje = mensaje;
            this.exito = exito;
        }

        public ClasificadoOperationResponse(String mensaje, boolean exito, ClasificadoResponse clasificado) {
            this.mensaje = mensaje;
            this.exito = exito;
            this.clasificado = clasificado;
        }

        // Getters y Setters
        public String getMensaje() { return mensaje; }
        public void setMensaje(String mensaje) { this.mensaje = mensaje; }

        public boolean isExito() { return exito; }
        public void setExito(boolean exito) { this.exito = exito; }

        public ClasificadoResponse getClasificado() { return clasificado; }
        public void setClasificado(ClasificadoResponse clasificado) { this.clasificado = clasificado; }
    }
}
