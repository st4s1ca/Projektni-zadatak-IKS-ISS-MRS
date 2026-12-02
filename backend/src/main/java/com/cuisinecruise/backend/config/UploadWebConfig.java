
package com.cuisinecruise.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

@Configuration
public class UploadWebConfig implements WebMvcConfigurer {

    @Value("${app.upload.profiles-dir:uploads/profiles}")
    private String direktorijumSlika;

    @Override
    public void addResourceHandlers(
            ResourceHandlerRegistry registry) {

        Path direktorijum = Path.of(direktorijumSlika)
                .toAbsolutePath()
                .normalize();

        String lokacija = direktorijum.toUri().toString();

        if (!lokacija.endsWith("/")) {
            lokacija += "/";
        }

        registry.addResourceHandler("/uploads/profiles/**")
                .addResourceLocations(lokacija);
    }
}
