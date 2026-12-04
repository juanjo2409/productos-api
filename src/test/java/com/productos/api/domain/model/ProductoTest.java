package com.productos.api.domain.model;

import com.productos.api.domain.exception.DomainValidationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductoTest {

    private static final Instant AHORA = Instant.parse("2026-01-15T10:00:00Z");
    private static final Instant DESPUES = Instant.parse("2026-01-16T12:30:00Z");

    @Test
    void deberiaCrearProductoValidoConEstadoActivoPorDefecto() {
        Producto producto = Producto.crear(
                "  Teclado Mecanico  ",
                "  Switches tactiles  ",
                new BigDecimal("129.99"),
                15,
                null,
                AHORA
        );

        assertThat(producto.getId()).isNotNull();
        assertThat(producto.getNombre()).isEqualTo("Teclado Mecanico");
        assertThat(producto.getDescripcion()).isEqualTo("Switches tactiles");
        assertThat(producto.getPrecio()).isEqualByComparingTo("129.99");
        assertThat(producto.getStock()).isEqualTo(15);
        assertThat(producto.getEstado()).isEqualTo(EstadoProducto.ACTIVO);
        assertThat(producto.tieneImagen()).isFalse();
        assertThat(producto.getFechaCreacion()).isEqualTo(AHORA);
        assertThat(producto.getFechaActualizacion()).isEqualTo(AHORA);
    }

    @Test
    void deberiaRechazarNombreVacioOExcesivo() {
        assertThatThrownBy(() -> Producto.crear("   ", "desc", new BigDecimal("10.00"), 1, EstadoProducto.ACTIVO, AHORA))
                .isInstanceOf(DomainValidationException.class)
                .hasMessageContaining("nombre");

        String nombreLargo = "a".repeat(Producto.MAX_NOMBRE_LENGTH + 1);
        assertThatThrownBy(() -> Producto.crear(nombreLargo, "desc", new BigDecimal("10.00"), 1, EstadoProducto.ACTIVO, AHORA))
                .isInstanceOf(DomainValidationException.class)
                .hasMessageContaining("150");
    }

    @Test
    void deberiaRechazarDescripcionExcesiva() {
        String descripcionLarga = "d".repeat(Producto.MAX_DESCRIPCION_LENGTH + 1);
        assertThatThrownBy(() -> Producto.crear("Monitor", descripcionLarga, new BigDecimal("200.00"), 5, EstadoProducto.ACTIVO, AHORA))
                .isInstanceOf(DomainValidationException.class)
                .hasMessageContaining("2000");
    }

    @Test
    void deberiaRechazarPrecioInvalido() {
        assertThatThrownBy(() -> Producto.crear("Mouse", null, BigDecimal.ZERO, 1, EstadoProducto.ACTIVO, AHORA))
                .isInstanceOf(DomainValidationException.class);

        assertThatThrownBy(() -> Producto.crear("Mouse", null, new BigDecimal("-5.00"), 1, EstadoProducto.ACTIVO, AHORA))
                .isInstanceOf(DomainValidationException.class);

        assertThatThrownBy(() -> Producto.crear("Mouse", null, new BigDecimal("10.999"), 1, EstadoProducto.ACTIVO, AHORA))
                .isInstanceOf(DomainValidationException.class)
                .hasMessageContaining("2 decimales");
    }

    @Test
    void deberiaRechazarStockNegativo() {
        assertThatThrownBy(() -> Producto.crear("Mouse", null, new BigDecimal("25.00"), -1, EstadoProducto.ACTIVO, AHORA))
                .isInstanceOf(DomainValidationException.class)
                .hasMessageContaining("stock");
    }

    @Test
    void deberiaActualizarCamposYFechaActualizacionConservandoCreacion() {
        Producto producto = Producto.crear("Mouse", "Optico", new BigDecimal("20.00"), 5, EstadoProducto.ACTIVO, AHORA);

        producto.actualizar("Mouse Pro", "Inalambrico", new BigDecimal("49.50"), 10, EstadoProducto.INACTIVO, DESPUES);

        assertThat(producto.getNombre()).isEqualTo("Mouse Pro");
        assertThat(producto.getDescripcion()).isEqualTo("Inalambrico");
        assertThat(producto.getPrecio()).isEqualByComparingTo("49.50");
        assertThat(producto.getStock()).isEqualTo(10);
        assertThat(producto.getEstado()).isEqualTo(EstadoProducto.INACTIVO);
        assertThat(producto.getFechaCreacion()).isEqualTo(AHORA);
        assertThat(producto.getFechaActualizacion()).isEqualTo(DESPUES);
    }

    @Test
    void deberiaAsociarYEliminarImagen() {
        Producto producto = Producto.crear("Audifonos", null, new BigDecimal("80.00"), 3, EstadoProducto.ACTIVO, AHORA);
        ImagenMetadata metadata = new ImagenMetadata("productos/1/foto.png", "image/png", 1024L);

        producto.asociarImagen(metadata, DESPUES);
        assertThat(producto.tieneImagen()).isTrue();
        assertThat(producto.getImagen()).isEqualTo(metadata);
        assertThat(producto.getFechaActualizacion()).isEqualTo(DESPUES);

        Instant masTarde = DESPUES.plusSeconds(60);
        producto.eliminarImagen(masTarde);
        assertThat(producto.tieneImagen()).isFalse();
        assertThat(producto.getImagen()).isNull();
        assertThat(producto.getFechaActualizacion()).isEqualTo(masTarde);
    }
}
