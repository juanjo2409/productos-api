package com.productos.api.infrastructure.out.persistence.entity;

import com.productos.api.domain.model.EstadoProducto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "productos")
public class ProductoEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "precio", nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(name = "stock", nullable = false)
    private int stock;

    @Column(name = "imagen_blob_name", length = 255)
    private String imagenBlobName;

    @Column(name = "imagen_content_type", length = 50)
    private String imagenContentType;

    @Column(name = "imagen_size")
    private Long imagenSize;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoProducto estado;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;

    @Column(name = "fecha_actualizacion", nullable = false)
    private Instant fechaActualizacion;

    protected ProductoEntity() {
    }

    public ProductoEntity(
            UUID id,
            String nombre,
            String descripcion,
            BigDecimal precio,
            int stock,
            String imagenBlobName,
            String imagenContentType,
            Long imagenSize,
            EstadoProducto estado,
            Instant fechaCreacion,
            Instant fechaActualizacion
    ) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.stock = stock;
        this.imagenBlobName = imagenBlobName;
        this.imagenContentType = imagenContentType;
        this.imagenSize = imagenSize;
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
    }

    public UUID getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public int getStock() {
        return stock;
    }

    public String getImagenBlobName() {
        return imagenBlobName;
    }

    public String getImagenContentType() {
        return imagenContentType;
    }

    public Long getImagenSize() {
        return imagenSize;
    }

    public EstadoProducto getEstado() {
        return estado;
    }

    public Instant getFechaCreacion() {
        return fechaCreacion;
    }

    public Instant getFechaActualizacion() {
        return fechaActualizacion;
    }
}
