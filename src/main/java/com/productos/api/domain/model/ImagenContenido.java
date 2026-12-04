package com.productos.api.domain.model;

import java.io.InputStream;

public record ImagenContenido(
        InputStream stream,
        String contentType,
        long size,
        String fileName
) {
}
