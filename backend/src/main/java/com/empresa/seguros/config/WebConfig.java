package com.empresa.seguros.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Expone /almacenamiento/** como recurso estatico para poder descargar/previsualizar archivos subidos. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.storage.base-path}")
    private String basePath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = basePath.endsWith("/") ? basePath : basePath + "/";
        registry.addResourceHandler("/almacenamiento/**")
                .addResourceLocations("file:" + location);
    }
}
