package com.productos.api.domain.model;

import com.productos.api.domain.exception.DomainValidationException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Producto {

    public static final int MAX_NOMBRE_LENGTH = 150;
    public static final int MAX_DESCRIPCION_LENGTH = 2000;
    public static final BigDecimal MAX_PRECIO = new BigDecimal("9999999999.99");

    private final UUID id;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private int stock;
    private ImagenMetadata imagen;
    private EstadoProducto estado;
    private final Instant fechaCreacion;
    private Instant fechaActualizacion;

    private Producto(
            UUID id,
            String nombre,
            String descripcion,
            BigDecimal precio,
            int stock,
            ImagenMetadata imagen,
            EstadoProducto estado,
            Instant fechaCreacion,
            Instant fechaActualizacion
    ) {
        this.id = Objects.requireNonNull(id, "El ID del producto es obligatorio.");
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.stock = stock;
        this.imagen = imagen;
        this.estado = estado;
        this.fechaCreacion = Objects.requireNonNull(fechaCreacion, "La fecha de creacion es obligatoria.");
        this.fechaActualizacion = Objects.requireNonNull(fechaActualizacion, "La fecha de actualizacion es obligatoria.");
    }

    public static Producto crear(
            String nombre,
            String descripcion,
            BigDecimal precio,
            Integer stock,
            EstadoProducto estado,
            Instant ahora
    ) {
        Objects.requireNonNull(ahora, "La marca temporal es obligatoria.");
        String nombreLimpio = validarNombre(nombre);
        BigDecimal precioValido = validarPrecio(precio);
        int stockValido = validarStock(stock);
        EstadoProducto estadoFinal = estado != null ? estado : EstadoProducto.ACTIVO;

        return new Producto(
                UUID.randomUUID(),
                nombreLimpio,
                normalizarDescripcion(descripcion),
                precioValido,
                stockValido,
                null,
                estadoFinal,
                ahora,
                ahora
        );
    }

    public static Producto reconstruir(
            UUID id,
            String nombre,
            String descripcion,
            BigDecimal precio,
            int stock,
            ImagenMetadata imagen,
            EstadoProducto estado,
            Instant fechaCreacion,
            Instant fechaActualizacion
    ) {
        return new Producto(
                id,
                validarNombre(nombre),
                normalizarDescripcion(descripcion),
                validarPrecio(precio),
                validarStock(stock),
                imagen,
                Objects.requireNonNull(estado, "El estado del producto es obligatorio."),
                fechaCreacion,
                fechaActualizacion
        );
    }

    public void actualizar(
            String nombre,
            String descripcion,
            BigDecimal precio,
            Integer stock,
            EstadoProducto estado,
            Instant ahora
    ) {
        Objects.requireNonNull(ahora, "La marca temporal es obligatoria.");
        this.nombre = validarNombre(nombre);
        this.descripcion = normalizarDescripcion(descripcion);
        this.precio = validarPrecio(precio);
        this.stock = validarStock(stock);
        if (estado != null) {
            this.estado = estado;
        }
        this.fechaActualizacion = ahora;
    }

    public void asociarImagen(ImagenMetadata nuevaImagen, Instant ahora) {
        Objects.requireNonNull(ahora, "La marca temporal es obligatoria.");
        if (nuevaImagen == null) {
            throw new DomainValidationException("Los metadatos de la imagen son obligatorios.");
        }
        this.imagen = nuevaImagen;
        this.fechaActualizacion = ahora;
    }

    public void eliminarImagen(Instant ahora) {
        Objects.requireNonNull(ahora, "La marca temporal es obligatoria.");
        this.imagen = null;
        this.fechaActualizacion = ahora;
    }

    public boolean tieneImagen() {
        return this.imagen != null;
    }

    private static String validarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new DomainValidationException("El nombre del producto es obligatorio.");
        }
        String trimmed = nombre.trim();
        if (trimmed.length() > MAX_NOMBRE_LENGTH) {
            throw new DomainValidationException(
                    "El nombre del producto no puede superar los " + MAX_NOMBRE_LENGTH + " caracteres."
            );
        }
        return trimmed;
    }

    private static String normalizarDescripcion(String descripcion) {
        if (descripcion == null) {
            return null;
        }
        String trimmed = descripcion.trim();
        if (trimmed.length() > MAX_DESCRIPCION_LENGTH) {
            throw new DomainValidationException(
                    "La descripcion del producto no puede superar los " + MAX_DESCRIPCION_LENGTH + " caracteres."
            );
        }
        return trimmed;
    }

    private static BigDecimal validarPrecio(BigDecimal precio) {
        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainValidationException("El precio del producto debe ser mayor que cero.");
        }
        if (precio.compareTo(MAX_PRECIO) > 0) {
            throw new DomainValidationException("El precio del producto excede el limite permitido.");
        }
        if (precio.stripTrailingZeros().scale() > 2) {
            throw new DomainValidationException("El precio del producto no puede tener mas de 2 decimales.");
        }
        return precio;
    }

    private static int validarStock(Integer stock) {
        if (stock == null || stock < 0) {
            throw new DomainValidationException("El stock del producto no puede ser negativo.");
        }
        return stock;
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

    public ImagenMetadata getImagen() {
        return imagen;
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
