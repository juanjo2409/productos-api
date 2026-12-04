package com.productos.api.infrastructure.in.web.dto;

import com.productos.api.domain.model.EstadoProducto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Datos de entrada para crear un nuevo producto")
public record CreateProductoRequest(
        @Schema(description = "Nombre del producto", example = "Teclado Mecanico RGB", maxLength = 150)
        @NotBlank(message = "El nombre del producto es obligatorio.")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres.")
        String nombre,

        @Schema(description = "Descripcion detallada del producto", example = "Teclado mecanico switches tactiles en espanol")
        @Size(max = 2000, message = "La descripcion no puede superar los 2000 caracteres.")
        String descripcion,

        @Schema(description = "Precio unitario mayor que cero", example = "129.99")
        @NotNull(message = "El precio es obligatorio.")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor que cero.")
        @Digits(integer = 10, fraction = 2, message = "El precio debe tener hasta 10 enteros y 2 decimales.")
        BigDecimal precio,

        @Schema(description = "Unidades disponibles en inventario (no negativo)", example = "25")
        @NotNull(message = "El stock es obligatorio.")
        @Min(value = 0, message = "El stock no puede ser negativo.")
        Integer stock,

        @Schema(description = "Estado del producto (opcional, por defecto ACTIVO)", example = "ACTIVO")
        EstadoProducto estado
) {
}
