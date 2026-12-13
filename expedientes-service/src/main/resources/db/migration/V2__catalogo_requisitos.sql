CREATE TABLE catalogo_requisitos (
    id UUID PRIMARY KEY,
    escuela_id UUID NOT NULL UNIQUE,
    escuela_nombre VARCHAR(180) NOT NULL,
    version VARCHAR(80) NOT NULL,
    estado VARCHAR(30) NOT NULL CHECK (estado IN ('BORRADOR','VALIDADO')),
    fuente TEXT NOT NULL,
    actualizado_en TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE requisito_documental (
    id UUID PRIMARY KEY,
    catalogo_id UUID NOT NULL REFERENCES catalogo_requisitos(id),
    codigo VARCHAR(30) NOT NULL,
    nombre VARCHAR(200) NOT NULL,
    descripcion TEXT NOT NULL,
    orden INTEGER NOT NULL CHECK (orden > 0),
    formato_referencia TEXT,
    formato_nombre VARCHAR(200),
    UNIQUE(catalogo_id,codigo),
    UNIQUE(catalogo_id,orden),
    CHECK ((formato_referencia IS NULL AND formato_nombre IS NULL)
        OR (formato_referencia IS NOT NULL AND formato_nombre IS NOT NULL))
);
