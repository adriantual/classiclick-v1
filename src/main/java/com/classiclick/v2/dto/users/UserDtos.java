package com.classiclick.v2.dto.users;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;

/**
 * DTOs para gestión de perfil de usuario
 */
public class UserDtos {

    /**
     * DTO para respuesta de perfil completo del usuario
     */
    public static class UserProfileResponse {
        @NotNull
        private String id;

        @NotBlank
        private String nombre;

        @NotBlank
        private String apellido;

        @NotBlank
        @Email
        private String correo;

        @NotBlank
        private String telefono;

        @NotBlank
        private String nombreUsuario;

        @NotBlank
        private String rol;

        private String nombreCompleto;
        private String createdAt;
        private String updatedAt;

        // Constructores
        public UserProfileResponse() {}

        public UserProfileResponse(String id, String nombre, String apellido, String correo, 
                                 String telefono, String nombreUsuario, String rol) {
            this.id = id;
            this.nombre = nombre;
            this.apellido = apellido;
            this.correo = correo;
            this.telefono = telefono;
            this.nombreUsuario = nombreUsuario;
            this.rol = rol;
            this.nombreCompleto = nombre + " " + apellido;
        }

        // Getters y Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { 
            this.nombre = nombre; 
            this.nombreCompleto = nombre + " " + apellido;
        }

        public String getApellido() { return apellido; }
        public void setApellido(String apellido) { 
            this.apellido = apellido; 
            this.nombreCompleto = nombre + " " + apellido;
        }

        public String getCorreo() { return correo; }
        public void setCorreo(String correo) { this.correo = correo; }

        public String getTelefono() { return telefono; }
        public void setTelefono(String telefono) { this.telefono = telefono; }

        public String getNombreUsuario() { return nombreUsuario; }
        public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

        public String getRol() { return rol; }
        public void setRol(String rol) { this.rol = rol; }

        public String getNombreCompleto() { return nombreCompleto; }
        public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

