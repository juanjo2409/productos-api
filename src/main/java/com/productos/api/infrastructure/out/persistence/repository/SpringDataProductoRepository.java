package com.productos.api.infrastructure.out.persistence.repository;

import com.productos.api.domain.model.EstadoProducto;
import com.productos.api.infrastructure.out.persistence.entity.ProductoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataProductoRepository extends JpaRepository<ProductoEntity, UUID> {

    List<ProductoEntity> findAllByOrderByFechaCreacionDesc();

    List<ProductoEntity> findByEstadoOrderByFechaCreacionDesc(EstadoProducto estado);
}
