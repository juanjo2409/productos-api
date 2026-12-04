package com.productos.api.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "azure.storage")
public record AzureStorageProperties(
        Boolean enabled,
        String connectionString,
        String containerName,
        String localDirectory
) {
    public boolean isEnabled() {
        return enabled == null || enabled;
    }
}
