package com.classiclick.v2.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Configuración de OpenAPI (Swagger) para documentación automática de la API.
 * 
 * Esta configuración define:
 * - Información general de la API (título, descripción, versión)
 * - Esquema de seguridad JWT via cookies HttpOnly
 * - Información de contacto y licencia
 * 
 * La documentación estará disponible en:
 * - Swagger UI: http://localhost:8080/swagger-ui.html
 * - OpenAPI JSON: http://localhost:8080/v3/api-docs
 */
@Configuration
@Profile("dev") // Solo habilitado en desarrollo
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(apiInfo())
                .addSecurityItem(new SecurityRequirement().addList("JWT"))
                .components(new Components()
                        .addSecuritySchemes("JWT", createJWTSecurityScheme()));
    }

    private Info apiInfo() {
        return new Info()
                .title("Sistema de Clasificados API")
                .description("""
                        API REST para el Sistema de Clasificados Classiclick.
                        
                        ## Funcionalidades principales:
                        - **Autenticación**: Registro, login y gestión de sesiones con JWT
                        - **Clasificados**: CRUD completo con estados y aprobaciones
                        - **Categorías**: Gestión de categorías (solo administradores)
                        - **Usuarios**: Perfil de usuario y administración
                        - **Imágenes**: Subida y gestión de imágenes de clasificados
                        
                        ## Autenticación:
                        La API utiliza autenticación basada en JWT almacenado en cookies HttpOnly.
                        Para endpoints protegidos, incluye las cookies de sesión en las peticiones.
                        
                        ## Roles:
                        - **VENDEDOR**: Puede crear y gestionar sus propios clasificados
                        - **ADMIN**: Acceso completo incluyendo aprobaciones y gestión de categorías
                        
                        ## Estados de clasificados:
                        - **ACTIVO**: Visible públicamente
                        - **PENDIENTE_A_CONFIRMAR**: Esperando aprobación de admin
                        - **VENDIDO**: Marcado como vendido por el propietario
                        - **DESACTIVADO**: Desactivado por el propietario
                        """)
                .version("1.0.0")
                .contact(new Contact()
                        .name("Equipo Classiclick")
                        .email("dev@classiclick.com")
                        .url("https://classiclick.com"))
                .license(new License()
                        .name("MIT License")
                        .url("https://opensource.org/licenses/MIT"));
    }

    private SecurityScheme createJWTSecurityScheme() {
        return new SecurityScheme()
                .type(SecurityScheme.Type.APIKEY)
                .in(SecurityScheme.In.COOKIE)
                .name("access_token")
                .description("""
                        JWT Token almacenado en cookie HttpOnly.
                        
                        **Para usar la API:**
                        1. Registra un usuario o inicia sesión en `/api/auth/login`
                        2. El servidor establecerá automáticamente las cookies de sesión
                        3. Las cookies se incluirán automáticamente en peticiones posteriores
                        
                        **Cookies utilizadas:**
                        - `access_token`: Token de acceso (15 minutos)
                        - `refresh_token`: Token de renovación (7 días)
                        
                        **Nota**: Las cookies son HttpOnly y SameSite=Lax para mayor seguridad.
                        """);
    }
}