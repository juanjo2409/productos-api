package com.productos.api.infrastructure.in.web.mapper;

import com.productos.api.domain.model.ImagenMetadata;
import com.productos.api.domain.model.Producto;
import com.productos.api.domain.port.in.ProductoUseCase;
import com.productos.api.infrastructure.in.web.dto.CreateProductoRequest;
import com.productos.api.infrastructure.in.web.dto.ProductoResponse;
import com.productos.api.infrastructure.in.web.dto.UpdateProductoRequest;
import org.springframework.stereotype.Component;

@Component
public class ProductoWebMapper {

    public ProductoUseCase.CreateProductoCommand toCreateCommand(CreateProductoRequest request) {
        return new ProductoUseCase.CreateProductoCommand(
                request.nombre(),
                request.descripcion(),
                request.precio(),
                request.stock(),
                request.estado()
        );
    }

    public ProductoUseCase.UpdateProductoCommand toUpdateCommand(UpdateProductoRequest request) {
        return new ProductoUseCase.UpdateProductoCommand(
                request.nombre(),
                request.descripcion(),
                request.precio(),
                request.stock(),
                request.estado()
        );
    }

    public ProductoResponse toResponse(Producto producto) {
        ImagenMetadata imagen = producto.getImagen();
        boolean tieneImagen = imagen != null;
        String imagenUrl = tieneImagen ? "/api/v1/productos/" + producto.getId() + "/imagen" : null;

        return new ProductoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getStock(),
                tieneImagen,
                imagenUrl,
                tieneImagen ? imagen.contentType() : null,
                tieneImagen ? imagen.size() : null,
                producto.getEstado(),
                producto.getFechaCreacion(),
                producto.getFechaActualizacion()
        );
    }
}
