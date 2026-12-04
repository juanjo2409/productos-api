package com.productos.api.domain.exception;

public class ImageStorageException extends DomainException {

    public ImageStorageException(String message, Throwable cause) {
        super(message, cause);
    }

    public ImageStorageException(String message) {
        super(message);
    }
}
