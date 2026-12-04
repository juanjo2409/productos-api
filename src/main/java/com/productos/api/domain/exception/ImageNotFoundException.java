package com.productos.api.domain.exception;

import java.util.UUID;

public class ImageNotFoundException extends DomainException {

    public ImageNotFoundException(UUID productoId) {
        super("El producto con ID " + productoId + " no tiene una imagen asociada.");
    }
}
