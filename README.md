# API REST de Gestion de Productos (`productos-api`)

API REST construida en **Java 21** y **Spring Boot 3.4** siguiendo **Arquitectura Hexagonal (Puertos y Adaptadores)**, persistencia en **PostgreSQL** con migraciones **Flyway** y almacenamiento privado de imagenes en **Azure Blob Storage** (con adaptador local en disco para desarrollo sin conexion a Azure).

---

## Stack Tecnologico

- **Lenguaje / Framework**: Java 21, Spring Boot 3.4.3
- **Web & Validacion**: Spring Web, Jakarta Bean Validation, RFC 7807 (`ProblemDetail`)
- **Persistencia**: Spring Data JPA (Hibernate), PostgreSQL, Flyway
- **Almacenamiento**: Azure Storage Blob SDK (`12.29.0`) / Almacenamiento local condicional
- **Documentacion**: SpringDoc OpenAPI / Swagger UI
- **Observabilidad**: Spring Boot Actuator (`/actuator/health`, `/actuator/info`)
- **Pruebas**: JUnit 5, Mockito, AssertJ, MockMvc, H2 (modo PostgreSQL)

---

## Ejecucion Local

### 1. Requisitos

- Java 21 (JDK)
- Maven 3.9+
- Docker y Docker Compose (opcional, para levantar PostgreSQL en local)

### 2. Levantar PostgreSQL local

```bash
docker compose up -d
```

### 3. Configurar variables de entorno

Copia `.env.example` a `.env` o exporta las variables en tu terminal. Para desarrollo local sin cuenta de Azure:

```bash
export SPRING_PROFILES_ACTIVE=local
export DB_URL=jdbc:postgresql://localhost:5432/productos_db
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
export AZURE_STORAGE_ENABLED=false
export LOCAL_STORAGE_DIR=./local-storage
```

### 4. Ejecutar pruebas y levantar la aplicacion

```bash
mvn test
mvn spring-boot:run
```

### 5. Acceso rapido

- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`
- **Health Check**: `http://localhost:8080/actuator/health`

---

## Endpoints REST

### Productos (`/api/v1/productos`)

| Metodo | Ruta | Descripcion | Codigo exito |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/productos` | Crear un nuevo producto | `201 Created` |
| `GET` | `/api/v1/productos` | Listar productos (filtro opcional `?estado=ACTIVO\|INACTIVO`) | `200 OK` |
| `GET` | `/api/v1/productos/{id}` | Obtener producto por UUID | `200 OK` |
| `PUT` | `/api/v1/productos/{id}` | Actualizar producto existente | `200 OK` |
| `DELETE` | `/api/v1/productos/{id}` | Eliminar producto y su imagen asociada | `204 No Content` |

### Imagenes (`/api/v1/productos/{id}/imagen`)

| Metodo | Ruta | Descripcion | Codigo exito |
| :--- | :--- | :--- | :--- |
| `PUT` | `/api/v1/productos/{id}/imagen` | Subir o reemplazar imagen (`multipart/form-data`, campo `file`) | `200 OK` |
| `GET` | `/api/v1/productos/{id}/imagen` | Descargar imagen binaria desde contenedor privado | `200 OK` |
| `DELETE` | `/api/v1/productos/{id}/imagen` | Eliminar imagen asociada al producto | `200 OK` |

**Reglas de imagenes**:
- Formatos permitidos: **JPG/JPEG, PNG, WebP** (validados por *magic bytes*, MIME y extension).
- Tamano maximo: **5 MB**.

---

## Variables de Entorno

| Variable | Descripcion | Valor por defecto |
| :--- | :--- | :--- |
| `SERVER_PORT` | Puerto HTTP del servidor | `8080` |
| `SPRING_PROFILES_ACTIVE` | Perfil activo (`local` / `prod`) | _(default)_ |
| `DB_URL` | URL JDBC de PostgreSQL | `jdbc:postgresql://localhost:5432/productos_db` |
| `DB_USERNAME` | Usuario de base de datos | `postgres` |
| `DB_PASSWORD` | Contrasena de base de datos | `postgres` |
| `JPA_DDL_AUTO` | Estrategia Hibernate DDL | `validate` |
| `AZURE_STORAGE_ENABLED` | `true` para Azure Blob Storage, `false` para disco local | `true` |
| `AZURE_STORAGE_CONNECTION_STRING` | Connection string de Azure Storage | _(vacio)_ |
| `AZURE_STORAGE_CONTAINER_NAME` | Nombre del contenedor privado | `productos-imagenes` |
| `LOCAL_STORAGE_DIR` | Directorio local cuando `AZURE_STORAGE_ENABLED=false` | `./local-storage` |

---

## Documentacion Adicional

Consulta [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) para ver los detalles de la arquitectura hexagonal, el flujo de almacenamiento seguro y el modelo de datos.
