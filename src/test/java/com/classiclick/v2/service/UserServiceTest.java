package com.classiclick.v2.service;

import com.classiclick.v2.dto.users.UserDtos;
import com.classiclick.v2.models.Usuario;
import com.classiclick.v2.models.Rol;
import com.classiclick.v2.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios para UserService.
 * Valida la lógica de negocio para gestión de perfil de usuario con ownership y seguridad.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Tests")
class UserServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private Usuario usuarioEjemplo;
    private UUID usuarioId;

    @BeforeEach
    void setUp() {
        // ID de ejemplo
        usuarioId = UUID.randomUUID();

        // Usuario de ejemplo
        usuarioEjemplo = new Usuario();
        usuarioEjemplo.setId(usuarioId);
        usuarioEjemplo.setNombre("Juan");
        usuarioEjemplo.setApellido("Pérez");
        usuarioEjemplo.setCorreo("juan.perez@email.com");
        usuarioEjemplo.setTelefono("1234567890");
        usuarioEjemplo.setNombreUsuario("juanperez");
        usuarioEjemplo.setRol(Rol.VENDEDOR);
        usuarioEjemplo.setContraseñaHash("$2a$12$hashedPassword");
        usuarioEjemplo.setCreatedAt(ZonedDateTime.now().minusDays(1));
        usuarioEjemplo.setUpdatedAt(ZonedDateTime.now());
    }

    @Test
    @DisplayName("Debería obtener perfil de usuario correctamente")
    void deberiaObtenerPerfilUsuario() {
        // Given
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuarioEjemplo));

        // When
        UserDtos.UserProfileResponse response = userService.obtenerPerfilUsuario(usuarioId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(usuarioId.toString());
        assertThat(response.getNombre()).isEqualTo("Juan");
        assertThat(response.getApellido()).isEqualTo("Pérez");
        assertThat(response.getCorreo()).isEqualTo("juan.perez@email.com");
        assertThat(response.getTelefono()).isEqualTo("1234567890");
        assertThat(response.getNombreUsuario()).isEqualTo("juanperez");
        assertThat(response.getRol()).isEqualTo("VENDEDOR");
        assertThat(response.getNombreCompleto()).isEqualTo("Juan Pérez");

        verify(usuarioRepository).findById(usuarioId);
    }

    @Test
    @DisplayName("Debería fallar al obtener perfil de usuario inexistente")
    void deberiaFallarAlObtenerPerfilUsuarioInexistente() {
        // Given
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> userService.obtenerPerfilUsuario(usuarioId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("No se encontró el usuario con ID: " + usuarioId);

        verify(usuarioRepository).findById(usuarioId);
    }

    @Test
    @DisplayName("Debería actualizar perfil de usuario correctamente")
    void deberiaActualizarPerfilUsuario() {
        // Given
        UserDtos.UpdateUserRequest request = new UserDtos.UpdateUserRequest(
            "Juan Carlos", "Pérez García", "juan.carlos@email.com", "0987654321", "juancarlos");

        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuarioEjemplo));
        when(usuarioRepository.existsByCorreo("juan.carlos@email.com")).thenReturn(false);
        when(usuarioRepository.existsByNombreUsuario("juancarlos")).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuarioEjemplo);

        // When
        UserDtos.UpdateResponse response = userService.actualizarPerfilUsuario(usuarioId, request);

        // Then
        assertThat(response.isExito()).isTrue();
        assertThat(response.getMensaje()).isEqualTo("Perfil actualizado exitosamente");

        verify(usuarioRepository).findById(usuarioId);
        verify(usuarioRepository).existsByCorreo("juan.carlos@email.com");
        verify(usuarioRepository).existsByNombreUsuario("juancarlos");
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Debería fallar al actualizar perfil con correo duplicado")
    void deberiaFallarAlActualizarPerfilConCorreoDuplicado() {
        // Given
        UserDtos.UpdateUserRequest request = new UserDtos.UpdateUserRequest(
            "Juan", "Pérez", "correo.existente@email.com", "1234567890", "juanperez");

        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuarioEjemplo));
        when(usuarioRepository.existsByCorreo("correo.existente@email.com")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> userService.actualizarPerfilUsuario(usuarioId, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El correo ya está registrado por otro usuario");

        verify(usuarioRepository).findById(usuarioId);
        verify(usuarioRepository).existsByCorreo("correo.existente@email.com");
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Debería fallar al actualizar perfil con nombre de usuario duplicado")
    void deberiaFallarAlActualizarPerfilConNombreUsuarioDuplicado() {
        // Given
        UserDtos.UpdateUserRequest request = new UserDtos.UpdateUserRequest(
            "Juan", "Pérez", "juan.perez@email.com", "1234567890", "usuario_existente");

        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuarioEjemplo));
        when(usuarioRepository.existsByNombreUsuario("usuario_existente")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> userService.actualizarPerfilUsuario(usuarioId, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El nombre de usuario ya está en uso por otro usuario");

        verify(usuarioRepository).findById(usuarioId);
        verify(usuarioRepository, never()).existsByCorreo(anyString());
        verify(usuarioRepository).existsByNombreUsuario("usuario_existente");
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Debería permitir actualizar perfil sin cambiar correo y nombre de usuario")
    void deberiaPermitirActualizarPerfilSinCambiarCorreoYNombreUsuario() {
        // Given
        UserDtos.UpdateUserRequest request = new UserDtos.UpdateUserRequest(
            "Juan Carlos", "Pérez García", "juan.perez@email.com", "0987654321", "juanperez");

        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuarioEjemplo));
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuarioEjemplo);

        // When
        UserDtos.UpdateResponse response = userService.actualizarPerfilUsuario(usuarioId, request);

        // Then
        assertThat(response.isExito()).isTrue();
        assertThat(response.getMensaje()).isEqualTo("Perfil actualizado exitosamente");

        verify(usuarioRepository).findById(usuarioId);
        verify(usuarioRepository, never()).existsByCorreo(anyString());
        verify(usuarioRepository, never()).existsByNombreUsuario(anyString());
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Debería cambiar contraseña correctamente")
    void deberiaCambiarContraseña() {
        // Given
        UserDtos.ChangePasswordRequest request = new UserDtos.ChangePasswordRequest(
            "contraseñaActual", "nuevaContraseña123", "nuevaContraseña123");

        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuarioEjemplo));
        when(passwordEncoder.matches("contraseñaActual", "$2a$12$hashedPassword")).thenReturn(true);
        when(passwordEncoder.encode("nuevaContraseña123")).thenReturn("$2a$12$newHashedPassword");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuarioEjemplo);

        // When
        UserDtos.UpdateResponse response = userService.cambiarContraseña(usuarioId, request);

        // Then
        assertThat(response.isExito()).isTrue();
        assertThat(response.getMensaje()).isEqualTo("Contraseña cambiada exitosamente");

        verify(usuarioRepository).findById(usuarioId);
        verify(passwordEncoder).matches("contraseñaActual", "$2a$12$hashedPassword");
        verify(passwordEncoder).encode("nuevaContraseña123");
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Debería fallar al cambiar contraseña con contraseña actual incorrecta")
    void deberiaFallarAlCambiarContraseñaConContraseñaActualIncorrecta() {
        // Given
        UserDtos.ChangePasswordRequest request = new UserDtos.ChangePasswordRequest(
            "contraseñaIncorrecta", "nuevaContraseña123", "nuevaContraseña123");

        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuarioEjemplo));
        when(passwordEncoder.matches("contraseñaIncorrecta", "$2a$12$hashedPassword")).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> userService.cambiarContraseña(usuarioId, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("La contraseña actual es incorrecta");

        verify(usuarioRepository).findById(usuarioId);
        verify(passwordEncoder).matches("contraseñaIncorrecta", "$2a$12$hashedPassword");
        verify(passwordEncoder, never()).encode(anyString());
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Debería fallar al cambiar contraseña con confirmación incorrecta")
    void deberiaFallarAlCambiarContraseñaConConfirmacionIncorrecta() {
        // Given
        UserDtos.ChangePasswordRequest request = new UserDtos.ChangePasswordRequest(
            "contraseñaActual", "nuevaContraseña123", "confirmacionIncorrecta");

        // When & Then
        assertThatThrownBy(() -> userService.cambiarContraseña(usuarioId, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("La nueva contraseña y su confirmación no coinciden");

        verify(usuarioRepository, never()).findById(any(UUID.class));
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    @DisplayName("Debería fallar al cambiar contraseña con la misma contraseña")
    void deberiaFallarAlCambiarContraseñaConLaMismaContraseña() {
        // Given
        UserDtos.ChangePasswordRequest request = new UserDtos.ChangePasswordRequest(
            "mismaContraseña", "mismaContraseña", "mismaContraseña");

        // When & Then
        assertThatThrownBy(() -> userService.cambiarContraseña(usuarioId, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("La nueva contraseña debe ser diferente a la contraseña actual");

        verify(usuarioRepository, never()).findById(any(UUID.class));
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    @DisplayName("Debería fallar al cambiar contraseña de usuario inexistente")
    void deberiaFallarAlCambiarContraseñaDeUsuarioInexistente() {
        // Given
        UserDtos.ChangePasswordRequest request = new UserDtos.ChangePasswordRequest(
            "contraseñaActual", "nuevaContraseña123", "nuevaContraseña123");

        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> userService.cambiarContraseña(usuarioId, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("No se encontró el usuario con ID: " + usuarioId);

        verify(usuarioRepository).findById(usuarioId);
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    @DisplayName("Debería verificar existencia de usuario correctamente")
    void deberiaVerificarExistenciaDeUsuario() {
        // Given
        when(usuarioRepository.existsById(usuarioId)).thenReturn(true);

        // When
        boolean existe = userService.existeUsuario(usuarioId);

        // Then
        assertThat(existe).isTrue();

        verify(usuarioRepository).existsById(usuarioId);
    }

    @Test
    @DisplayName("Debería obtener usuario por ID correctamente")
    void deberiaObtenerUsuarioPorId() {
        // Given
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuarioEjemplo));

        // When
        Usuario usuario = userService.obtenerUsuarioPorId(usuarioId);

        // Then
        assertThat(usuario).isNotNull();
        assertThat(usuario.getId()).isEqualTo(usuarioId);
        assertThat(usuario.getNombre()).isEqualTo("Juan");

        verify(usuarioRepository).findById(usuarioId);
    }

    @Test
    @DisplayName("Debería fallar al obtener usuario inexistente por ID")
    void deberiaFallarAlObtenerUsuarioInexistentePorId() {
        // Given
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> userService.obtenerUsuarioPorId(usuarioId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("No se encontró el usuario con ID: " + usuarioId);

        verify(usuarioRepository).findById(usuarioId);
    }

    @Test
    @DisplayName("Debería fallar al actualizar perfil de usuario inexistente")
    void deberiaFallarAlActualizarPerfilDeUsuarioInexistente() {
        // Given
        UserDtos.UpdateUserRequest request = new UserDtos.UpdateUserRequest(
            "Juan", "Pérez", "juan.perez@email.com", "1234567890", "juanperez");

        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> userService.actualizarPerfilUsuario(usuarioId, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("No se encontró el usuario con ID: " + usuarioId);

        verify(usuarioRepository).findById(usuarioId);
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }
}
