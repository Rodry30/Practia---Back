CREATE TABLE expediente (id UUID PRIMARY KEY, estudiante_id UUID NOT NULL, escuela_id UUID NOT NULL, estado VARCHAR(40) NOT NULL, creado_en TIMESTAMPTZ NOT NULL DEFAULT now());
CREATE TABLE documento_expediente (id UUID PRIMARY KEY, expediente_id UUID NOT NULL REFERENCES expediente(id), tipo VARCHAR(80) NOT NULL, ruta_archivo TEXT NOT NULL, creado_en TIMESTAMPTZ NOT NULL DEFAULT now());
CREATE TABLE constancia (id UUID PRIMARY KEY, expediente_id UUID NOT NULL REFERENCES expediente(id), numero VARCHAR(100) NOT NULL UNIQUE, ruta_archivo TEXT NOT NULL, emitida_en TIMESTAMPTZ NOT NULL DEFAULT now());
CREATE TABLE outbox_event (id UUID PRIMARY KEY, aggregate_id UUID NOT NULL, event_type VARCHAR(150) NOT NULL, payload JSONB NOT NULL, creado_en TIMESTAMPTZ NOT NULL DEFAULT now(), publicado_en TIMESTAMPTZ);
CREATE INDEX idx_outbox_pendiente ON outbox_event(creado_en) WHERE publicado_en IS NULL;
