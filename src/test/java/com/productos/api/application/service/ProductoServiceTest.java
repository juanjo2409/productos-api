package com.productos.api.application.service;

import com.productos.api.domain.exception.ImageStorageException;
import com.productos.api.domain.exception.ProductoNotFoundException;
import com.productos.api.domain.model.EstadoProducto;
import com.productos.api.domain.model.ImagenMetadata;
import com.productos.api.domain.model.Producto;
import com.productos.api.domain.port.in.ProductoUseCase;
import com.productos.api.domain.port.out.ImageStoragePort;
import com.productos.api.domain.port.out.ProductoRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    private static final Instant FIXED_NOW = Instant.parse("2026-02-01T08:00:00Z");

    @Mock
    private ProductoRepositoryPort productoRepository;

    @Mock
    private ImageStoragePort imageStorage;

    private ProductoService service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);
        service = new ProductoService(productoRepository, imageStorage, clock);
    }

    @Test
    void deberiaCrearYGuardarProducto() {
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto creado = service.crear(new ProductoUseCase.CreateProductoCommand(
                "Laptop Pro", "16GB RAM", new BigDecimal("1499.99"), 10, EstadoProducto.ACTIVO
        ));

        assertThat(creado.getNombre()).isEqualTo("Laptop Pro");
        assertThat(creado.getFechaCreacion()).isEqualTo(FIXED_NOW);
        verify(productoRepository).save(any(Producto.class));
    }

    @Test
    void deberiaLanzarExcepcionSiProductoNoExiste() {
        UUID id = UUID.randomUUID();
        when(productoRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtenerPorId(id))
                .isInstanceOf(ProductoNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void deberiaListarTodosOFiltrarPorEstado() {
        Producto p1 = Producto.crear("P1", null, new BigDecimal("10.00"), 1, EstadoProducto.ACTIVO, FIXED_NOW);
        when(productoRepository.findAll()).thenReturn(List.of(p1));
        when(productoRepository.findByEstado(EstadoProducto.ACTIVO)).thenReturn(List.of(p1));

        assertThat(service.listar(null)).hasSize(1);
        verify(productoRepository).findAll();

        assertThat(service.listar(EstadoProducto.ACTIVO)).hasSize(1);
        verify(productoRepository).findByEstado(EstadoProducto.ACTIVO);
    }

    @Test
    void deberiaActualizarProductoExistente() {
        Producto existente = Producto.crear("Original", "Desc", new BigDecimal("50.00"), 2, EstadoProducto.ACTIVO, FIXED_NOW.minusSeconds(3600));
        when(productoRepository.findById(existente.getId())).thenReturn(Optional.of(existente));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto actualizado = service.actualizar(
                existente.getId(),
                new ProductoUseCase.UpdateProductoCommand("Actualizado", "Nueva", new BigDecimal("75.00"), 8, EstadoProducto.INACTIVO)
        );

        assertThat(actualizado.getNombre()).isEqualTo("Actualizado");
        assertThat(actualizado.getEstado()).isEqualTo(EstadoProducto.INACTIVO);
        assertThat(actualizado.getFechaActualizacion()).isEqualTo(FIXED_NOW);
    }

    @Test
    void deberiaEliminarProductoYSuImagenAsociada() {
        Producto producto = Producto.crear("Camara", null, new BigDecimal("300.00"), 4, EstadoProducto.ACTIVO, FIXED_NOW);
        producto.asociarImagen(new ImagenMetadata("productos/camara/img.jpg", "image/jpeg", 2048L), FIXED_NOW);
        when(productoRepository.findById(producto.getId())).thenReturn(Optional.of(producto));

        service.eliminar(producto.getId());

        verify(productoRepository).deleteById(producto.getId());
        verify(imageStorage).deleteIfExists("productos/camara/img.jpg");
    }

    @Test
    void noDeberiaFallarEliminacionDeProductoSiFallaLimpiezaDelBlob() {
        Producto producto = Producto.crear("Camara", null, new BigDecimal("300.00"), 4, EstadoProducto.ACTIVO, FIXED_NOW);
        producto.asociarImagen(new ImagenMetadata("productos/camara/img.jpg", "image/jpeg", 2048L), FIXED_NOW);
        when(productoRepository.findById(producto.getId())).thenReturn(Optional.of(producto));
        doThrow(new ImageStorageException("Error temporal")).when(imageStorage).deleteIfExists("productos/camara/img.jpg");

        service.eliminar(producto.getId());

        verify(productoRepository).deleteById(producto.getId());
    }

    @Test
    void deberiaEliminarProductoSinImagenSinLlamarAlStorage() {
        Producto producto = Producto.crear("Cable", null, new BigDecimal("9.99"), 20, EstadoProducto.ACTIVO, FIXED_NOW);
        when(productoRepository.findById(producto.getId())).thenReturn(Optional.of(producto));

        service.eliminar(producto.getId());

        verify(productoRepository).deleteById(producto.getId());
        verify(imageStorage, never()).deleteIfExists(any());
    }
}
