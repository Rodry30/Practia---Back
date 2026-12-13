ALTER TABLE expediente ADD CONSTRAINT uq_expediente_escuela UNIQUE(id,escuela_id);
CREATE TABLE derivacion_comision (
 id UUID PRIMARY KEY, expediente_id UUID NOT NULL UNIQUE,
 revision_administrativa_id UUID NOT NULL, escuela_id UUID NOT NULL,
 secretaria_id UUID NOT NULL, observacion VARCHAR(1000) NOT NULL,
 creado_en TIMESTAMPTZ NOT NULL, huella CHAR(64) NOT NULL,
 FOREIGN KEY(expediente_id,escuela_id) REFERENCES expediente(id,escuela_id),
 FOREIGN KEY(revision_administrativa_id,expediente_id) REFERENCES revision_administrativa(id,expediente_id)
);
CREATE INDEX idx_derivacion_comision_escuela ON derivacion_comision(escuela_id,creado_en DESC,expediente_id DESC);
