package com.productos.api.infrastructure.config;

import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(prefix = "azure.storage", name = "enabled", havingValue = "true", matchIfMissing = true)
public class AzureBlobConfig {

    private static final Logger log = LoggerFactory.getLogger(AzureBlobConfig.class);

    @Bean
    public BlobContainerClient blobContainerClient(AzureStorageProperties properties) {
        if (properties.connectionString() == null || properties.connectionString().isBlank()) {
            throw new IllegalStateException(
                    "La variable AZURE_STORAGE_CONNECTION_STRING es obligatoria cuando azure.storage.enabled=true."
            );
        }
        if (properties.containerName() == null || properties.containerName().isBlank()) {
            throw new IllegalStateException(
                    "La variable AZURE_STORAGE_CONTAINER_NAME es obligatoria."
            );
        }

        BlobServiceClient serviceClient = new BlobServiceClientBuilder()
                .connectionString(properties.connectionString())
                .buildClient();

        BlobContainerClient containerClient = serviceClient.getBlobContainerClient(properties.containerName());

        // createIfNotExists() crea el contenedor con nivel de acceso PRIVADO por defecto (sin acceso publico anonimo).
        if (containerClient.createIfNotExists()) {
            log.info("Contenedor privado '{}' creado en Azure Blob Storage.", properties.containerName());
        } else {
            log.info("Conectado al contenedor privado '{}' en Azure Blob Storage.", properties.containerName());
        }

        return containerClient;
    }
}
