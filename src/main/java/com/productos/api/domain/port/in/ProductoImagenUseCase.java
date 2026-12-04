package com.productos.api.domain.port.in;

import com.productos.api.domain.model.ImagenContenido;
import com.productos.api.domain.model.Producto;

import java.util.UUID;

public interface ProductoImagenUseCase {

    Producto subirOReemplazarImagen(UUID productoId, UploadImagenCommand command);

    ImagenContenido consultarImagen(UUID productoId);

    Producto eliminarImagen(UUID productoId);

    record UploadImagenCommand(
            String originalFilename,
            String contentType,
            byte[] content
    ) {
    }
}
