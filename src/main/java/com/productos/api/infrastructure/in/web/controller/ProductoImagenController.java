package com.productos.api.infrastructure.in.web.controller;

import com.productos.api.domain.exception.InvalidImageException;
import com.productos.api.domain.model.ImagenContenido;
import com.productos.api.domain.model.Producto;
import com.productos.api.domain.port.in.ProductoImagenUseCase;
import com.productos.api.infrastructure.in.web.dto.ProductoResponse;
import com.productos.api.infrastructure.in.web.mapper.ProductoWebMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/productos/{id}/imagen")
@Tag(name = "Imagenes de Productos", description = "Gestion de imagenes almacenadas en contenedor privado")
public class ProductoImagenController {

    private final ProductoImagenUseCase productoImagenUseCase;
    private final ProductoWebMapper mapper;

    public ProductoImagenController(ProductoImagenUseCase productoImagenUseCase, ProductoWebMapper mapper) {
        this.productoImagenUseCase = productoImagenUseCase;
        this.mapper = mapper;
    }

    @PutMapping(
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(
            summary = "Subir o reemplazar imagen",
            description = "Sube una imagen (JPG, PNG o WebP, maximo 5 MB) y la asocia al producto, reemplazando la anterior si existe."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Imagen almacenada y asociada correctamente"),
            @ApiResponse(responseCode = "400", description = "Archivo invalido, vacio o formato no permitido",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "413", description = "La imagen supera el limite de 5 MB",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "502", description = "Error al comunicarse con el almacenamiento de imagenes",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<ProductoResponse> subirOReemplazarImagen(
            @Parameter(description = "Identificador UUID del producto")
            @PathVariable UUID id,
            @Parameter(description = "Archivo de imagen (JPG, PNG o WebP, maximo 5 MB)")
            @RequestPart("file") MultipartFile file
    ) {
        byte[] content = leerBytes(file);
        Producto actualizado = productoImagenUseCase.subirOReemplazarImagen(
                id,
                new ProductoImagenUseCase.UploadImagenCommand(
                        file.getOriginalFilename(),
                        file.getContentType(),
                        content
                )
        );
        return ResponseEntity.ok(mapper.toResponse(actualizado));
    }

    @GetMapping
    @Operation(
            summary = "Consultar imagen del producto",
            description = "Descarga y entrega el contenido binario de la imagen desde el contenedor privado."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Imagen entregada correctamente",
                    content = {
                            @Content(mediaType = "image/jpeg"),
                            @Content(mediaType = "image/png"),
                            @Content(mediaType = "image/webp")
                    }),
            @ApiResponse(responseCode = "404", description = "Producto o imagen no encontrada",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "502", description = "Error al recuperar la imagen del almacenamiento",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<InputStreamResource> consultarImagen(
            @Parameter(description = "Identificador UUID del producto")
            @PathVariable UUID id
    ) {
        ImagenContenido contenido = productoImagenUseCase.consultarImagen(id);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(contenido.contentType()));
        headers.setContentLength(contenido.size());
        headers.setContentDisposition(
                ContentDisposition.inline()
                        .filename(contenido.fileName())
                        .build()
        );
        headers.setCacheControl(CacheControl.noCache().cachePrivate());
        headers.set("X-Content-Type-Options", "nosniff");

        return ResponseEntity.ok()
                .headers(headers)
                .body(new InputStreamResource(contenido.stream()));
    }

    @DeleteMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Eliminar imagen del producto",
            description = "Desasocia la imagen del producto y elimina el archivo del almacenamiento."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Imagen eliminada correctamente"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado o sin imagen asociada",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<ProductoResponse> eliminarImagen(
            @Parameter(description = "Identificador UUID del producto")
            @PathVariable UUID id
    ) {
        Producto actualizado = productoImagenUseCase.eliminarImagen(id);
        return ResponseEntity.ok(mapper.toResponse(actualizado));
    }

    private byte[] leerBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException ex) {
            throw new InvalidImageException("No se pudo leer el contenido del archivo de imagen.");
        }
    }
}
