package com.ensam.gestionabsence.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

@Configuration
public class FileStorageConfig {

    @Value("${app.upload-dir}")
    private String uploadDir;

    @PostConstruct
    public void creerDossierUpload() throws IOException {
        Files.createDirectories(Paths.get(uploadDir));
    }
}
