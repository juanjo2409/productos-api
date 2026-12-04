package com.productos.api.application.validator;

import com.productos.api.domain.exception.ImageTooLargeException;
import com.productos.api.domain.exception.InvalidImageException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ImageValidatorTest {

    private ImageValidator validator;

    private static final byte[] PNG_BYTES = new byte[]{
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x00
    };

    private static final byte[] JPEG_BYTES = new byte[]{
            (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0x00, 0x10
    };

    private static final byte[] WEBP_BYTES = new byte[]{
            'R', 'I', 'F', 'F', 0x24, 0x00, 0x00, 0x00, 'W', 'E', 'B', 'P', 'V', 'P', '8', ' '
    };

    @BeforeEach
    void setUp() {
        validator = new ImageValidator();
    }

    @Test
    void deberiaValidarPngCorrectamente() {
        ImageValidator.ValidatedImage result = validator.validate("foto.png", "image/png", PNG_BYTES);

        assertThat(result.contentType()).isEqualTo("image/png");
        assertThat(result.extension()).isEqualTo("png");
        assertThat(result.size()).isEqualTo(PNG_BYTES.length);
    }

    @Test
    void deberiaValidarJpegYNormalizarExtension() {
        ImageValidator.ValidatedImage result = validator.validate("foto.JPEG", "image/jpeg", JPEG_BYTES);

        assertThat(result.contentType()).isEqualTo("image/jpeg");
        assertThat(result.extension()).isEqualTo("jpg");
        assertThat(result.size()).isEqualTo(JPEG_BYTES.length);
    }

    @Test
    void deberiaValidarWebpCorrectamente() {
        ImageValidator.ValidatedImage result = validator.validate("banner.webp", "image/webp", WEBP_BYTES);

        assertThat(result.contentType()).isEqualTo("image/webp");
        assertThat(result.extension()).isEqualTo("webp");
        assertThat(result.size()).isEqualTo(WEBP_BYTES.length);
    }

    @Test
    void deberiaAceptarOctetStreamCuandoMagicBytesSonValidos() {
        ImageValidator.ValidatedImage result = validator.validate("foto.png", "application/octet-stream", PNG_BYTES);

        assertThat(result.contentType()).isEqualTo("image/png");
    }

    @Test
    void deberiaRechazarArchivoVacioONulo() {
        assertThatThrownBy(() -> validator.validate("vacio.png", "image/png", new byte[0]))
                .isInstanceOf(InvalidImageException.class);

        assertThatThrownBy(() -> validator.validate("nulo.png", "image/png", null))
                .isInstanceOf(InvalidImageException.class);
    }

    @Test
    void deberiaRechazarArchivoMayorA5Mb() {
        byte[] oversized = new byte[(int) ImageValidator.MAX_IMAGE_SIZE_BYTES + 1];
        System.arraycopy(PNG_BYTES, 0, oversized, 0, PNG_BYTES.length);

        assertThatThrownBy(() -> validator.validate("grande.png", "image/png", oversized))
                .isInstanceOf(ImageTooLargeException.class)
                .hasMessageContaining("5 MB");
    }

    @Test
    void deberiaRechazarMagicBytesNoSoportados() {
        byte[] pdfBytes = "%PDF-1.7 documento".getBytes();

        assertThatThrownBy(() -> validator.validate("doc.png", "image/png", pdfBytes))
                .isInstanceOf(InvalidImageException.class)
                .hasMessageContaining("Formato de imagen no permitido");
    }

    @Test
    void deberiaRechazarContentTypeInconsistenteConElContenidoReal() {
        assertThatThrownBy(() -> validator.validate("foto.png", "image/jpeg", PNG_BYTES))
                .isInstanceOf(InvalidImageException.class)
                .hasMessageContaining("Content-Type");
    }

    @Test
    void deberiaRechazarExtensionInconsistenteConElContenidoReal() {
        assertThatThrownBy(() -> validator.validate("falsa.jpg", "image/png", PNG_BYTES))
                .isInstanceOf(InvalidImageException.class)
                .hasMessageContaining("extension");
    }
}
