package com.productos.api.infrastructure.out.persistence.adapter;

import com.productos.api.domain.model.EstadoProducto;
import com.productos.api.domain.model.Producto;
import com.productos.api.domain.port.out.ProductoRepositoryPort;
import com.productos.api.infrastructure.out.persistence.entity.ProductoEntity;
import com.productos.api.infrastructure.out.persistence.mapper.ProductoPersistenceMapper;
import com.productos.api.infrastructure.out.persistence.repository.SpringDataProductoRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ProductoPersistenceAdapter implements ProductoRepositoryPort {

    private final SpringDataProductoRepository jpaRepository;
    private final ProductoPersistenceMapper mapper;

    public ProductoPersistenceAdapter(
            SpringDataProductoRepository jpaRepository,
            ProductoPersistenceMapper mapper
    ) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public Producto save(Producto producto) {
        ProductoEntity saved = jpaRepository.save(mapper.toEntity(producto));
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Producto> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> findAll() {
        return jpaRepository.findAllByOrderByFechaCreacionDesc()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> findByEstado(EstadoProducto estado) {
        return jpaRepository.findByEstadoOrderByFechaCreacionDesc(estado)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
