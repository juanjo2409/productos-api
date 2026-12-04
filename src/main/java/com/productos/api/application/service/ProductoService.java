package com.productos.api.application.service;

import com.productos.api.domain.exception.ProductoNotFoundException;
import com.productos.api.domain.model.EstadoProducto;
import com.productos.api.domain.model.Producto;
import com.productos.api.domain.port.in.ProductoUseCase;
import com.productos.api.domain.port.out.ImageStoragePort;
import com.productos.api.domain.port.out.ProductoRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class ProductoService implements ProductoUseCase {

    private static final Logger log = LoggerFactory.getLogger(ProductoService.class);

    private final ProductoRepositoryPort productoRepository;
    private final ImageStoragePort imageStorage;
    private final Clock clock;

    public ProductoService(
            ProductoRepositoryPort productoRepository,
            ImageStoragePort imageStorage,
            Clock clock
    ) {
        this.productoRepository = Objects.requireNonNull(productoRepository, "productoRepository es obligatorio");
        this.imageStorage = Objects.requireNonNull(imageStorage, "imageStorage es obligatorio");
        this.clock = Objects.requireNonNull(clock, "clock es obligatorio");
    }

    @Override
    public Producto crear(CreateProductoCommand command) {
        Objects.requireNonNull(command, "El comando de creacion es obligatorio.");
        Producto nuevo = Producto.crear(
                command.nombre(),
                command.descripcion(),
                command.precio(),
                command.stock(),
                command.estado(),
                clock.instant()
        );
        return productoRepository.save(nuevo);
    }

    @Override
    public Producto obtenerPorId(UUID id) {
        Objects.requireNonNull(id, "El ID del producto es obligatorio.");
        return productoRepository.findById(id)
                .orElseThrow(() -> new ProductoNotFoundException(id));
    }

    @Override
    public List<Producto> listar(EstadoProducto estadoFiltro) {
        if (estadoFiltro != null) {
            return productoRepository.findByEstado(estadoFiltro);
        }
        return productoRepository.findAll();
    }

    @Override
    public Producto actualizar(UUID id, UpdateProductoCommand command) {
        Objects.requireNonNull(command, "El comando de actualizacion es obligatorio.");
        Producto producto = obtenerPorId(id);
        producto.actualizar(
                command.nombre(),
                command.descripcion(),
                command.precio(),
                command.stock(),
                command.estado(),
                clock.instant()
        );
        return productoRepository.save(producto);
    }

    @Override
    public void eliminar(UUID id) {
        Producto producto = obtenerPorId(id);
        String blobName = producto.tieneImagen() ? producto.getImagen().blobName() : null;

        productoRepository.deleteById(id);

        if (blobName != null) {
            safeDeleteBlob(blobName);
        }
    }

    private void safeDeleteBlob(String blobName) {
        try {
            imageStorage.deleteIfExists(blobName);
        } catch (RuntimeException ex) {
            log.warn("No se pudo eliminar el blob huerfano '{}' tras eliminar el producto.", blobName, ex);
        }
    }
}
