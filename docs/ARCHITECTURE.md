# Arquitectura de `productos-api`

## 1. Arquitectura Hexagonal (Ports & Adapters)

El proyecto separa estrictamente la logica de negocio de los detalles de infraestructura:

```text
src/main/java/com/productos/api
├── domain/                       # Nucleo puro (sin dependencias de Spring ni JPA)
│   ├── exception/                # Excepciones de negocio tipadas
│   ├── model/                    # Entidad de dominio Producto, Value Objects y Enums
│   └── port/
│       ├── in/                   # Casos de uso (ProductoUseCase, ProductoImagenUseCase)
│       └── out/                  # Contratos de salida (ProductoRepositoryPort, ImageStoragePort)
├── application/                  # Orquestacion de casos de uso y validadores
│   ├── service/                  # ProductoService, ProductoImagenService
│   └── validator/                # ImageValidator (validacion por magic bytes)
└── infrastructure/               # Adaptadores y configuracion de Spring Boot
    ├── config/                   # BeanConfiguration, AzureBlobConfig, OpenApiConfig
    ├── in/web/                   # Controladores REST, DTOs, Mappers, GlobalExceptionHandler
    └── out/
        ├── persistence/          # Entidad JPA, Spring Data, Adapter y Mapper
        └── storage/              # AzureBlobStorageAdapter y LocalDiskImageStorageAdapter
```

## 2. Almacenamiento Privado de Imagenes

- **Contenedor privado**: `AzureBlobConfig` invoca `createIfNotExists()` sin acceso publico anonimo. El cliente nunca accede directamente a URLs publicas de Azure Blob Storage; las imagenes se sirven a traves del endpoint `GET /api/v1/productos/{id}/imagen`.
- **Validacion defensiva**: `ImageValidator` inspecciona los *magic bytes* del archivo (JPEG `FF D8 FF`, PNG `89 50 4E 47...`, WebP `RIFF...WEBP`), verifica el limite de 5 MB y valida coherencia con `Content-Type` y extension.
- **Consistencia y compensacion**:
  1. Al subir/reemplazar una imagen, se sube primero el nuevo blob bajo un UUID unico (`productos/{productoId}/{uuid}.{ext}`).
  2. Se actualiza el registro en PostgreSQL. Si la persistencia falla, se intenta eliminar el blob recien subido para evitar huerfanos.
  3. Una vez confirmada la persistencia, se elimina el blob anterior con limpieza *best-effort* y registro de advertencias en log.

## 3. Manejo de Errores (RFC 7807)

`GlobalExceptionHandler` traduce tanto validaciones HTTP como excepciones de dominio a respuestas estandar `ProblemDetail`:

- `400 Bad Request`: errores de validacion de DTO, `DomainValidationException`, `InvalidImageException`, JSON o UUID mal formado.
- `404 Not Found`: `ProductoNotFoundException`, `ImageNotFoundException`, rutas inexistentes.
- `413 Payload Too Large`: `ImageTooLargeException` o `MaxUploadSizeExceededException`.
- `502 Bad Gateway`: `ImageStorageException` ante fallos del proveedor de almacenamiento.
- `500 Internal Server Error`: errores inesperados sin exposicion de trazas internas.