        public String getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
    }

    /**
     * DTO para solicitud de actualización de perfil de usuario
     */
    public static class UpdateUserRequest {
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres")
        private String nombre;

        @NotBlank(message = "El apellido es obligatorio")
        @Size(min = 2, max = 50, message = "El apellido debe tener entre 2 y 50 caracteres")
        private String apellido;

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo debe tener un formato válido")
        @Size(max = 100, message = "El correo no puede exceder 100 caracteres")
        private String correo;

        @NotBlank(message = "El teléfono es obligatorio")
        @Size(min = 10, max = 20, message = "El teléfono debe tener entre 10 y 20 caracteres")
        private String telefono;

        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Size(min = 3, max = 30, message = "El nombre de usuario debe tener entre 3 y 30 caracteres")
        private String nombreUsuario;

        // Constructores
        public UpdateUserRequest() {}

        public UpdateUserRequest(String nombre, String apellido, String correo, 
                               String telefono, String nombreUsuario) {
            this.nombre = nombre;
            this.apellido = apellido;
            this.correo = correo;
            this.telefono = telefono;
            this.nombreUsuario = nombreUsuario;
        }

        // Getters y Setters
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }

        public String getApellido() { return apellido; }
        public void setApellido(String apellido) { this.apellido = apellido; }

        public String getCorreo() { return correo; }
        public void setCorreo(String correo) { this.correo = correo; }

        public String getTelefono() { return telefono; }
        public void setTelefono(String telefono) { this.telefono = telefono; }

        public String getNombreUsuario() { return nombreUsuario; }
        public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    }

    /**
     * DTO para solicitud de cambio de contraseña
     */
    public static class ChangePasswordRequest {
        @NotBlank(message = "La contraseña actual es obligatoria")
        @Size(min = 6, max = 100, message = "La contraseña actual debe tener entre 6 y 100 caracteres")
        private String contraseñaActual;

        @NotBlank(message = "La nueva contraseña es obligatoria")
        @Size(min = 6, max = 100, message = "La nueva contraseña debe tener entre 6 y 100 caracteres")
        private String nuevaContraseña;

        @NotBlank(message = "La confirmación de contraseña es obligatoria")
        @Size(min = 6, max = 100, message = "La confirmación debe tener entre 6 y 100 caracteres")
        private String confirmacionContraseña;

        // Constructores
        public ChangePasswordRequest() {}

        public ChangePasswordRequest(String contraseñaActual, String nuevaContraseña, String confirmacionContraseña) {
            this.contraseñaActual = contraseñaActual;
            this.nuevaContraseña = nuevaContraseña;
            this.confirmacionContraseña = confirmacionContraseña;
        }

        // Getters y Setters
        public String getContraseñaActual() { return contraseñaActual; }
        public void setContraseñaActual(String contraseñaActual) { this.contraseñaActual = contraseñaActual; }

        public String getNuevaContraseña() { return nuevaContraseña; }
        public void setNuevaContraseña(String nuevaContraseña) { this.nuevaContraseña = nuevaContraseña; }

        public String getConfirmacionContraseña() { return confirmacionContraseña; }
        public void setConfirmacionContraseña(String confirmacionContraseña) { this.confirmacionContraseña = confirmacionContraseña; }

        /**
         * Valida que la nueva contraseña y su confirmación coincidan
         * @return true si coinciden, false en caso contrario
         */
        public boolean contraseñasCoinciden() {
            return nuevaContraseña != null && nuevaContraseña.equals(confirmacionContraseña);
        }

        /**
         * Valida que la nueva contraseña sea diferente a la actual
         * @return true si son diferentes, false si son iguales
         */
        public boolean contraseñaCambiada() {
            return contraseñaActual != null && nuevaContraseña != null && 
                   !contraseñaActual.equals(nuevaContraseña);
        }
    }

    /**
     * DTO para respuesta de actualización exitosa
     */
    public static class UpdateResponse {
        @NotBlank
        private String mensaje;

        private boolean exito;

        // Constructores
        public UpdateResponse() {}

        public UpdateResponse(String mensaje, boolean exito) {
            this.mensaje = mensaje;
            this.exito = exito;
        }

        // Getters y Setters
        public String getMensaje() { return mensaje; }
        public void setMensaje(String mensaje) { this.mensaje = mensaje; }

        public boolean isExito() { return exito; }
        public void setExito(boolean exito) { this.exito = exito; }
    }

    /**
     * DTO para respuesta de usuario en listados de administración
     */
    public static class UserSummaryResponse {
        @NotNull
        private String id;

        @NotBlank
        private String nombre;

        @NotBlank
        private String apellido;

        @NotBlank
        @Email
        private String correo;

        @NotBlank
        private String nombreUsuario;

        @NotBlank
        private String rol;

        private String nombreCompleto;
        private String createdAt;

        // Constructores
        public UserSummaryResponse() {}

        public UserSummaryResponse(String id, String nombre, String apellido, String correo, 
                                 String nombreUsuario, String rol, String createdAt) {
            this.id = id;
            this.nombre = nombre;
            this.apellido = apellido;
            this.correo = correo;
            this.nombreUsuario = nombreUsuario;
            this.rol = rol;
            this.nombreCompleto = nombre + " " + apellido;
            this.createdAt = createdAt;
        }

        // Getters y Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { 
            this.nombre = nombre; 
            this.nombreCompleto = nombre + " " + apellido;
        }

        public String getApellido() { return apellido; }
        public void setApellido(String apellido) { 
            this.apellido = apellido; 
            this.nombreCompleto = nombre + " " + apellido;
        }

        public String getCorreo() { return correo; }
        public void setCorreo(String correo) { this.correo = correo; }

        public String getNombreUsuario() { return nombreUsuario; }
        public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

        public String getRol() { return rol; }
        public void setRol(String rol) { this.rol = rol; }

        public String getNombreCompleto() { return nombreCompleto; }
        public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    }

    /**
     * DTO para respuesta de listado paginado de usuarios
     */
    public static class UserListResponse {
        @NotNull
        private java.util.List<UserSummaryResponse> usuarios;

        @NotNull
        private long totalElementos;

        @NotNull
        private int totalPaginas;

        @NotNull
        private int paginaActual;

        @NotNull
        private int tamañoPagina;

        private boolean primeraPagina;
        private boolean ultimaPagina;

        // Constructores
        public UserListResponse() {}

        public UserListResponse(java.util.List<UserSummaryResponse> usuarios, long totalElementos, 
                               int totalPaginas, int paginaActual, int tamañoPagina, 
                               boolean primeraPagina, boolean ultimaPagina) {
            this.usuarios = usuarios;
            this.totalElementos = totalElementos;
            this.totalPaginas = totalPaginas;
            this.paginaActual = paginaActual;
            this.tamañoPagina = tamañoPagina;
            this.primeraPagina = primeraPagina;
            this.ultimaPagina = ultimaPagina;
        }

        // Getters y Setters
        public java.util.List<UserSummaryResponse> getUsuarios() { return usuarios; }
        public void setUsuarios(java.util.List<UserSummaryResponse> usuarios) { this.usuarios = usuarios; }

        public long getTotalElementos() { return totalElementos; }
        public void setTotalElementos(long totalElementos) { this.totalElementos = totalElementos; }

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
     * DTO para solicitud de cambio de rol de usuario
     */
    public static class ChangeRoleRequest {
        @NotBlank(message = "El rol es obligatorio")
        private String rol;

        // Constructores
        public ChangeRoleRequest() {}

        public ChangeRoleRequest(String rol) {
            this.rol = rol;
        }

        // Getters y Setters
        public String getRol() { return rol; }
        public void setRol(String rol) { this.rol = rol; }
    }
}
