package com.productos.api.application.service;

import com.productos.api.application.validator.ImageValidator;
import com.productos.api.domain.exception.ImageNotFoundException;
import com.productos.api.domain.exception.ProductoNotFoundException;
import com.productos.api.domain.model.EstadoProducto;
import com.productos.api.domain.model.ImagenContenido;
import com.productos.api.domain.model.ImagenMetadata;
import com.productos.api.domain.model.Producto;
import com.productos.api.domain.port.in.ProductoImagenUseCase;
import com.productos.api.domain.port.out.ImageStoragePort;
import com.productos.api.domain.port.out.ProductoRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoImagenServiceTest {

    private static final Instant FIXED_NOW = Instant.parse("2026-02-01T12:00:00Z");
    private static final byte[] PNG_BYTES = new byte[]{
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x01, 0x02
    };

    @Mock
    private ProductoRepositoryPort productoRepository;

    @Mock
    private ImageStoragePort imageStorage;

    private ProductoImagenService service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);
        service = new ProductoImagenService(productoRepository, imageStorage, new ImageValidator(), clock);
    }

    @Test
    void deberiaSubirImagenYReemplazarBlobAnterior() {
        Producto producto = Producto.crear("Silla", null, new BigDecimal("199.00"), 5, EstadoProducto.ACTIVO, FIXED_NOW.minusSeconds(100));
        producto.asociarImagen(new ImagenMetadata("productos/old/anterior.png", "image/png", 500L), FIXED_NOW.minusSeconds(50));

        when(productoRepository.findById(producto.getId())).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto actualizado = service.subirOReemplazarImagen(
                producto.getId(),
                new ProductoImagenUseCase.UploadImagenCommand("nueva.png", "image/png", PNG_BYTES)
        );

        assertThat(actualizado.tieneImagen()).isTrue();
        assertThat(actualizado.getImagen().blobName()).startsWith("productos/" + producto.getId() + "/").endsWith(".png");
        assertThat(actualizado.getImagen().size()).isEqualTo(PNG_BYTES.length);

        verify(imageStorage).upload(eq(actualizado.getImagen().blobName()), eq(PNG_BYTES), eq("image/png"));
        verify(imageStorage).deleteIfExists("productos/old/anterior.png");
    }

    @Test
    void deberiaCompensarBlobSubidoSiFallaPersistencia() {
        Producto producto = Producto.crear("Mesa", null, new BigDecimal("250.00"), 2, EstadoProducto.ACTIVO, FIXED_NOW);
        when(productoRepository.findById(producto.getId())).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenThrow(new RuntimeException("DB error"));

        assertThatThrownBy(() -> service.subirOReemplazarImagen(
                producto.getId(),
                new ProductoImagenUseCase.UploadImagenCommand("mesa.png", "image/png", PNG_BYTES)
        )).isInstanceOf(RuntimeException.class).hasMessage("DB error");

        ArgumentCaptor<String> blobCaptor = ArgumentCaptor.forClass(String.class);
        verify(imageStorage).upload(blobCaptor.capture(), eq(PNG_BYTES), eq("image/png"));
        verify(imageStorage).deleteIfExists(blobCaptor.getValue());
    }

    @Test
    void deberiaConsultarImagenExistente() {
        Producto producto = Producto.crear("Teclado", null, new BigDecimal("99.00"), 10, EstadoProducto.ACTIVO, FIXED_NOW);
        producto.asociarImagen(new ImagenMetadata("productos/1/foto.png", "image/png", PNG_BYTES.length), FIXED_NOW);
        ImagenContenido contenido = new ImagenContenido(new ByteArrayInputStream(PNG_BYTES), "image/png", PNG_BYTES.length, "foto.png");

        when(productoRepository.findById(producto.getId())).thenReturn(Optional.of(producto));
        when(imageStorage.download("productos/1/foto.png")).thenReturn(contenido);

        ImagenContenido resultado = service.consultarImagen(producto.getId());

        assertThat(resultado.contentType()).isEqualTo("image/png");
        assertThat(resultado.fileName()).isEqualTo("foto.png");
    }

    @Test
    void deberiaLanzarImageNotFoundSiProductoNoTieneImagen() {
        Producto producto = Producto.crear("Teclado", null, new BigDecimal("99.00"), 10, EstadoProducto.ACTIVO, FIXED_NOW);
        when(productoRepository.findById(producto.getId())).thenReturn(Optional.of(producto));

        assertThatThrownBy(() -> service.consultarImagen(producto.getId()))
                .isInstanceOf(ImageNotFoundException.class);
    }

    @Test
    void deberiaLanzarProductoNotFoundAlEliminarImagenDeProductoInexistente() {
        UUID id = UUID.randomUUID();
        when(productoRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminarImagen(id))
                .isInstanceOf(ProductoNotFoundException.class);
    }

    @Test
    void deberiaEliminarImagenYLimpiaBlob() {
        Producto producto = Producto.crear("Teclado", null, new BigDecimal("99.00"), 10, EstadoProducto.ACTIVO, FIXED_NOW);
        producto.asociarImagen(new ImagenMetadata("productos/1/foto.png", "image/png", 100L), FIXED_NOW);
        when(productoRepository.findById(producto.getId())).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto actualizado = service.eliminarImagen(producto.getId());

        assertThat(actualizado.tieneImagen()).isFalse();
        verify(imageStorage).deleteIfExists("productos/1/foto.png");
    }
}
