package com.classiclick.v2.dto;

import com.classiclick.v2.dto.auth.AuthDtos;
import com.classiclick.v2.dto.categories.CategoriaDtos;
import com.classiclick.v2.dto.classifieds.ClasificadoDtos;
import com.classiclick.v2.dto.users.UserDtos;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests de validación para DTOs clave del sistema.
 * Valida que las validaciones Bean Validation funcionan correctamente.
 */
@SpringBootTest
@DisplayName("ValidationFlows Tests")
class ValidationFlowsTest {

    @Autowired
    private Validator validator;

    @Test
    @DisplayName("RegisterRequest - Datos válidos deben pasar validación")
    void registerRequest_datosValidos_debenPasarValidacion() {
        // Given
        AuthDtos.RegisterRequest request = new AuthDtos.RegisterRequest(
            "Juan",
            "Pérez",
            "juan.perez@email.com",
            "password123",
            "1234567890",
            "juanperez"
        );

        // When
        Set<ConstraintViolation<AuthDtos.RegisterRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("RegisterRequest - Nombre vacío debe fallar validación")
    void registerRequest_nombreVacio_debeFallarValidacion() {
        // Given
        AuthDtos.RegisterRequest request = new AuthDtos.RegisterRequest(
            "",
            "Pérez",
            "juan.perez@email.com",
            "password123",
            "1234567890",
            "juanperez"
        );

        // When
        Set<ConstraintViolation<AuthDtos.RegisterRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).hasSize(2); // @NotBlank y @Size
        assertThat(violations).extracting("message")
            .contains("El nombre es obligatorio", "El nombre debe tener entre 2 y 50 caracteres");
    }

