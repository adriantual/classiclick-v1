package com.classiclick.v2.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test de disponibilidad de documentación OpenAPI/Swagger.
 * 
 * Este test verifica que los endpoints de documentación estén disponibles
 * y respondan correctamente en el entorno de desarrollo.
 * 
 * Endpoints verificados:
 * - /swagger-ui.html - Interfaz de usuario de Swagger
 * - /v3/api-docs - Documentación OpenAPI en formato JSON
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class OpenApiAvailabilityTest {

    @Autowired
    private TestRestTemplate restTemplate;

    /**
     * Verifica que la interfaz de usuario de Swagger esté disponible.
     * 
     * Este test valida que el endpoint /swagger-ui.html responda con código 200,
     * lo que indica que la documentación interactiva está funcionando correctamente.
     */
    @Test
    void swaggerUi_ShouldBeAvailable() {
        // Act
        ResponseEntity<String> response = restTemplate.getForEntity("/swagger-ui.html", String.class);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).contains("swagger-ui");
    }

    /**
     * Verifica que la documentación OpenAPI en formato JSON esté disponible.
     * 
     * Este test valida que el endpoint /v3/api-docs responda con código 200
     * y contenga información válida de la API.
     */
    @Test
    void openApiJson_ShouldBeAvailable() {
        // Act
        ResponseEntity<String> response = restTemplate.getForEntity("/v3/api-docs", String.class);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).contains("openapi");
    }
}
