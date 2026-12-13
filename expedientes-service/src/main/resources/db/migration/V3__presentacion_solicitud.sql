CREATE TABLE politica_presentacion (
 escuela_id UUID PRIMARY KEY, version VARCHAR(80) NOT NULL,
 fuente TEXT NOT NULL, confirmado_institucionalmente BOOLEAN NOT NULL DEFAULT false,
 tipos_requeridos TEXT[] NOT NULL CHECK (cardinality(tipos_requeridos)>0)
);
CREATE SEQUENCE numero_solicitud_seq;
ALTER TABLE expediente ADD COLUMN numero VARCHAR(40) UNIQUE;
ALTER TABLE expediente ADD COLUMN clave_envio UUID;
ALTER TABLE expediente ADD COLUMN huella_envio CHAR(64);
ALTER TABLE expediente ADD COLUMN asunto VARCHAR(160);
ALTER TABLE expediente ADD COLUMN politica_version VARCHAR(80);
CREATE UNIQUE INDEX uq_expediente_envio ON expediente(estudiante_id,escuela_id,clave_envio);
ALTER TABLE documento_expediente ADD COLUMN nombre_original VARCHAR(180);
ALTER TABLE documento_expediente ADD COLUMN tamanio BIGINT CHECK(tamanio>0);
ALTER TABLE documento_expediente ADD COLUMN sha256 CHAR(64);
CREATE UNIQUE INDEX uq_documento_tipo ON documento_expediente(expediente_id,tipo);
CREATE TABLE historial_expediente (
 id UUID PRIMARY KEY, expediente_id UUID NOT NULL REFERENCES expediente(id),
 estado_anterior VARCHAR(40), estado_nuevo VARCHAR(40) NOT NULL,
 actor_id UUID NOT NULL, creado_en TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_expediente_titular ON expediente(estudiante_id,escuela_id,creado_en);
