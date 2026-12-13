ALTER TABLE expediente ADD COLUMN version INTEGER NOT NULL DEFAULT 0 CHECK(version>=0);
CREATE TABLE revision_administrativa (
 id UUID PRIMARY KEY, expediente_id UUID NOT NULL UNIQUE REFERENCES expediente(id),
 secretaria_id UUID NOT NULL, resultado VARCHAR(30) NOT NULL CHECK(resultado IN ('CONFORME','RECHAZADO')),
 creado_en TIMESTAMPTZ NOT NULL, huella CHAR(64) NOT NULL, UNIQUE(id,expediente_id)
);
ALTER TABLE documento_expediente ADD CONSTRAINT uq_documento_expediente_id UNIQUE(id,expediente_id);
CREATE TABLE item_revision_administrativa (
 revision_id UUID NOT NULL, expediente_id UUID NOT NULL, documento_id UUID NOT NULL,
 conforme BOOLEAN NOT NULL, observacion VARCHAR(1500) NOT NULL,
 PRIMARY KEY(revision_id,documento_id),
 FOREIGN KEY(revision_id,expediente_id) REFERENCES revision_administrativa(id,expediente_id),
 FOREIGN KEY(documento_id,expediente_id) REFERENCES documento_expediente(id,expediente_id),
 CHECK(conforme OR length(trim(observacion))>0)
);
CREATE INDEX idx_bandeja_secretaria ON expediente(escuela_id,estado,creado_en DESC,id DESC) WHERE clave_envio IS NOT NULL;
