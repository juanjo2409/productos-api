package com.productos.api.infrastructure.out.storage;

import com.azure.core.util.BinaryData;
import com.azure.core.util.Context;
import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.models.BlobHttpHeaders;
import com.azure.storage.blob.models.BlobProperties;
import com.azure.storage.blob.models.BlobStorageException;
import com.azure.storage.blob.options.BlobParallelUploadOptions;
import com.productos.api.domain.exception.ImageStorageException;
import com.productos.api.domain.model.ImagenContenido;
import com.productos.api.domain.port.out.ImageStoragePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.InputStream;

@Component
@ConditionalOnProperty(prefix = "azure.storage", name = "enabled", havingValue = "true", matchIfMissing = true)
public class AzureBlobStorageAdapter implements ImageStoragePort {

    private static final Logger log = LoggerFactory.getLogger(AzureBlobStorageAdapter.class);

    private final BlobContainerClient containerClient;

    public AzureBlobStorageAdapter(BlobContainerClient containerClient) {
        this.containerClient = containerClient;
    }

    @Override
    public void upload(String blobName, byte[] content, String contentType) {
        try {
            BlobClient blobClient = containerClient.getBlobClient(blobName);
            BlobHttpHeaders headers = new BlobHttpHeaders().setContentType(contentType);
            BlobParallelUploadOptions options = new BlobParallelUploadOptions(BinaryData.fromBytes(content))
                    .setHeaders(headers);

            blobClient.uploadWithResponse(options, null, Context.NONE);
            log.debug("Blob '{}' subido correctamente ({} bytes, {}).", blobName, content.length, contentType);
        } catch (BlobStorageException ex) {
            log.error("Error de Azure Blob Storage al subir '{}': status={}", blobName, ex.getStatusCode(), ex);
            throw new ImageStorageException("No se pudo almacenar la imagen en Azure Blob Storage.", ex);
        } catch (RuntimeException ex) {
            log.error("Error inesperado al subir blob '{}'", blobName, ex);
            throw new ImageStorageException("Error inesperado al almacenar la imagen.", ex);
        }
    }

    @Override
    public ImagenContenido download(String blobName) {
        try {
            BlobClient blobClient = containerClient.getBlobClient(blobName);
            if (!blobClient.exists()) {
                throw new ImageStorageException("La imagen solicitada no existe en Azure Blob Storage.");
            }

            BlobProperties properties = blobClient.getProperties();
            InputStream inputStream = blobClient.openInputStream();
            String contentType = properties.getContentType() != null
                    ? properties.getContentType()
                    : "application/octet-stream";

            return new ImagenContenido(
                    inputStream,
                    contentType,
                    properties.getBlobSize(),
                    extractFileName(blobName)
            );
        } catch (ImageStorageException ex) {
            throw ex;
        } catch (BlobStorageException ex) {
            log.error("Error de Azure Blob Storage al descargar '{}': status={}", blobName, ex.getStatusCode(), ex);
            throw new ImageStorageException("No se pudo recuperar la imagen desde Azure Blob Storage.", ex);
        } catch (RuntimeException ex) {
            log.error("Error inesperado al descargar blob '{}'", blobName, ex);
            throw new ImageStorageException("Error inesperado al recuperar la imagen.", ex);
        }
    }

    @Override
    public void deleteIfExists(String blobName) {
        try {
            BlobClient blobClient = containerClient.getBlobClient(blobName);
            boolean deleted = blobClient.deleteIfExists();
            log.debug("Eliminacion de blob '{}': deleted={}", blobName, deleted);
        } catch (BlobStorageException ex) {
            log.error("Error de Azure Blob Storage al eliminar '{}': status={}", blobName, ex.getStatusCode(), ex);
            throw new ImageStorageException("No se pudo eliminar la imagen de Azure Blob Storage.", ex);
        } catch (RuntimeException ex) {
            log.error("Error inesperado al eliminar blob '{}'", blobName, ex);
            throw new ImageStorageException("Error inesperado al eliminar la imagen.", ex);
        }
    }

    private String extractFileName(String blobName) {
        int slash = blobName.lastIndexOf('/');
        return slash >= 0 ? blobName.substring(slash + 1) : blobName;
    }
}
