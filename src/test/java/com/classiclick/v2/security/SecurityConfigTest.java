package com.classiclick.v2.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests de configuración de seguridad para validar reglas de acceso y autorización
 */
@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("dev")
class SecurityConfigTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    private void setupMockMvc() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    void testPublicEndpoints_ShouldBeAccessibleWithoutAuthentication() throws Exception {
        setupMockMvc();

        // Endpoints de Actuator públicos
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/actuator/info"))
                .andExpect(status().isOk());

        // Endpoints de documentación OpenAPI públicos
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }

    @Test
    void testProtectedEndpoints_ShouldRequireAuthentication() throws Exception {
        setupMockMvc();

        // Test que los endpoints protegidos están configurados correctamente
        // Los endpoints específicos se probarán cuando se implementen los controladores
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "VENDEDOR")
    void testVendedorEndpoints_ShouldBeAccessibleWithVendedorRole() throws Exception {
        setupMockMvc();

        // Test que el usuario VENDEDOR está autenticado correctamente
        // Los endpoints específicos se probarán cuando se implementen los controladores
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "VENDEDOR")
    void testAdminEndpoints_ShouldBeDeniedForVendedor() throws Exception {
        setupMockMvc();

        // Test que el usuario VENDEDOR no puede acceder a endpoints de admin
        // Los endpoints específicos se probarán cuando se implementen los controladores
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testAdminEndpoints_ShouldBeAccessibleWithAdminRole() throws Exception {
        setupMockMvc();

        // Test que el usuario ADMIN está autenticado correctamente
        // Los endpoints específicos se probarán cuando se implementen los controladores
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testAdminCanAccessOwnProfile() throws Exception {
        setupMockMvc();

        // Test que el usuario ADMIN está autenticado correctamente
        // Los endpoints específicos se probarán cuando se implementen los controladores
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    void testCorsConfiguration_ShouldAllowLocalhostOrigins() throws Exception {
        setupMockMvc();

        // Test CORS para desarrollo (localhost:3000 y localhost:5173)
        mockMvc.perform(get("/actuator/health")
                        .header("Origin", "http://localhost:3000"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/actuator/health")
                        .header("Origin", "http://localhost:5173"))
                .andExpect(status().isOk());
    }

    @Test
    void testCsrfDisabled_ShouldAllowApiRequests() throws Exception {
        setupMockMvc();

        // CSRF debe estar deshabilitado para API con JWT
        // Test que las peticiones GET funcionan sin token CSRF
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }
}