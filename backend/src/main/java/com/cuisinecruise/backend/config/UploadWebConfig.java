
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

    @Value("${app.upload.comments-dir:uploads/comments}")
    private String direktorijumKomentara;

    @Value("${app.upload.recipes-dir:uploads/recipes}")
    private String direktorijumRecepata;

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

        Path comments = Path.of(direktorijumKomentara).toAbsolutePath().normalize();
        String commentsLocation = comments.toUri().toString();
        if (!commentsLocation.endsWith("/")) commentsLocation += "/";
        registry.addResourceHandler("/uploads/comments/**")
                .addResourceLocations(commentsLocation);

        String recipes = Path.of(direktorijumRecepata).toAbsolutePath().normalize().toUri().toString();
        registry.addResourceHandler("/uploads/recipes/**")
                .addResourceLocations(recipes.endsWith("/") ? recipes : recipes + "/");
    }
}
