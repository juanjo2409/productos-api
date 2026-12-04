package com.productos.api.domain.exception;

import java.util.UUID;

public class ProductoNotFoundException extends DomainException {

    public ProductoNotFoundException(UUID id) {
        super("No se encontro el producto con ID: " + id);
    }
}
