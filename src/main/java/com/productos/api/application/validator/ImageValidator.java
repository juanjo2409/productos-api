package com.productos.api.application.validator;

import com.productos.api.domain.exception.ImageTooLargeException;
import com.productos.api.domain.exception.InvalidImageException;
import com.productos.api.domain.model.ImagenMetadata;

import java.util.Locale;
import java.util.Set;

public class ImageValidator {

    public static final long MAX_IMAGE_SIZE_BYTES = ImagenMetadata.MAX_SIZE_BYTES;

    private static final String MIME_JPEG = "image/jpeg";
    private static final String MIME_PNG = "image/png";
    private static final String MIME_WEBP = "image/webp";

    private static final Set<String> JPEG_MIMES = Set.of("image/jpeg", "image/jpg");
    private static final Set<String> JPEG_EXTENSIONS = Set.of("jpg", "jpeg");

    public ValidatedImage validate(String originalFilename, String declaredContentType, byte[] content) {
        if (content == null || content.length == 0) {
            throw new InvalidImageException("El archivo de imagen es obligatorio y no puede estar vacio.");
        }

        if (content.length > MAX_IMAGE_SIZE_BYTES) {
            throw new ImageTooLargeException("La imagen excede el tamano maximo permitido de 5 MB.");
        }

        DetectedFormat detected = detectFormatByMagicBytes(content);
        if (detected == null) {
            throw new InvalidImageException(
                    "Formato de imagen no permitido o archivo corrupto. Solo se aceptan JPG, PNG o WebP."
            );
        }

        validateDeclaredContentType(declaredContentType, detected);
        validateFileExtension(originalFilename, detected);

        return new ValidatedImage(detected.contentType, detected.extension, content.length);
    }

    private DetectedFormat detectFormatByMagicBytes(byte[] bytes) {
        if (isJpeg(bytes)) {
            return DetectedFormat.JPEG;
        }
        if (isPng(bytes)) {
            return DetectedFormat.PNG;
        }
        if (isWebp(bytes)) {
            return DetectedFormat.WEBP;
        }
        return null;
    }

    private boolean isJpeg(byte[] b) {
        return b.length >= 3
                && (b[0] & 0xFF) == 0xFF
                && (b[1] & 0xFF) == 0xD8
                && (b[2] & 0xFF) == 0xFF;
    }

    private boolean isPng(byte[] b) {
        return b.length >= 8
                && (b[0] & 0xFF) == 0x89
                && b[1] == 0x50 // P
                && b[2] == 0x4E // N
                && b[3] == 0x47 // G
                && b[4] == 0x0D
                && b[5] == 0x0A
                && b[6] == 0x1A
                && b[7] == 0x0A;
    }

    private boolean isWebp(byte[] b) {
        return b.length >= 12
                && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P';
    }

    private void validateDeclaredContentType(String declaredContentType, DetectedFormat detected) {
        if (declaredContentType == null || declaredContentType.isBlank()) {
            return;
        }
        String normalized = declaredContentType.trim().toLowerCase(Locale.ROOT);
        int semicolon = normalized.indexOf(';');
        if (semicolon > 0) {
            normalized = normalized.substring(0, semicolon).trim();
        }
        if ("application/octet-stream".equals(normalized)) {
            return;
        }

        boolean matches = switch (detected) {
            case JPEG -> JPEG_MIMES.contains(normalized);
            case PNG -> MIME_PNG.equals(normalized);
            case WEBP -> MIME_WEBP.equals(normalized);
        };

        if (!matches) {
            throw new InvalidImageException(
                    "El Content-Type '" + declaredContentType + "' no coincide con el formato real de la imagen ("
                            + detected.contentType + ")."
            );
        }
    }

    private void validateFileExtension(String originalFilename, DetectedFormat detected) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return;
        }
        int lastDot = originalFilename.lastIndexOf('.');
        if (lastDot < 0 || lastDot == originalFilename.length() - 1) {
            return;
        }
        String ext = originalFilename.substring(lastDot + 1).trim().toLowerCase(Locale.ROOT);

        boolean matches = switch (detected) {
            case JPEG -> JPEG_EXTENSIONS.contains(ext);
            case PNG -> "png".equals(ext);
            case WEBP -> "webp".equals(ext);
        };

        if (!matches) {
            throw new InvalidImageException(
                    "La extension '." + ext + "' no coincide con el formato real de la imagen ("
                            + detected.extension + ")."
            );
        }
    }

    private enum DetectedFormat {
        JPEG(MIME_JPEG, "jpg"),
        PNG(MIME_PNG, "png"),
        WEBP(MIME_WEBP, "webp");

        private final String contentType;
        private final String extension;

        DetectedFormat(String contentType, String extension) {
            this.contentType = contentType;
            this.extension = extension;
        }
    }

    public record ValidatedImage(
            String contentType,
            String extension,
            long size
    ) {
    }
}
