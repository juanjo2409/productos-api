package com.productos.api.infrastructure.in.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.productos.api.domain.exception.ProductoNotFoundException;
import com.productos.api.domain.model.EstadoProducto;
import com.productos.api.domain.model.Producto;
import com.productos.api.domain.port.in.ProductoUseCase;
import com.productos.api.infrastructure.in.web.dto.CreateProductoRequest;
import com.productos.api.infrastructure.in.web.dto.UpdateProductoRequest;
import com.productos.api.infrastructure.in.web.mapper.ProductoWebMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ProductoController.class)
@Import(ProductoWebMapper.class)
class ProductoControllerTest {

    private static final Instant NOW = Instant.parse("2026-02-01T10:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProductoUseCase productoUseCase;

    @Test
    void deberiaCrearProductoYRetornar201ConLocation() throws Exception {
        Producto producto = Producto.crear("Monitor 4K", "IPS 27 pulgadas", new BigDecimal("399.99"), 12, EstadoProducto.ACTIVO, NOW);
        when(productoUseCase.crear(any())).thenReturn(producto);

        CreateProductoRequest request = new CreateProductoRequest(
                "Monitor 4K", "IPS 27 pulgadas", new BigDecimal("399.99"), 12, EstadoProducto.ACTIVO
        );

        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/v1/productos/" + producto.getId())))
                .andExpect(jsonPath("$.id").value(producto.getId().toString()))
                .andExpect(jsonPath("$.nombre").value("Monitor 4K"))
                .andExpect(jsonPath("$.tieneImagen").value(false));
    }

    @Test
    void deberiaRetornar400CuandoRequestDeCreacionEsInvalido() throws Exception {
        CreateProductoRequest requestInvalido = new CreateProductoRequest(
                "", "desc", new BigDecimal("0.00"), -5, EstadoProducto.ACTIVO
        );

        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestInvalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Error de validacion"))
                .andExpect(jsonPath("$.errors.nombre").exists())
                .andExpect(jsonPath("$.errors.precio").exists())
                .andExpect(jsonPath("$.errors.stock").exists());
    }

    @Test
    void deberiaRetornar404CuandoProductoNoExiste() throws Exception {
        UUID id = UUID.randomUUID();
        when(productoUseCase.obtenerPorId(id)).thenThrow(new ProductoNotFoundException(id));

        mockMvc.perform(get("/api/v1/productos/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Producto no encontrado"));
    }

    @Test
    void deberiaListarProductosFiltradosPorEstado() throws Exception {
        Producto producto = Producto.crear("Mouse", null, new BigDecimal("25.00"), 5, EstadoProducto.ACTIVO, NOW);
        when(productoUseCase.listar(EstadoProducto.ACTIVO)).thenReturn(List.of(producto));

        mockMvc.perform(get("/api/v1/productos").param("estado", "ACTIVO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Mouse"))
                .andExpect(jsonPath("$[0].estado").value("ACTIVO"));
    }

    @Test
    void deberiaActualizarYEliminarProducto() throws Exception {
        Producto producto = Producto.crear("Mouse Pro", "Actualizado", new BigDecimal("45.00"), 9, EstadoProducto.INACTIVO, NOW);
        when(productoUseCase.actualizar(eq(producto.getId()), any())).thenReturn(producto);
        doNothing().when(productoUseCase).eliminar(producto.getId());

        UpdateProductoRequest request = new UpdateProductoRequest(
                "Mouse Pro", "Actualizado", new BigDecimal("45.00"), 9, EstadoProducto.INACTIVO
        );

        mockMvc.perform(put("/api/v1/productos/{id}", producto.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Mouse Pro"))
                .andExpect(jsonPath("$.estado").value("INACTIVO"));

        mockMvc.perform(delete("/api/v1/productos/{id}", producto.getId()))
                .andExpect(status().isNoContent());
    }
}
