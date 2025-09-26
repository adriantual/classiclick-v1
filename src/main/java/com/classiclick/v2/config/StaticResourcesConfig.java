package com.classiclick.v2.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Configuración para mapear recursos estáticos de imágenes.
 * Permite servir imágenes desde el directorio de almacenamiento a través de URLs públicas.
 */
@Configuration
public class StaticResourcesConfig implements WebMvcConfigurer {

    private static final Logger logger = LoggerFactory.getLogger(StaticResourcesConfig.class);

    @Value("${storage.images.root:/uploads/classifieds}")
    private String imagesRootPath;

    /**
     * Configura el mapeo de recursos estáticos para imágenes.
     * Mapea URLs públicas /public/images/** al directorio físico de almacenamiento.
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Convertir ruta relativa a absoluta
        Path absolutePath = Paths.get(imagesRootPath).toAbsolutePath();
        
        logger.info("Configurando recursos estáticos de imágenes:");
        logger.info("  - URL pública: /public/images/**");
        logger.info("  - Directorio físico: {}", absolutePath);

        registry.addResourceHandler("/public/images/**")
                .addResourceLocations("file:" + absolutePath + "/")
                .setCachePeriod(3600) // Cache por 1 hora
                .resourceChain(true); // Habilitar cadena de recursos para optimización

        logger.info("Recursos estáticos de imágenes configurados exitosamente");
    }
}

