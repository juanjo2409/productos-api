package com.productos.api.infrastructure.in.web.controller;

import com.productos.api.domain.exception.ImageNotFoundException;
import com.productos.api.domain.exception.ImageTooLargeException;
import com.productos.api.domain.model.EstadoProducto;
import com.productos.api.domain.model.ImagenContenido;
import com.productos.api.domain.model.ImagenMetadata;
import com.productos.api.domain.model.Producto;
import com.productos.api.domain.port.in.ProductoImagenUseCase;
import com.productos.api.infrastructure.in.web.mapper.ProductoWebMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ProductoImagenController.class)
@Import(ProductoWebMapper.class)
class ProductoImagenControllerTest {

    private static final Instant NOW = Instant.parse("2026-02-01T10:00:00Z");
    private static final byte[] PNG_BYTES = new byte[]{
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x01
    };

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductoImagenUseCase productoImagenUseCase;

    @Test
    void deberiaSubirImagenYRetornarMetadataEnProductoResponse() throws Exception {
        Producto producto = Producto.crear("Camara", null, new BigDecimal("500.00"), 3, EstadoProducto.ACTIVO, NOW);
        producto.asociarImagen(new ImagenMetadata("productos/1/foto.png", "image/png", PNG_BYTES.length), NOW);

        when(productoImagenUseCase.subirOReemplazarImagen(eq(producto.getId()), any())).thenReturn(producto);

        MockMultipartFile file = new MockMultipartFile("file", "foto.png", "image/png", PNG_BYTES);

        mockMvc.perform(multipart(HttpMethod.PUT, "/api/v1/productos/{id}/imagen", producto.getId())
                        .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tieneImagen").value(true))
                .andExpect(jsonPath("$.imagenUrl").value("/api/v1/productos/" + producto.getId() + "/imagen"))
                .andExpect(jsonPath("$.imagenContentType").value("image/png"));
    }

    @Test
    void deberiaRetornar413CuandoImagenSuperaLimite() throws Exception {
        UUID id = UUID.randomUUID();
        when(productoImagenUseCase.subirOReemplazarImagen(eq(id), any()))
                .thenThrow(new ImageTooLargeException("La imagen excede el tamano maximo permitido de 5 MB."));

        MockMultipartFile file = new MockMultipartFile("file", "enorme.png", "image/png", PNG_BYTES);

        mockMvc.perform(multipart(HttpMethod.PUT, "/api/v1/productos/{id}/imagen", id)
                        .file(file))
                .andExpect(status().isPayloadTooLarge())
                .andExpect(jsonPath("$.title").value("Archivo demasiado grande"));
    }

    @Test
    void deberiaConsultarImagenBinaria() throws Exception {
        UUID id = UUID.randomUUID();
        ImagenContenido contenido = new ImagenContenido(
                new ByteArrayInputStream(PNG_BYTES),
                "image/png",
                PNG_BYTES.length,
                "foto.png"
        );
        when(productoImagenUseCase.consultarImagen(id)).thenReturn(contenido);

        mockMvc.perform(get("/api/v1/productos/{id}/imagen", id))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "image/png"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(content().bytes(PNG_BYTES));
    }

    @Test
    void deberiaRetornar404SiProductoNoTieneImagen() throws Exception {
        UUID id = UUID.randomUUID();
        when(productoImagenUseCase.consultarImagen(id)).thenThrow(new ImageNotFoundException(id));

        mockMvc.perform(get("/api/v1/productos/{id}/imagen", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Imagen no encontrada"));
    }

    @Test
    void deberiaEliminarImagenYRetornarProductoActualizado() throws Exception {
        Producto producto = Producto.crear("Camara", null, new BigDecimal("500.00"), 3, EstadoProducto.ACTIVO, NOW);
        when(productoImagenUseCase.eliminarImagen(producto.getId())).thenReturn(producto);

        mockMvc.perform(delete("/api/v1/productos/{id}/imagen", producto.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tieneImagen").value(false))
                .andExpect(jsonPath("$.imagenUrl").value(nullValue()));
    }
}
