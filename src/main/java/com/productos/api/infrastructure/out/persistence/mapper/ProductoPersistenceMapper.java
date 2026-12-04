package com.productos.api.infrastructure.out.persistence.mapper;

import com.productos.api.domain.model.ImagenMetadata;
import com.productos.api.domain.model.Producto;
import com.productos.api.infrastructure.out.persistence.entity.ProductoEntity;
import org.springframework.stereotype.Component;

@Component
public class ProductoPersistenceMapper {

    public ProductoEntity toEntity(Producto producto) {
        ImagenMetadata imagen = producto.getImagen();
        return new ProductoEntity(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getStock(),
                imagen != null ? imagen.blobName() : null,
                imagen != null ? imagen.contentType() : null,
                imagen != null ? imagen.size() : null,
                producto.getEstado(),
                producto.getFechaCreacion(),
                producto.getFechaActualizacion()
        );
    }

    public Producto toDomain(ProductoEntity entity) {
        ImagenMetadata imagen = null;
        if (entity.getImagenBlobName() != null
                && entity.getImagenContentType() != null
                && entity.getImagenSize() != null) {
            imagen = new ImagenMetadata(
                    entity.getImagenBlobName(),
                    entity.getImagenContentType(),
                    entity.getImagenSize()
            );
        }

        return Producto.reconstruir(
                entity.getId(),
                entity.getNombre(),
                entity.getDescripcion(),
                entity.getPrecio(),
                entity.getStock(),
                imagen,
                entity.getEstado(),
                entity.getFechaCreacion(),
                entity.getFechaActualizacion()
        );
    }
}
