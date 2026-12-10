CREATE TABLE informe (id UUID PRIMARY KEY, expediente_id UUID NOT NULL, estudiante_id UUID NOT NULL, docente_id UUID, escuela_id UUID NOT NULL, estado VARCHAR(40) NOT NULL, creado_en TIMESTAMPTZ NOT NULL DEFAULT now());
CREATE TABLE version_informe (id UUID PRIMARY KEY, informe_id UUID NOT NULL REFERENCES informe(id), numero INTEGER NOT NULL CHECK(numero > 0), ruta_archivo TEXT NOT NULL, sha256 CHAR(64) NOT NULL, creada_en TIMESTAMPTZ NOT NULL DEFAULT now(), UNIQUE(informe_id,numero));
CREATE TABLE revision (id UUID PRIMARY KEY, version_id UUID NOT NULL REFERENCES version_informe(id), docente_id UUID NOT NULL, resultado VARCHAR(40) NOT NULL, observaciones TEXT, creada_en TIMESTAMPTZ NOT NULL DEFAULT now());
CREATE TABLE conversacion (id UUID PRIMARY KEY, informe_id UUID NOT NULL UNIQUE REFERENCES informe(id), creada_en TIMESTAMPTZ NOT NULL DEFAULT now());
CREATE TABLE mensaje (id UUID PRIMARY KEY, conversacion_id UUID NOT NULL REFERENCES conversacion(id), remitente_id UUID NOT NULL, contenido TEXT NOT NULL, enviado_en TIMESTAMPTZ NOT NULL DEFAULT now());
CREATE INDEX idx_mensaje_conversacion_fecha ON mensaje(conversacion_id,enviado_en,id);
CREATE TABLE outbox_event (id UUID PRIMARY KEY, aggregate_id UUID NOT NULL, event_type VARCHAR(150) NOT NULL, payload JSONB NOT NULL, creado_en TIMESTAMPTZ NOT NULL DEFAULT now(), publicado_en TIMESTAMPTZ);
CREATE INDEX idx_outbox_pendiente ON outbox_event(creado_en) WHERE publicado_en IS NULL;
