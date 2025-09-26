package com.classiclick.v2.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTOs para autenticación y registro de usuarios
 */
public class AuthDtos {

    /**
     * DTO para solicitud de registro de usuario
     */
    public static class RegisterRequest {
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

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, max = 100, message = "La contraseña debe tener entre 6 y 100 caracteres")
        private String contraseña;

        @NotBlank(message = "El teléfono es obligatorio")
        @Size(min = 10, max = 20, message = "El teléfono debe tener entre 10 y 20 caracteres")
        private String telefono;

        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Size(min = 3, max = 30, message = "El nombre de usuario debe tener entre 3 y 30 caracteres")
        private String nombreUsuario;

        // Constructores
        public RegisterRequest() {}

        public RegisterRequest(String nombre, String apellido, String correo, String contraseña, 
                             String telefono, String nombreUsuario) {
            this.nombre = nombre;
            this.apellido = apellido;
            this.correo = correo;
            this.contraseña = contraseña;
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

        public String getContraseña() { return contraseña; }
        public void setContraseña(String contraseña) { this.contraseña = contraseña; }

        public String getTelefono() { return telefono; }
        public void setTelefono(String telefono) { this.telefono = telefono; }

        public String getNombreUsuario() { return nombreUsuario; }
        public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    }

    /**
     * DTO para solicitud de login
     */
    public static class LoginRequest {
        @NotBlank(message = "El correo o nombre de usuario es obligatorio")
        @Size(max = 100, message = "El campo no puede exceder 100 caracteres")
        private String correoOUsuario;

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, max = 100, message = "La contraseña debe tener entre 6 y 100 caracteres")
        private String contraseña;

        // Constructores
        public LoginRequest() {}

        public LoginRequest(String correoOUsuario, String contraseña) {
            this.correoOUsuario = correoOUsuario;
            this.contraseña = contraseña;
        }

        // Getters y Setters
        public String getCorreoOUsuario() { return correoOUsuario; }
        public void setCorreoOUsuario(String correoOUsuario) { this.correoOUsuario = correoOUsuario; }

        public String getContraseña() { return contraseña; }
        public void setContraseña(String contraseña) { this.contraseña = contraseña; }
    }

    /**
     * DTO para respuesta de usuario (sin datos sensibles)
     */
    public static class UserResponse {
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

        // Constructores
        public UserResponse() {}

        public UserResponse(String id, String nombre, String apellido, String correo, 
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
    }

    /**
     * DTO para respuesta de tokens (si se implementa en fases futuras)
     */
    public static class TokensResponse {
        @NotBlank
        private String accessToken;

        @NotBlank
        private String refreshToken;

        private Long expiresIn;

        // Constructores
        public TokensResponse() {}

        public TokensResponse(String accessToken, String refreshToken, Long expiresIn) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
            this.expiresIn = expiresIn;
        }

        // Getters y Setters
        public String getAccessToken() { return accessToken; }
        public void setAccessToken(String accessToken) { this.accessToken = accessToken; }

        public String getRefreshToken() { return refreshToken; }
        public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }

        public Long getExpiresIn() { return expiresIn; }
        public void setExpiresIn(Long expiresIn) { this.expiresIn = expiresIn; }
    }
}