    @Test
    @DisplayName("RegisterRequest - Correo inválido debe fallar validación")
    void registerRequest_correoInvalido_debeFallarValidacion() {
        // Given
        AuthDtos.RegisterRequest request = new AuthDtos.RegisterRequest(
            "Juan",
            "Pérez",
            "correo-invalido",
            "password123",
            "1234567890",
            "juanperez"
        );

        // When
        Set<ConstraintViolation<AuthDtos.RegisterRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations).extracting("message")
            .contains("El correo debe tener un formato válido");
    }

    @Test
    @DisplayName("LoginRequest - Datos válidos deben pasar validación")
    void loginRequest_datosValidos_debenPasarValidacion() {
        // Given
        AuthDtos.LoginRequest request = new AuthDtos.LoginRequest(
            "juan.perez@email.com",
            "password123"
        );

        // When
        Set<ConstraintViolation<AuthDtos.LoginRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("LoginRequest - Contraseña vacía debe fallar validación")
    void loginRequest_contraseñaVacia_debeFallarValidacion() {
        // Given
        AuthDtos.LoginRequest request = new AuthDtos.LoginRequest(
            "juan.perez@email.com",
            ""
        );

        // When
        Set<ConstraintViolation<AuthDtos.LoginRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).hasSize(2); // @NotBlank y @Size
        assertThat(violations).extracting("message")
            .contains("La contraseña es obligatoria", "La contraseña debe tener entre 6 y 100 caracteres");
    }

    @Test
    @DisplayName("CreateCategoriaRequest - Datos válidos deben pasar validación")
    void createCategoriaRequest_datosValidos_debenPasarValidacion() {
        // Given
        CategoriaDtos.CreateCategoriaRequest request = new CategoriaDtos.CreateCategoriaRequest(
            "Nueva Categoría"
        );

        // When
        Set<ConstraintViolation<CategoriaDtos.CreateCategoriaRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("CreateCategoriaRequest - Nombre muy corto debe fallar validación")
    void createCategoriaRequest_nombreMuyCorto_debeFallarValidacion() {
        // Given
        CategoriaDtos.CreateCategoriaRequest request = new CategoriaDtos.CreateCategoriaRequest(
            "A"
        );

        // When
        Set<ConstraintViolation<CategoriaDtos.CreateCategoriaRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).hasSize(1); // Solo @Size se activa para string de 1 carácter
        assertThat(violations).extracting("message")
            .contains("El nombre debe tener entre 2 y 50 caracteres");
    }

    @Test
    @DisplayName("CreateCategoriaRequest - Nombre muy largo debe fallar validación")
    void createCategoriaRequest_nombreMuyLargo_debeFallarValidacion() {
        // Given
        String nombreLargo = "A".repeat(51);
        CategoriaDtos.CreateCategoriaRequest request = new CategoriaDtos.CreateCategoriaRequest(
            nombreLargo
        );

        // When
        Set<ConstraintViolation<CategoriaDtos.CreateCategoriaRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations).extracting("message")
            .contains("El nombre debe tener entre 2 y 50 caracteres");
    }

    @Test
    @DisplayName("CreateClasificadoRequest - Datos válidos deben pasar validación")
    void createClasificadoRequest_datosValidos_debenPasarValidacion() {
        // Given
        ClasificadoDtos.CreateClasificadoRequest request = new ClasificadoDtos.CreateClasificadoRequest(
            "iPhone 13 Pro",
            "Teléfono en excelente estado",
            new BigDecimal("450000.00"),
            java.util.UUID.randomUUID().toString()
        );

        // When
        Set<ConstraintViolation<ClasificadoDtos.CreateClasificadoRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("CreateClasificadoRequest - Precio negativo debe fallar validación")
    void createClasificadoRequest_precioNegativo_debeFallarValidacion() {
        // Given
        ClasificadoDtos.CreateClasificadoRequest request = new ClasificadoDtos.CreateClasificadoRequest(
            "iPhone 13 Pro",
            "Teléfono en excelente estado",
            new BigDecimal("-100.00"),
            java.util.UUID.randomUUID().toString()
        );

        // When
        Set<ConstraintViolation<ClasificadoDtos.CreateClasificadoRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations).extracting("message")
            .contains("El precio debe ser mayor o igual a 0");
    }

    @Test
    @DisplayName("CreateClasificadoRequest - Nombre vacío debe fallar validación")
    void createClasificadoRequest_nombreVacio_debeFallarValidacion() {
        // Given
        ClasificadoDtos.CreateClasificadoRequest request = new ClasificadoDtos.CreateClasificadoRequest(
            "",
            "Teléfono en excelente estado",
            new BigDecimal("450000.00"),
            java.util.UUID.randomUUID().toString()
        );

        // When
        Set<ConstraintViolation<ClasificadoDtos.CreateClasificadoRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).hasSize(2); // @NotBlank y @Size
        assertThat(violations).extracting("message")
            .contains("El nombre es obligatorio", "El nombre debe tener entre 2 y 100 caracteres");
    }

    @Test
    @DisplayName("UpdateUserRequest - Datos válidos deben pasar validación")
    void updateUserRequest_datosValidos_debenPasarValidacion() {
        // Given
        UserDtos.UpdateUserRequest request = new UserDtos.UpdateUserRequest(
            "Juan Carlos",
            "Pérez García",
            "juan.carlos@email.com",
            "1234567890",
            "juancarlos"
        );

        // When
        Set<ConstraintViolation<UserDtos.UpdateUserRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("UpdateUserRequest - Apellido vacío debe fallar validación")
    void updateUserRequest_apellidoVacio_debeFallarValidacion() {
        // Given
        UserDtos.UpdateUserRequest request = new UserDtos.UpdateUserRequest(
            "Juan Carlos",
            "",
            "juan.carlos@email.com",
            "1234567890",
            "juancarlos"
        );

        // When
        Set<ConstraintViolation<UserDtos.UpdateUserRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).hasSize(2); // @NotBlank y @Size
        assertThat(violations).extracting("message")
            .contains("El apellido es obligatorio", "El apellido debe tener entre 2 y 50 caracteres");
    }

    @Test
    @DisplayName("ChangePasswordRequest - Datos válidos deben pasar validación")
    void changePasswordRequest_datosValidos_debenPasarValidacion() {
        // Given
        UserDtos.ChangePasswordRequest request = new UserDtos.ChangePasswordRequest(
            "password123",
            "newpassword123",
            "newpassword123"
        );

        // When
        Set<ConstraintViolation<UserDtos.ChangePasswordRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("ChangePasswordRequest - Contraseña actual vacía debe fallar validación")
    void changePasswordRequest_contraseñaActualVacia_debeFallarValidacion() {
        // Given
        UserDtos.ChangePasswordRequest request = new UserDtos.ChangePasswordRequest(
            "",
            "newpassword123",
            "newpassword123"
        );

        // When
        Set<ConstraintViolation<UserDtos.ChangePasswordRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).hasSize(2); // @NotBlank y @Size
        assertThat(violations).extracting("message")
            .contains("La contraseña actual es obligatoria", "La contraseña actual debe tener entre 6 y 100 caracteres");
    }

    @Test
    @DisplayName("ChangePasswordRequest - Nueva contraseña corta debe fallar validación")
    void changePasswordRequest_nuevaContraseñaCorta_debeFallarValidacion() {
        // Given
        UserDtos.ChangePasswordRequest request = new UserDtos.ChangePasswordRequest(
            "password123",
            "123",
            "123"
        );

        // When
        Set<ConstraintViolation<UserDtos.ChangePasswordRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).hasSize(2); // @Size para nueva contraseña y confirmación
        assertThat(violations).extracting("message")
            .contains("La nueva contraseña debe tener entre 6 y 100 caracteres", "La confirmación debe tener entre 6 y 100 caracteres");
    }

    @Test
    @DisplayName("ChangePasswordRequest - Confirmación vacía debe fallar validación")
    void changePasswordRequest_confirmacionVacia_debeFallarValidacion() {
        // Given
        UserDtos.ChangePasswordRequest request = new UserDtos.ChangePasswordRequest(
            "password123",
            "newpassword123",
            ""
        );

        // When
        Set<ConstraintViolation<UserDtos.ChangePasswordRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).hasSize(2); // @NotBlank y @Size
        assertThat(violations).extracting("message")
            .contains("La confirmación de contraseña es obligatoria", "La confirmación debe tener entre 6 y 100 caracteres");
    }

    @Test
    @DisplayName("Validaciones - Deben funcionar con valores límite")
    void validaciones_debenFuncionarConValoresLimite() {
        // Given - Nombre con exactamente 2 caracteres (límite mínimo)
        CategoriaDtos.CreateCategoriaRequest requestMin = new CategoriaDtos.CreateCategoriaRequest("AB");
        
        // Given - Nombre con exactamente 50 caracteres (límite máximo)
        String nombreMax = "A".repeat(50);
        CategoriaDtos.CreateCategoriaRequest requestMax = new CategoriaDtos.CreateCategoriaRequest(nombreMax);

        // When
        Set<ConstraintViolation<CategoriaDtos.CreateCategoriaRequest>> violationsMin = validator.validate(requestMin);
        Set<ConstraintViolation<CategoriaDtos.CreateCategoriaRequest>> violationsMax = validator.validate(requestMax);

        // Then
        assertThat(violationsMin).isEmpty();
        assertThat(violationsMax).isEmpty();
    }

    @Test
    @DisplayName("Validaciones - Deben fallar con valores fuera de límite")
    void validaciones_debenFallarConValoresFueraDeLimite() {
        // Given - Nombre con 1 carácter (fuera del límite mínimo)
        CategoriaDtos.CreateCategoriaRequest requestMin = new CategoriaDtos.CreateCategoriaRequest("A");
        
        // Given - Nombre con 51 caracteres (fuera del límite máximo)
        String nombreMax = "A".repeat(51);
        CategoriaDtos.CreateCategoriaRequest requestMax = new CategoriaDtos.CreateCategoriaRequest(nombreMax);

        // When
        Set<ConstraintViolation<CategoriaDtos.CreateCategoriaRequest>> violationsMin = validator.validate(requestMin);
        Set<ConstraintViolation<CategoriaDtos.CreateCategoriaRequest>> violationsMax = validator.validate(requestMax);

        // Then
        assertThat(violationsMin).hasSize(1); // Solo @Size se activa para string de 1 carácter
        assertThat(violationsMax).hasSize(1); // Solo @Size
    }
}
