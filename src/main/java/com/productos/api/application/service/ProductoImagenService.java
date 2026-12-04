package com.productos.api.application.service;

import com.productos.api.application.validator.ImageValidator;
import com.productos.api.domain.exception.ImageNotFoundException;
import com.productos.api.domain.exception.ProductoNotFoundException;
import com.productos.api.domain.model.ImagenContenido;
import com.productos.api.domain.model.ImagenMetadata;
import com.productos.api.domain.model.Producto;
import com.productos.api.domain.port.in.ProductoImagenUseCase;
import com.productos.api.domain.port.out.ImageStoragePort;
import com.productos.api.domain.port.out.ProductoRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Clock;
import java.util.Objects;
import java.util.UUID;

public class ProductoImagenService implements ProductoImagenUseCase {

    private static final Logger log = LoggerFactory.getLogger(ProductoImagenService.class);

    private final ProductoRepositoryPort productoRepository;
    private final ImageStoragePort imageStorage;
    private final ImageValidator imageValidator;
    private final Clock clock;

    public ProductoImagenService(
            ProductoRepositoryPort productoRepository,
            ImageStoragePort imageStorage,
            ImageValidator imageValidator,
            Clock clock
    ) {
        this.productoRepository = Objects.requireNonNull(productoRepository, "productoRepository es obligatorio");
        this.imageStorage = Objects.requireNonNull(imageStorage, "imageStorage es obligatorio");
        this.imageValidator = Objects.requireNonNull(imageValidator, "imageValidator es obligatorio");
        this.clock = Objects.requireNonNull(clock, "clock es obligatorio");
    }

    @Override
    public Producto subirOReemplazarImagen(UUID productoId, UploadImagenCommand command) {
        Objects.requireNonNull(productoId, "El ID del producto es obligatorio.");
        Objects.requireNonNull(command, "Los datos de la imagen son obligatorios.");

        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new ProductoNotFoundException(productoId));

        ImageValidator.ValidatedImage validated = imageValidator.validate(
                command.originalFilename(),
                command.contentType(),
                command.content()
        );

        String previousBlobName = producto.tieneImagen() ? producto.getImagen().blobName() : null;
        String newBlobName = buildBlobName(productoId, validated.extension());

        imageStorage.upload(newBlobName, command.content(), validated.contentType());

        producto.asociarImagen(
                new ImagenMetadata(newBlobName, validated.contentType(), validated.size()),
                clock.instant()
        );

        Producto saved;
        try {
            saved = productoRepository.save(producto);
        } catch (RuntimeException persistenceFailure) {
            safeDeleteBlob(newBlobName);
            throw persistenceFailure;
        }

        if (previousBlobName != null && !previousBlobName.equals(newBlobName)) {
            safeDeleteBlob(previousBlobName);
        }

        return saved;
    }

    @Override
    public ImagenContenido consultarImagen(UUID productoId) {
        Objects.requireNonNull(productoId, "El ID del producto es obligatorio.");

        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new ProductoNotFoundException(productoId));

        if (!producto.tieneImagen()) {
            throw new ImageNotFoundException(productoId);
        }

        return imageStorage.download(producto.getImagen().blobName());
    }

    @Override
    public Producto eliminarImagen(UUID productoId) {
        Objects.requireNonNull(productoId, "El ID del producto es obligatorio.");

        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new ProductoNotFoundException(productoId));

        if (!producto.tieneImagen()) {
            throw new ImageNotFoundException(productoId);
        }

        String blobName = producto.getImagen().blobName();
        producto.eliminarImagen(clock.instant());
        Producto saved = productoRepository.save(producto);

        safeDeleteBlob(blobName);
        return saved;
    }

    private String buildBlobName(UUID productoId, String extension) {
        return "productos/" + productoId + "/" + UUID.randomUUID() + "." + extension;
    }

    private void safeDeleteBlob(String blobName) {
        try {
            imageStorage.deleteIfExists(blobName);
        } catch (RuntimeException ex) {
            // La limpieza best-effort evita ocultar el resultado principal o la excepcion de persistencia.
            log.warn("No se pudo eliminar el blob '{}' durante limpieza best-effort.", blobName, ex);
        }
    }
}
