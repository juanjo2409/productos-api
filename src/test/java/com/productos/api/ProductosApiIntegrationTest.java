package com.productos.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.productos.api.domain.model.EstadoProducto;
import com.productos.api.infrastructure.in.web.dto.CreateProductoRequest;
import com.productos.api.infrastructure.in.web.dto.UpdateProductoRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductosApiIntegrationTest {

    private static final byte[] PNG_BYTES = new byte[]{
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x00, 0x00, 0x0D
    };

    @TempDir
    static Path tempStorageDir;

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("azure.storage.local-directory", () -> tempStorageDir.toString());
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deberiaEjecutarCicloCompletoDeProductoEImagen() throws Exception {
        // 1. Crear producto
        CreateProductoRequest createRequest = new CreateProductoRequest(
                "Teclado Mecanico",
                "Switches tactiles en espanol",
                new BigDecimal("129.99"),
                20,
                EstadoProducto.ACTIVO
        );

        MvcResult createResult = mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Teclado Mecanico"))
                .andExpect(jsonPath("$.tieneImagen").value(false))
                .andReturn();

        JsonNode createdJson = objectMapper.readTree(createResult.getResponse().getContentAsString());
        String productoId = createdJson.get("id").asText();
        assertThat(productoId).isNotBlank();

        // 2. Subir imagen valida
        MockMultipartFile pngFile = new MockMultipartFile("file", "teclado.png", "image/png", PNG_BYTES);
        mockMvc.perform(multipart(HttpMethod.PUT, "/api/v1/productos/{id}/imagen", productoId)
                        .file(pngFile))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tieneImagen").value(true))
                .andExpect(jsonPath("$.imagenUrl").value("/api/v1/productos/" + productoId + "/imagen"))
                .andExpect(jsonPath("$.imagenContentType").value("image/png"))
                .andExpect(jsonPath("$.imagenSize").value(PNG_BYTES.length));

        // 3. Descargar imagen
        mockMvc.perform(get("/api/v1/productos/{id}/imagen", productoId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(content().bytes(PNG_BYTES));

        // 4. Actualizar producto
        UpdateProductoRequest updateRequest = new UpdateProductoRequest(
                "Teclado Mecanico Pro",
                "Switches tactiles con teclas PBT",
                new BigDecimal("149.99"),
                15,
                EstadoProducto.INACTIVO
        );

        mockMvc.perform(put("/api/v1/productos/{id}", productoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Teclado Mecanico Pro"))
                .andExpect(jsonPath("$.estado").value("INACTIVO"))
                .andExpect(jsonPath("$.tieneImagen").value(true));

        // 5. Eliminar imagen
        mockMvc.perform(delete("/api/v1/productos/{id}/imagen", productoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tieneImagen").value(false));

        // 6. Consultar imagen tras eliminarla -> 404
        mockMvc.perform(get("/api/v1/productos/{id}/imagen", productoId))
                .andExpect(status().isNotFound());

        // 7. Eliminar producto -> 204 y luego 404 al consultar
        mockMvc.perform(delete("/api/v1/productos/{id}", productoId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/productos/{id}", productoId))
                .andExpect(status().isNotFound());
    }
}
