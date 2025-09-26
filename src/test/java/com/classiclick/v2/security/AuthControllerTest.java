package com.classiclick.v2.security;

import com.classiclick.v2.dto.auth.AuthDtos;
import com.classiclick.v2.models.Rol;
import com.classiclick.v2.models.Usuario;
import com.classiclick.v2.repository.UsuarioRepository;
import com.classiclick.v2.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.ZonedDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests de integración para AuthController usando MockMvc.
 * Valida los endpoints de autenticación y el manejo de cookies.
 */
@WebMvcTest(controllers = com.classiclick.v2.controllers.AuthController.class)
@Import(com.classiclick.v2.security.SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private UsuarioRepository usuarioRepository;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @MockBean
    private JwtService jwtService;

    private Usuario usuarioTest;
    private AuthDtos.RegisterRequest registerRequest;
    private AuthDtos.LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        // Usuario de prueba
        usuarioTest = new Usuario();
        usuarioTest.setId(UUID.randomUUID());
        usuarioTest.setNombre("Juan");
        usuarioTest.setApellido("Pérez");
        usuarioTest.setCorreo("juan@test.com");
        usuarioTest.setTelefono("1234567890");
        usuarioTest.setNombreUsuario("juanperez");
        usuarioTest.setRol(Rol.VENDEDOR);
        usuarioTest.setCreatedAt(ZonedDateTime.now());
        usuarioTest.setUpdatedAt(ZonedDateTime.now());

        // Request de registro
        registerRequest = new AuthDtos.RegisterRequest();
        registerRequest.setNombre("Juan");
        registerRequest.setApellido("Pérez");
        registerRequest.setCorreo("juan@test.com");
        registerRequest.setContraseña("password123");
        registerRequest.setTelefono("1234567890");
        registerRequest.setNombreUsuario("juanperez");

        // Request de login
        loginRequest = new AuthDtos.LoginRequest();
        loginRequest.setCorreoOUsuario("juan@test.com");
        loginRequest.setContraseña("password123");
    }

    @Test
    void register_WithValidData_ShouldReturnCreated() throws Exception {
        // Given
        AuthDtos.UserResponse userResponse = new AuthDtos.UserResponse(
            usuarioTest.getId().toString(),
            usuarioTest.getNombre(),
            usuarioTest.getApellido(),
            usuarioTest.getCorreo(),
            usuarioTest.getTelefono(),
            usuarioTest.getNombreUsuario(),
            usuarioTest.getRol().name()
        );

        when(authService.register(any(AuthDtos.RegisterRequest.class), any()))
                .thenReturn(userResponse);

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(usuarioTest.getId().toString()))
                .andExpect(jsonPath("$.nombre").value("Juan"))
                .andExpect(jsonPath("$.apellido").value("Pérez"))
                .andExpect(jsonPath("$.correo").value("juan@test.com"))
                .andExpect(jsonPath("$.telefono").value("1234567890"))
                .andExpect(jsonPath("$.nombreUsuario").value("juanperez"))
                .andExpect(jsonPath("$.rol").value("VENDEDOR"));
                // Las cookies se establecen en el servicio real, no en el mock
                // .andExpect(cookie().exists("access_token"))
                // .andExpect(cookie().exists("refresh_token"));
    }

    @Test
    void register_WithDuplicateEmail_ShouldReturnBadRequest() throws Exception {
        // Given
        when(authService.register(any(AuthDtos.RegisterRequest.class), any()))
                .thenThrow(new IllegalArgumentException("El correo ya está registrado"));

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        // Given - Request con datos inválidos
        registerRequest.setNombre(""); // Nombre vacío
        registerRequest.setCorreo("invalid-email"); // Email inválido

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_WithValidCredentials_ShouldReturnOk() throws Exception {
        // Given
        AuthDtos.UserResponse userResponse = new AuthDtos.UserResponse(
            usuarioTest.getId().toString(),
            usuarioTest.getNombre(),
            usuarioTest.getApellido(),
            usuarioTest.getCorreo(),
            usuarioTest.getTelefono(),
            usuarioTest.getNombreUsuario(),
            usuarioTest.getRol().name()
        );

        when(authService.login(any(AuthDtos.LoginRequest.class), any()))
                .thenReturn(userResponse);

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.correo").value("juan@test.com"))
                .andExpect(jsonPath("$.rol").value("VENDEDOR"));
                // Las cookies se establecen en el servicio real, no en el mock
                // .andExpect(cookie().exists("access_token"))
                // .andExpect(cookie().exists("refresh_token"));
    }

    @Test
    void login_WithInvalidCredentials_ShouldReturnBadRequest() throws Exception {
        // Given
        when(authService.login(any(AuthDtos.LoginRequest.class), any()))
                .thenThrow(new IllegalArgumentException("Credenciales inválidas"));

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_WithUsername_ShouldReturnOk() throws Exception {
        // Given - Login con nombre de usuario en lugar de correo
        loginRequest.setCorreoOUsuario("juanperez");

        AuthDtos.UserResponse userResponse = new AuthDtos.UserResponse(
            usuarioTest.getId().toString(),
            usuarioTest.getNombre(),
            usuarioTest.getApellido(),
            usuarioTest.getCorreo(),
            usuarioTest.getTelefono(),
            usuarioTest.getNombreUsuario(),
            usuarioTest.getRol().name()
        );

        when(authService.login(any(AuthDtos.LoginRequest.class), any()))
                .thenReturn(userResponse);

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value("juan@test.com"));
                // Las cookies se establecen en el servicio real, no en el mock
                // .andExpect(cookie().exists("access_token"))
                // .andExpect(cookie().exists("refresh_token"));
    }

    @Test
    void refresh_WithValidToken_ShouldReturnOk() throws Exception {
        // Given
        AuthDtos.TokensResponse tokensResponse = new AuthDtos.TokensResponse();
        tokensResponse.setAccessToken("new_access_token");
        tokensResponse.setRefreshToken("new_refresh_token");
        tokensResponse.setExpiresIn(900L);
        
        when(authService.refreshTokens(any()))
                .thenReturn(tokensResponse);

        // When & Then
        mockMvc.perform(post("/api/auth/refresh"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.accessToken").value("new_access_token"))
                .andExpect(jsonPath("$.refreshToken").value("new_refresh_token"))
                .andExpect(jsonPath("$.expiresIn").value(900));
    }

    @Test
    void refresh_WithInvalidToken_ShouldReturnBadRequest() throws Exception {
        // Given
        when(authService.refreshTokens(any()))
                .thenThrow(new IllegalArgumentException("Refresh token inválido"));

        // When & Then
        mockMvc.perform(post("/api/auth/refresh"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void logout_ShouldReturnNoContent() throws Exception {
        // Given
        // AuthService.logout no retorna nada, solo limpia cookies

        // When & Then
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isNoContent());
                // Las cookies se limpian en el servicio real, no en el mock
                // .andExpect(cookie().maxAge("access_token", 0))
                // .andExpect(cookie().maxAge("refresh_token", 0));
    }

    @Test
    void health_ShouldReturnOk() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/auth/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("Auth service is running"));
    }
}
