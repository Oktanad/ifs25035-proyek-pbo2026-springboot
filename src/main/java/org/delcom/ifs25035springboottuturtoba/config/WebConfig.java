package org.delcom.ifs25035springboottuturtoba.config;

import org.delcom.ifs25035springboottuturtoba.adapter.storage.FileStorage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Penyimpanan foto profil dan alamat /uploads untuk menampilkannya. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final FileStorage fileStorage;

    public WebConfig(@Value("${app.upload-dir}") String uploadDir) {
        this.fileStorage = new FileStorage(uploadDir);
    }

    @Bean
    FileStorage fileStorage() {
        return fileStorage;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = fileStorage.getRoot().toUri().toString();
        registry.addResourceHandler("/uploads/**").addResourceLocations(location);
    }
}