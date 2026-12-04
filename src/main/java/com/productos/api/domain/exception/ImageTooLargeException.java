package com.productos.api.domain.exception;

public class ImageTooLargeException extends InvalidImageException {

    public ImageTooLargeException(String message) {
        super(message);
    }
}
