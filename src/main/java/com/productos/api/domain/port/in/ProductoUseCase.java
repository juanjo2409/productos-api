package com.productos.api.domain.port.in;

import com.productos.api.domain.model.EstadoProducto;
import com.productos.api.domain.model.Producto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface ProductoUseCase {

    Producto crear(CreateProductoCommand command);

    Producto obtenerPorId(UUID id);

    List<Producto> listar(EstadoProducto estadoFiltro);

    Producto actualizar(UUID id, UpdateProductoCommand command);

    void eliminar(UUID id);

    record CreateProductoCommand(
            String nombre,
            String descripcion,
            BigDecimal precio,
            Integer stock,
            EstadoProducto estado
    ) {
    }

    record UpdateProductoCommand(
            String nombre,
            String descripcion,
            BigDecimal precio,
            Integer stock,
            EstadoProducto estado
    ) {
    }
}
