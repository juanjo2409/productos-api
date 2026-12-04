package com.productos.api.domain.port.out;

import com.productos.api.domain.model.EstadoProducto;
import com.productos.api.domain.model.Producto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductoRepositoryPort {

    Producto save(Producto producto);

    Optional<Producto> findById(UUID id);

    List<Producto> findAll();

    List<Producto> findByEstado(EstadoProducto estado);

    void deleteById(UUID id);
}
