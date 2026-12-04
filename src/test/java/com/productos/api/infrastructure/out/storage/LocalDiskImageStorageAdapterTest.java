package com.productos.api.infrastructure.out.storage;

import com.productos.api.domain.exception.ImageStorageException;
import com.productos.api.domain.model.ImagenContenido;
import com.productos.api.infrastructure.config.AzureStorageProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LocalDiskImageStorageAdapterTest {

    @TempDir
    Path tempDir;

    private LocalDiskImageStorageAdapter adapter;

    @BeforeEach
    void setUp() {
        AzureStorageProperties properties = new AzureStorageProperties(false, "", "test", tempDir.toString());
        adapter = new LocalDiskImageStorageAdapter(properties);
    }

    @Test
    void deberiaSubirDescargarYEliminarImagenEnDiscoLocal() throws Exception {
        byte[] content = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
        String blobName = "productos/abc/imagen.png";

        adapter.upload(blobName, content, "image/png");

        ImagenContenido downloaded = adapter.download(blobName);
        try (var stream = downloaded.stream()) {
            assertThat(stream.readAllBytes()).isEqualTo(content);
        }
        assertThat(downloaded.size()).isEqualTo(content.length);
        assertThat(downloaded.fileName()).isEqualTo("imagen.png");
        assertThat(downloaded.contentType()).isEqualTo("image/png");

        adapter.deleteIfExists(blobName);

        assertThatThrownBy(() -> adapter.download(blobName))
                .isInstanceOf(ImageStorageException.class);
    }

    @Test
    void deberiaBloquearIntentosDePathTraversal() {
        byte[] content = "malicioso".getBytes();

        assertThatThrownBy(() -> adapter.upload("../../escape.png", content, "image/png"))
                .isInstanceOf(ImageStorageException.class)
                .hasMessageContaining("Ruta de almacenamiento invalida");
    }
}
