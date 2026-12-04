CREATE TABLE IF NOT EXISTS productos (
    id                  UUID PRIMARY KEY,
    nombre              VARCHAR(150)   NOT NULL,
    descripcion         TEXT,
    precio              NUMERIC(12, 2) NOT NULL CHECK (precio > 0),
    stock               INTEGER        NOT NULL CHECK (stock >= 0),
    imagen_blob_name    VARCHAR(255),
    imagen_content_type VARCHAR(50),
    imagen_size         BIGINT CHECK (imagen_size IS NULL OR (imagen_size > 0 AND imagen_size <= 5242880)),
    estado              VARCHAR(20)    NOT NULL CHECK (estado IN ('ACTIVO', 'INACTIVO')),
    fecha_creacion      TIMESTAMPTZ    NOT NULL,
    fecha_actualizacion TIMESTAMPTZ    NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_productos_estado ON productos (estado);
CREATE INDEX IF NOT EXISTS idx_productos_fecha_creacion ON productos (fecha_creacion DESC);
