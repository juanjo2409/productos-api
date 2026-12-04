package com.productos.api.domain.port.out;

import com.productos.api.domain.model.ImagenContenido;

public interface ImageStoragePort {

    void upload(String blobName, byte[] content, String contentType);

    ImagenContenido download(String blobName);

    void deleteIfExists(String blobName);
}
