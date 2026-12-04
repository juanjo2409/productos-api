package com.productos.api.domain.model;

import com.productos.api.domain.exception.InvalidImageException;

public record ImagenMetadata(
        String blobName,
        String contentType,
        long size
) {
    public static final long MAX_SIZE_BYTES = 5L * 1024 * 1024;

    public ImagenMetadata {
        if (blobName == null || blobName.isBlank()) {
            throw new InvalidImageException("El nombre del blob de la imagen es obligatorio.");
        }
        if (contentType == null || contentType.isBlank()) {
            throw new InvalidImageException("El tipo de contenido de la imagen es obligatorio.");
        }
        if (size <= 0 || size > MAX_SIZE_BYTES) {
            throw new InvalidImageException("El tamano de la imagen debe ser mayor a 0 y no superar los 5 MB.");
        }
    }
}
