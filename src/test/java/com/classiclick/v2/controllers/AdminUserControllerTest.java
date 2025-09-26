package com.classiclick.v2.controllers;

import com.classiclick.v2.dto.users.UserDtos;
import com.classiclick.v2.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Tests unitarios para AdminUserController.
 * Valida la lógica del controlador sin dependencias de Spring Security.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AdminUserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private AdminUserController adminUserController;

    private UserDtos.UserSummaryResponse userSummary;
    private UserDtos.UserListResponse userListResponse;
    private UserDtos.ChangeRoleRequest changeRoleRequest;
    private UserDtos.UpdateResponse updateResponse;

    @BeforeEach
    void setUp() {
        userSummary = new UserDtos.UserSummaryResponse(
                "123e4567-e89b-12d3-a456-426614174000",
                "Juan",
                "Perez",
                "juan.perez@example.com",
                "juanperez",
                "VENDEDOR",
                "2023-01-01 10:00:00"
        );

        userListResponse = new UserDtos.UserListResponse(
                List.of(userSummary), 1, 1, 0, 10, true, true
        );

        changeRoleRequest = new UserDtos.ChangeRoleRequest("ADMIN");

        updateResponse = new UserDtos.UpdateResponse(
                "Rol cambiado exitosamente de VENDEDOR a ADMIN", true
        );
    }

    // ========== TESTS UNITARIOS SIMPLES ==========

    @Test
    void obtenerTodosLosUsuarios_DeberiaLlamarAlServicio() {
        // Given
        when(userService.obtenerTodosLosUsuarios(0, 10))
                .thenReturn(userListResponse);

        // When
        var response = adminUserController.obtenerTodosLosUsuarios(0, 10);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().getTotalElementos());
        assertEquals("Juan", response.getBody().getUsuarios().get(0).getNombre());
    }

    @Test
    void obtenerTodosLosUsuarios_ConParametrosPersonalizados_DeberiaLlamarAlServicio() {
        // Given
        when(userService.obtenerTodosLosUsuarios(1, 5))
                .thenReturn(userListResponse);

        // When
        var response = adminUserController.obtenerTodosLosUsuarios(1, 5);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().getTotalElementos());
    }

    @Test
    void obtenerTodosLosUsuarios_ConErrorDelServicio_DeberiaRetornar500() {
        // Given
        when(userService.obtenerTodosLosUsuarios(0, 10))
                .thenThrow(new RuntimeException("Error del servicio"));

        // When
        var response = adminUserController.obtenerTodosLosUsuarios(0, 10);

        // Then
        assertNotNull(response);
        assertEquals(500, response.getStatusCode().value());
    }

    @Test
    void cambiarRolUsuario_ConDatosValidos_DeberiaRetornar200() {
        // Given
        UUID usuarioId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        when(userService.cambiarRolUsuario(eq(usuarioId), any(UserDtos.ChangeRoleRequest.class)))
                .thenReturn(updateResponse);

        // When
        var response = adminUserController.cambiarRolUsuario("123e4567-e89b-12d3-a456-426614174000", changeRoleRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().isExito());
        assertEquals("Rol cambiado exitosamente de VENDEDOR a ADMIN", response.getBody().getMensaje());
    }

    @Test
    void cambiarRolUsuario_ConIdInexistente_DeberiaRetornar404() {
        // Given
        UUID usuarioId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        when(userService.cambiarRolUsuario(eq(usuarioId), any(UserDtos.ChangeRoleRequest.class)))
                .thenThrow(new IllegalArgumentException("No se encontró el usuario con ID: " + usuarioId));

        // When
        var response = adminUserController.cambiarRolUsuario("123e4567-e89b-12d3-a456-426614174000", changeRoleRequest);

        // Then
        assertNotNull(response);
        assertEquals(404, response.getStatusCode().value());
        assertFalse(response.getBody().isExito());
        assertEquals("No se encontró el usuario con ID: " + usuarioId, response.getBody().getMensaje());
    }

    @Test
    void cambiarRolUsuario_ConRolInvalido_DeberiaRetornar400() {
        // Given
        changeRoleRequest.setRol("INVALIDO");
        UUID usuarioId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        when(userService.cambiarRolUsuario(eq(usuarioId), any(UserDtos.ChangeRoleRequest.class)))
                .thenThrow(new IllegalArgumentException("Rol inválido: INVALIDO. Roles válidos: VENDEDOR, ADMIN"));

        // When
        var response = adminUserController.cambiarRolUsuario("123e4567-e89b-12d3-a456-426614174000", changeRoleRequest);

        // Then
        assertNotNull(response);
        assertEquals(400, response.getStatusCode().value());
        assertFalse(response.getBody().isExito());
        assertEquals("Rol inválido: INVALIDO. Roles válidos: VENDEDOR, ADMIN", response.getBody().getMensaje());
    }

    @Test
    void cambiarRolUsuario_ConMismoRol_DeberiaRetornar409() {
        // Given
        UUID usuarioId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        when(userService.cambiarRolUsuario(eq(usuarioId), any(UserDtos.ChangeRoleRequest.class)))
                .thenThrow(new IllegalArgumentException("El usuario ya tiene el rol ADMIN"));

        // When
        var response = adminUserController.cambiarRolUsuario("123e4567-e89b-12d3-a456-426614174000", changeRoleRequest);

        // Then
        assertNotNull(response);
        assertEquals(409, response.getStatusCode().value());
        assertFalse(response.getBody().isExito());
        assertEquals("El usuario ya tiene el rol ADMIN", response.getBody().getMensaje());
    }

    @Test
    void cambiarRolUsuario_ConIdInvalido_DeberiaRetornar400() {
        // Given
        when(userService.cambiarRolUsuario(any(UUID.class), any(UserDtos.ChangeRoleRequest.class)))
                .thenThrow(new IllegalArgumentException("UUID inválido"));

        // When
        var response = adminUserController.cambiarRolUsuario("id-invalido", changeRoleRequest);

        // Then
        assertNotNull(response);
        assertEquals(400, response.getStatusCode().value());
        assertFalse(response.getBody().isExito());
    }

    @Test
    void cambiarRolUsuario_ConErrorDelServicio_DeberiaRetornar500() {
        // Given
        UUID usuarioId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        when(userService.cambiarRolUsuario(eq(usuarioId), any(UserDtos.ChangeRoleRequest.class)))
                .thenThrow(new RuntimeException("Error del servicio"));

        // When
        var response = adminUserController.cambiarRolUsuario("123e4567-e89b-12d3-a456-426614174000", changeRoleRequest);

        // Then
        assertNotNull(response);
        assertEquals(500, response.getStatusCode().value());
        assertFalse(response.getBody().isExito());
        assertEquals("Error interno del servidor al cambiar rol", response.getBody().getMensaje());
    }

    @Test
    void health_DeberiaRetornar200() {
        // When
        var response = adminUserController.health();

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertEquals("AdminUserController is healthy", response.getBody());
    }

    // ========== TESTS DE VALIDACIÓN DE DTOs ==========

    @Test
    void cambiarRolUsuario_ConRolVacio_DeberiaRetornar400() {
        // Given
        changeRoleRequest.setRol("");
        UUID usuarioId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        when(userService.cambiarRolUsuario(eq(usuarioId), any(UserDtos.ChangeRoleRequest.class)))
                .thenThrow(new IllegalArgumentException("Rol inválido: . Roles válidos: VENDEDOR, ADMIN"));

        // When
        var response = adminUserController.cambiarRolUsuario("123e4567-e89b-12d3-a456-426614174000", changeRoleRequest);

        // Then
        assertNotNull(response);
        assertEquals(400, response.getStatusCode().value());
        assertFalse(response.getBody().isExito());
    }

    @Test
    void cambiarRolUsuario_ConRolNull_DeberiaRetornar400() {
        // Given
        changeRoleRequest.setRol(null);
        UUID usuarioId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        when(userService.cambiarRolUsuario(eq(usuarioId), any(UserDtos.ChangeRoleRequest.class)))
                .thenThrow(new IllegalArgumentException("Rol inválido: null. Roles válidos: VENDEDOR, ADMIN"));

        // When
        var response = adminUserController.cambiarRolUsuario("123e4567-e89b-12d3-a456-426614174000", changeRoleRequest);

        // Then
        assertNotNull(response);
        assertEquals(400, response.getStatusCode().value());
        assertFalse(response.getBody().isExito());
    }

    // ========== TESTS DE CASOS LÍMITE ==========

    @Test
    void obtenerTodosLosUsuarios_ConPaginaNegativa_DeberiaFuncionar() {
        // Given
        when(userService.obtenerTodosLosUsuarios(-1, 10))
                .thenReturn(userListResponse);

        // When
        var response = adminUserController.obtenerTodosLosUsuarios(-1, 10);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void obtenerTodosLosUsuarios_ConTamañoCero_DeberiaFuncionar() {
        // Given
        when(userService.obtenerTodosLosUsuarios(0, 0))
                .thenReturn(userListResponse);

        // When
        var response = adminUserController.obtenerTodosLosUsuarios(0, 0);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void cambiarRolUsuario_ConRolVendedor_DeberiaFuncionar() {
        // Given
        changeRoleRequest.setRol("VENDEDOR");
        UUID usuarioId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UserDtos.UpdateResponse vendedorResponse = new UserDtos.UpdateResponse(
                "Rol cambiado exitosamente de ADMIN a VENDEDOR", true
        );
        when(userService.cambiarRolUsuario(eq(usuarioId), any(UserDtos.ChangeRoleRequest.class)))
                .thenReturn(vendedorResponse);

        // When
        var response = adminUserController.cambiarRolUsuario("123e4567-e89b-12d3-a456-426614174000", changeRoleRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().isExito());
        assertEquals("Rol cambiado exitosamente de ADMIN a VENDEDOR", response.getBody().getMensaje());
    }
}
