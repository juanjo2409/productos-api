package com.productos.api.infrastructure.in.web.controller;

import com.productos.api.domain.model.EstadoProducto;
import com.productos.api.domain.model.Producto;
import com.productos.api.domain.port.in.ProductoUseCase;
import com.productos.api.infrastructure.in.web.dto.CreateProductoRequest;
import com.productos.api.infrastructure.in.web.dto.ProductoResponse;
import com.productos.api.infrastructure.in.web.dto.UpdateProductoRequest;
import com.productos.api.infrastructure.in.web.mapper.ProductoWebMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/v1/productos", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Productos", description = "Operaciones CRUD para la gestion del catalogo de productos")
public class ProductoController {

    private final ProductoUseCase productoUseCase;
    private final ProductoWebMapper mapper;

    public ProductoController(ProductoUseCase productoUseCase, ProductoWebMapper mapper) {
        this.productoUseCase = productoUseCase;
        this.mapper = mapper;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Crear producto", description = "Registra un nuevo producto en el catalogo.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody CreateProductoRequest request) {
        Producto creado = productoUseCase.crear(mapper.toCreateCommand(request));
        ProductoResponse response = mapper.toResponse(creado);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    @Operation(summary = "Listar productos", description = "Devuelve los productos ordenados del mas reciente al mas antiguo, con filtro opcional por estado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente"),
            @ApiResponse(responseCode = "400", description = "Parametro de filtro invalido",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<List<ProductoResponse>> listar(
            @Parameter(description = "Filtro opcional por estado (ACTIVO o INACTIVO)")
            @RequestParam(name = "estado", required = false) EstadoProducto estado
    ) {
        List<ProductoResponse> productos = productoUseCase.listar(estado)
                .stream()
                .map(mapper::toResponse)
                .toList();

        return ResponseEntity.ok(productos);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto por ID", description = "Consulta el detalle de un producto especifico.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "400", description = "UUID con formato invalido",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<ProductoResponse> obtenerPorId(
            @Parameter(description = "Identificador UUID del producto")
            @PathVariable UUID id
    ) {
        Producto producto = productoUseCase.obtenerPorId(id);
        return ResponseEntity.ok(mapper.toResponse(producto));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Actualizar producto", description = "Actualiza los datos de un producto existente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto actualizado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<ProductoResponse> actualizar(
            @Parameter(description = "Identificador UUID del producto")
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProductoRequest request
    ) {
        Producto actualizado = productoUseCase.actualizar(id, mapper.toUpdateCommand(request));
        return ResponseEntity.ok(mapper.toResponse(actualizado));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto", description = "Elimina un producto y su imagen asociada en el almacenamiento si existe.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Producto eliminado correctamente"),
            @ApiResponse(responseCode = "400", description = "UUID con formato invalido",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "Identificador UUID del producto")
            @PathVariable UUID id
    ) {
        productoUseCase.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
