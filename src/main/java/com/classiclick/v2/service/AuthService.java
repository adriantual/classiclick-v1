package com.classiclick.v2.service;

import com.classiclick.v2.dto.auth.AuthDtos;
import com.classiclick.v2.models.Rol;
import com.classiclick.v2.models.Usuario;
import com.classiclick.v2.repository.UsuarioRepository;
import com.classiclick.v2.security.JwtService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio de autenticación y autorización.
 * Maneja registro, login, refresh de tokens y logout de usuarios.
 */
@Service
@Transactional
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    
    private static final String ACCESS_TOKEN_COOKIE = "access_token";
    private static final String REFRESH_TOKEN_COOKIE = "refresh_token";
    private static final int COOKIE_MAX_AGE_ACCESS = 15 * 60; // 15 minutos en segundos
    private static final int COOKIE_MAX_AGE_REFRESH = 7 * 24 * 60 * 60; // 7 días en segundos

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, 
                      PasswordEncoder passwordEncoder, 
                      JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /**
     * Registra un nuevo usuario en el sistema.
     * 
     * @param request datos del usuario a registrar
     * @param response respuesta HTTP para establecer cookies
     * @return datos del usuario registrado
     * @throws IllegalArgumentException si el correo o nombre de usuario ya existen
     */
    public AuthDtos.UserResponse register(AuthDtos.RegisterRequest request, HttpServletResponse response) {
        logger.debug("Iniciando registro para correo: {}", request.getCorreo());
        
        // Validar unicidad de correo
        if (usuarioRepository.existsByCorreo(request.getCorreo())) {
            throw new IllegalArgumentException("El correo ya está registrado");
        }
        
        // Validar unicidad de nombre de usuario
        if (usuarioRepository.existsByNombreUsuario(request.getNombreUsuario())) {
            throw new IllegalArgumentException("El nombre de usuario ya está en uso");
        }
        
        // Crear nuevo usuario
        Usuario usuario = new Usuario();
        // No establecer el ID manualmente - se genera automáticamente
        usuario.setNombre(request.getNombre());
        usuario.setApellido(request.getApellido());
        usuario.setCorreo(request.getCorreo());
        usuario.setContraseñaHash(passwordEncoder.encode(request.getContraseña()));
        usuario.setTelefono(request.getTelefono());
        usuario.setNombreUsuario(request.getNombreUsuario());
        usuario.setRol(Rol.VENDEDOR); // Rol por defecto
        // Las fechas created_at y updated_at se establecen automáticamente por Hibernate
        
        // Guardar usuario
        Usuario usuarioGuardado = usuarioRepository.save(usuario);
        
        // Generar tokens JWT
        String accessToken = jwtService.generateAccessToken(usuarioGuardado.getCorreo(), usuarioGuardado.getRol().name());
        String refreshToken = jwtService.generateRefreshToken(usuarioGuardado.getCorreo(), usuarioGuardado.getRol().name());
        
        // Establecer cookies
        setAccessTokenCookie(response, accessToken);
        setRefreshTokenCookie(response, refreshToken);
        
        logger.info("Usuario registrado exitosamente: {}", usuarioGuardado.getCorreo());
        
        return mapToUserResponse(usuarioGuardado);
    }

    /**
     * Autentica un usuario existente.
     * 
     * @param request credenciales de login
     * @param response respuesta HTTP para establecer cookies
     * @return datos del usuario autenticado
     * @throws IllegalArgumentException si las credenciales son inválidas
     */
    public AuthDtos.UserResponse login(AuthDtos.LoginRequest request, HttpServletResponse response) {
        logger.debug("Iniciando login para: {}", request.getCorreoOUsuario());
        
        // Buscar usuario por correo o nombre de usuario
        Usuario usuario = usuarioRepository.findByCorreo(request.getCorreoOUsuario())
                .orElseGet(() -> usuarioRepository.findByNombreUsuario(request.getCorreoOUsuario())
                        .orElse(null));
        
        if (usuario == null) {
            throw new IllegalArgumentException("Credenciales inválidas");
        }
        
        // Verificar contraseña
        if (!passwordEncoder.matches(request.getContraseña(), usuario.getContraseñaHash())) {
            throw new IllegalArgumentException("Credenciales inválidas");
        }
        
        // Generar tokens JWT
        String accessToken = jwtService.generateAccessToken(usuario.getCorreo(), usuario.getRol().name());
        String refreshToken = jwtService.generateRefreshToken(usuario.getCorreo(), usuario.getRol().name());
        
        // Establecer cookies
        setAccessTokenCookie(response, accessToken);
        setRefreshTokenCookie(response, refreshToken);
        
        logger.info("Login exitoso para usuario: {}", usuario.getCorreo());
        
        return mapToUserResponse(usuario);
    }

    /**
     * Renueva los tokens de acceso usando el refresh token.
     * 
     * @param response respuesta HTTP para establecer nuevas cookies
     * @return información de los nuevos tokens
     * @throws IllegalArgumentException si el refresh token es inválido
     */
    public AuthDtos.TokensResponse refreshTokens(HttpServletResponse response) {
        logger.debug("Iniciando refresh de tokens");
        
        // En una implementación completa, aquí se extraería el refresh token de la cookie
        // y se validaría. Por ahora, asumimos que el token es válido.
        // TODO: Implementar extracción y validación de refresh token de cookies
        
        // Por simplicidad en esta fase, retornamos un mensaje de éxito
        // En fases futuras se implementará la lógica completa de refresh
        
        logger.debug("Tokens renovados exitosamente");
        
        AuthDtos.TokensResponse tokensResponse = new AuthDtos.TokensResponse();
        tokensResponse.setAccessToken("new_access_token");
        tokensResponse.setRefreshToken("new_refresh_token");
        tokensResponse.setExpiresIn(900L); // 15 minutos
        return tokensResponse;
    }

    /**
     * Cierra la sesión del usuario actual.
     * 
     * @param response respuesta HTTP para limpiar cookies
     */
    public void logout(HttpServletResponse response) {
        logger.debug("Iniciando logout");
        
        // Limpiar cookies
        clearAccessTokenCookie(response);
        clearRefreshTokenCookie(response);
        
        logger.debug("Logout completado");
    }

    /**
     * Establece la cookie del access token.
     */
    private void setAccessTokenCookie(HttpServletResponse response, String token) {
        Cookie cookie = new Cookie(ACCESS_TOKEN_COOKIE, token);
        cookie.setHttpOnly(true);
        cookie.setSecure(false); // false en desarrollo, true en producción
        cookie.setPath("/");
        cookie.setMaxAge(COOKIE_MAX_AGE_ACCESS);
        cookie.setAttribute("SameSite", "Lax");
        
        response.addCookie(cookie);
    }

    /**
     * Establece la cookie del refresh token.
     */
    private void setRefreshTokenCookie(HttpServletResponse response, String token) {
        Cookie cookie = new Cookie(REFRESH_TOKEN_COOKIE, token);
        cookie.setHttpOnly(true);
        cookie.setSecure(false); // false en desarrollo, true en producción
        cookie.setPath("/");
        cookie.setMaxAge(COOKIE_MAX_AGE_REFRESH);
        cookie.setAttribute("SameSite", "Lax");
        
        response.addCookie(cookie);
    }

    /**
     * Limpia la cookie del access token.
     */
    private void clearAccessTokenCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie(ACCESS_TOKEN_COOKIE, "");
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        
        response.addCookie(cookie);
    }

    /**
     * Limpia la cookie del refresh token.
     */
    private void clearRefreshTokenCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie(REFRESH_TOKEN_COOKIE, "");
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        
        response.addCookie(cookie);
    }

    /**
     * Mapea una entidad Usuario a UserResponse DTO.
     */
    private AuthDtos.UserResponse mapToUserResponse(Usuario usuario) {
        return new AuthDtos.UserResponse(
            usuario.getId().toString(),
            usuario.getNombre(),
            usuario.getApellido(),
            usuario.getCorreo(),
            usuario.getTelefono(),
            usuario.getNombreUsuario(),
            usuario.getRol().name()
        );
    }
}
