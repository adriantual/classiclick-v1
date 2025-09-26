package com.classiclick.v2.dto;

import com.classiclick.v2.dto.auth.AuthDtos;
import com.classiclick.v2.dto.users.UserDtos;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests de validación Bean Validation para DTOs
 */
class DtoValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    // Tests para AuthDtos.RegisterRequest
    @Test
    void registerRequest_ConDatosValidos_NoTieneViolaciones() {
        // Given
        AuthDtos.RegisterRequest request = new AuthDtos.RegisterRequest(
            "Juan", "Pérez", "juan@example.com", "password123", 
            "1234567890", "juanperez"
        );

        // When
        Set<ConstraintViolation<AuthDtos.RegisterRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    void registerRequest_ConNombreVacio_TieneViolacion() {
        // Given
        AuthDtos.RegisterRequest request = new AuthDtos.RegisterRequest(
            "", "Pérez", "juan@example.com", "password123", 
            "1234567890", "juanperez"
        );

        // When
        Set<ConstraintViolation<AuthDtos.RegisterRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).hasSize(2); // @NotBlank + @Size
        assertThat(violations).extracting(ConstraintViolation::getMessage)
                .contains("El nombre es obligatorio", "El nombre debe tener entre 2 y 50 caracteres");
    }

    @Test
    void registerRequest_ConCorreoInvalido_TieneViolacion() {
        // Given
        AuthDtos.RegisterRequest request = new AuthDtos.RegisterRequest(
            "Juan", "Pérez", "correo-invalido", "password123", 
            "1234567890", "juanperez"
        );

        // When
        Set<ConstraintViolation<AuthDtos.RegisterRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).contains("El correo debe tener un formato válido");
    }

    @Test
    void registerRequest_ConContraseñaCorta_TieneViolacion() {
        // Given
        AuthDtos.RegisterRequest request = new AuthDtos.RegisterRequest(
            "Juan", "Pérez", "juan@example.com", "123", 
            "1234567890", "juanperez"
        );

        // When
        Set<ConstraintViolation<AuthDtos.RegisterRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).contains("La contraseña debe tener entre 6 y 100 caracteres");
    }

    @Test
    void registerRequest_ConNombreUsuarioCorto_TieneViolacion() {
        // Given
        AuthDtos.RegisterRequest request = new AuthDtos.RegisterRequest(
            "Juan", "Pérez", "juan@example.com", "password123", 
            "1234567890", "ab"
        );

        // When
        Set<ConstraintViolation<AuthDtos.RegisterRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).contains("El nombre de usuario debe tener entre 3 y 30 caracteres");
    }

    // Tests para AuthDtos.LoginRequest
    @Test
    void loginRequest_ConDatosValidos_NoTieneViolaciones() {
        // Given
        AuthDtos.LoginRequest request = new AuthDtos.LoginRequest(
            "juan@example.com", "password123"
        );

        // When
        Set<ConstraintViolation<AuthDtos.LoginRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    void loginRequest_ConCorreoVacio_TieneViolacion() {
        // Given
        AuthDtos.LoginRequest request = new AuthDtos.LoginRequest(
            "", "password123"
        );

        // When
        Set<ConstraintViolation<AuthDtos.LoginRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).contains("El correo o nombre de usuario es obligatorio");
    }

    @Test
    void loginRequest_ConContraseñaVacia_TieneViolacion() {
        // Given
        AuthDtos.LoginRequest request = new AuthDtos.LoginRequest(
            "juan@example.com", ""
        );

        // When
        Set<ConstraintViolation<AuthDtos.LoginRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).hasSize(2); // @NotBlank + @Size
        assertThat(violations).extracting(ConstraintViolation::getMessage)
                .contains("La contraseña es obligatoria", "La contraseña debe tener entre 6 y 100 caracteres");
    }

    // Tests para UserDtos.UpdateUserRequest
    @Test
    void updateUserRequest_ConDatosValidos_NoTieneViolaciones() {
        // Given
        UserDtos.UpdateUserRequest request = new UserDtos.UpdateUserRequest(
            "Juan", "Pérez", "juan@example.com", "1234567890", "juanperez"
        );

        // When
        Set<ConstraintViolation<UserDtos.UpdateUserRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    void updateUserRequest_ConApellidoVacio_TieneViolacion() {
        // Given
        UserDtos.UpdateUserRequest request = new UserDtos.UpdateUserRequest(
            "Juan", "", "juan@example.com", "1234567890", "juanperez"
        );

        // When
        Set<ConstraintViolation<UserDtos.UpdateUserRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).hasSize(2); // @NotBlank + @Size
        assertThat(violations).extracting(ConstraintViolation::getMessage)
                .contains("El apellido es obligatorio", "El apellido debe tener entre 2 y 50 caracteres");
    }

    @Test
    void updateUserRequest_ConTelefonoCorto_TieneViolacion() {
        // Given
        UserDtos.UpdateUserRequest request = new UserDtos.UpdateUserRequest(
            "Juan", "Pérez", "juan@example.com", "123", "juanperez"
        );

        // When
        Set<ConstraintViolation<UserDtos.UpdateUserRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).contains("El teléfono debe tener entre 10 y 20 caracteres");
    }

    // Tests para UserDtos.ChangePasswordRequest
    @Test
    void changePasswordRequest_ConDatosValidos_NoTieneViolaciones() {
        // Given
        UserDtos.ChangePasswordRequest request = new UserDtos.ChangePasswordRequest(
            "password123", "newpassword456", "newpassword456"
        );

        // When
        Set<ConstraintViolation<UserDtos.ChangePasswordRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    void changePasswordRequest_ConContraseñaActualVacia_TieneViolacion() {
        // Given
        UserDtos.ChangePasswordRequest request = new UserDtos.ChangePasswordRequest(
            "", "newpassword456", "newpassword456"
        );

        // When
        Set<ConstraintViolation<UserDtos.ChangePasswordRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).hasSize(2); // @NotBlank + @Size
        assertThat(violations).extracting(ConstraintViolation::getMessage)
                .contains("La contraseña actual es obligatoria", "La contraseña actual debe tener entre 6 y 100 caracteres");
    }

    @Test
    void changePasswordRequest_ConNuevaContraseñaCorta_TieneViolacion() {
        // Given
        UserDtos.ChangePasswordRequest request = new UserDtos.ChangePasswordRequest(
            "password123", "123", "123"
        );

        // When
        Set<ConstraintViolation<UserDtos.ChangePasswordRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).hasSize(2); // @NotBlank + @Size para nueva contraseña y confirmación
        assertThat(violations).extracting(ConstraintViolation::getMessage)
                .contains("La nueva contraseña debe tener entre 6 y 100 caracteres", "La confirmación debe tener entre 6 y 100 caracteres");
    }

    @Test
    void changePasswordRequest_ConConfirmacionVacia_TieneViolacion() {
        // Given
        UserDtos.ChangePasswordRequest request = new UserDtos.ChangePasswordRequest(
            "password123", "newpassword456", ""
        );

        // When
        Set<ConstraintViolation<UserDtos.ChangePasswordRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).hasSize(2); // @NotBlank + @Size
        assertThat(violations).extracting(ConstraintViolation::getMessage)
                .contains("La confirmación de contraseña es obligatoria", "La confirmación debe tener entre 6 y 100 caracteres");
    }

    // Tests para métodos de utilidad de ChangePasswordRequest
    @Test
    void changePasswordRequest_ContraseñasCoinciden_RetornaTrue() {
        // Given
        UserDtos.ChangePasswordRequest request = new UserDtos.ChangePasswordRequest(
            "password123", "newpassword456", "newpassword456"
        );

        // When & Then
        assertThat(request.contraseñasCoinciden()).isTrue();
    }

    @Test
    void changePasswordRequest_ContraseñasNoCoinciden_RetornaFalse() {
        // Given
        UserDtos.ChangePasswordRequest request = new UserDtos.ChangePasswordRequest(
            "password123", "newpassword456", "differentpassword"
        );

        // When & Then
        assertThat(request.contraseñasCoinciden()).isFalse();
    }

    @Test
    void changePasswordRequest_ContraseñaCambiada_RetornaTrue() {
        // Given
        UserDtos.ChangePasswordRequest request = new UserDtos.ChangePasswordRequest(
            "password123", "newpassword456", "newpassword456"
        );

        // When & Then
        assertThat(request.contraseñaCambiada()).isTrue();
    }

    @Test
    void changePasswordRequest_ContraseñaNoCambiada_RetornaFalse() {
        // Given
        UserDtos.ChangePasswordRequest request = new UserDtos.ChangePasswordRequest(
            "password123", "password123", "password123"
        );

        // When & Then
        assertThat(request.contraseñaCambiada()).isFalse();
    }

    // Tests para AuthDtos.UserResponse
    @Test
    void userResponse_ConDatosValidos_NoTieneViolaciones() {
        // Given
        AuthDtos.UserResponse response = new AuthDtos.UserResponse(
            "123e4567-e89b-12d3-a456-426614174000", "Juan", "Pérez", 
            "juan@example.com", "1234567890", "juanperez", "VENDEDOR"
        );

        // When
        Set<ConstraintViolation<AuthDtos.UserResponse>> violations = validator.validate(response);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    void userResponse_ConIdNulo_TieneViolacion() {
        // Given
        AuthDtos.UserResponse response = new AuthDtos.UserResponse(
            null, "Juan", "Pérez", "juan@example.com", "1234567890", "juanperez", "VENDEDOR"
        );

        // When
        Set<ConstraintViolation<AuthDtos.UserResponse>> violations = validator.validate(response);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).contains("no debe ser nulo");
    }

    // Tests para AuthDtos.TokensResponse
    @Test
    void tokensResponse_ConDatosValidos_NoTieneViolaciones() {
        // Given
        AuthDtos.TokensResponse response = new AuthDtos.TokensResponse(
            "access-token", "refresh-token", 3600L
        );

        // When
        Set<ConstraintViolation<AuthDtos.TokensResponse>> violations = validator.validate(response);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    void tokensResponse_ConAccessTokenVacio_TieneViolacion() {
        // Given
        AuthDtos.TokensResponse response = new AuthDtos.TokensResponse(
            "", "refresh-token", 3600L
        );

        // When
        Set<ConstraintViolation<AuthDtos.TokensResponse>> violations = validator.validate(response);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).contains("no debe estar vacío");
    }
}
