package com.productos.api.infrastructure.out.storage;

import com.productos.api.domain.exception.ImageStorageException;
import com.productos.api.domain.model.ImagenContenido;
import com.productos.api.domain.port.out.ImageStoragePort;
import com.productos.api.infrastructure.config.AzureStorageProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Adaptador local en disco habilitado unicamente cuando azure.storage.enabled=false
 * para facilitar pruebas locales sin conexion a Azure.
 */
@Component
@ConditionalOnProperty(prefix = "azure.storage", name = "enabled", havingValue = "false")
public class LocalDiskImageStorageAdapter implements ImageStoragePort {

    private final Path baseDirectory;

    public LocalDiskImageStorageAdapter(AzureStorageProperties properties) {
        String dir = properties.localDirectory() != null && !properties.localDirectory().isBlank()
                ? properties.localDirectory()
                : "./local-storage";
        this.baseDirectory = Paths.get(dir).toAbsolutePath().normalize();
    }

    @Override
    public void upload(String blobName, byte[] content, String contentType) {
        try {
            Path target = resolveSafePath(blobName);
            Files.createDirectories(target.getParent());
            Files.write(target, content);
        } catch (IOException ex) {
            throw new ImageStorageException("No se pudo guardar la imagen en almacenamiento local.", ex);
        }
    }

    @Override
    public ImagenContenido download(String blobName) {
        try {
            Path target = resolveSafePath(blobName);
            if (!Files.exists(target)) {
                throw new ImageStorageException("La imagen solicitada no existe en almacenamiento local.");
            }
            long size = Files.size(target);
            String contentType = detectContentType(target);
            InputStream stream = Files.newInputStream(target);
            return new ImagenContenido(stream, contentType, size, target.getFileName().toString());
        } catch (IOException ex) {
            throw new ImageStorageException("No se pudo leer la imagen desde almacenamiento local.", ex);
        }
    }

    @Override
    public void deleteIfExists(String blobName) {
        try {
            Path target = resolveSafePath(blobName);
            Files.deleteIfExists(target);
        } catch (IOException ex) {
            throw new ImageStorageException("No se pudo eliminar la imagen del almacenamiento local.", ex);
        }
    }

    private Path resolveSafePath(String blobName) {
        Path resolved = baseDirectory.resolve(blobName).normalize();
        if (!resolved.startsWith(baseDirectory)) {
            throw new ImageStorageException("Ruta de almacenamiento invalida.");
        }
        return resolved;
    }

    private String detectContentType(Path target) throws IOException {
        String probed = Files.probeContentType(target);
        if (probed != null) {
            return probed;
        }
        String name = target.getFileName().toString().toLowerCase();
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        if (name.endsWith(".png")) {
            return "image/png";
        }
        if (name.endsWith(".webp")) {
            return "image/webp";
        }
        return "application/octet-stream";
    }
}
