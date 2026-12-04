package com.productos.api.infrastructure.in.web.dto;

import com.productos.api.domain.model.EstadoProducto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Schema(description = "Representacion publica de un producto")
public record ProductoResponse(
        @Schema(description = "Identificador unico del producto")
        UUID id,

        @Schema(description = "Nombre del producto")
        String nombre,

        @Schema(description = "Descripcion del producto")
        String descripcion,

        @Schema(description = "Precio unitario")
        BigDecimal precio,

        @Schema(description = "Stock disponible")
        int stock,

        @Schema(description = "Indica si el producto cuenta con una imagen almacenada")
        boolean tieneImagen,

        @Schema(description = "Ruta relativa de la API para consultar la imagen desde el contenedor privado")
        String imagenUrl,

        @Schema(description = "Tipo MIME de la imagen asociada")
        String imagenContentType,

        @Schema(description = "Tamano en bytes de la imagen asociada")
        Long imagenSize,

        @Schema(description = "Estado actual del producto")
        EstadoProducto estado,

        @Schema(description = "Fecha y hora de creacion (UTC)")
        Instant fechaCreacion,

        @Schema(description = "Fecha y hora de ultima actualizacion (UTC)")
        Instant fechaActualizacion
) {
}
