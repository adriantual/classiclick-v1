package com.classiclick.v2.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Smoke test para validar que el contexto de Spring Boot arranca correctamente
 * con el perfil de desarrollo y que Flyway aplica las migraciones.
 */
@SpringBootTest
@ActiveProfiles("dev")
class ContextLoadsTest {

    /**
     * Test básico que valida que el contexto de Spring Boot se carga correctamente.
     * Si este test pasa, significa que:
     * - La aplicación arranca sin errores
     * - La conexión a PostgreSQL funciona
     * - Flyway aplica las migraciones correctamente
     * - Todas las configuraciones están correctas
     */
    @Test
    void contextLoads() {
        // Si llegamos aquí, el contexto se cargó exitosamente
        // No necesitamos assertions adicionales para este smoke test
    }
}
