CREATE UNIQUE INDEX uq_informe_expediente ON informe(expediente_id);
ALTER TABLE informe ADD CONSTRAINT uq_informe_escuela UNIQUE(id,expediente_id,escuela_id);
CREATE TABLE asignacion_calificador (
 id UUID PRIMARY KEY, informe_id UUID NOT NULL UNIQUE, expediente_id UUID NOT NULL UNIQUE,
 escuela_id UUID NOT NULL, docente_id UUID NOT NULL, docente_nombre VARCHAR(255) NOT NULL,
 comision_id UUID NOT NULL, derivacion_id UUID NOT NULL, version_expediente INTEGER NOT NULL,
 creado_en TIMESTAMPTZ NOT NULL, huella CHAR(64) NOT NULL,
 FOREIGN KEY(informe_id,expediente_id,escuela_id) REFERENCES informe(id,expediente_id,escuela_id)
);
CREATE TABLE historial_informe (
 id UUID PRIMARY KEY, informe_id UUID NOT NULL REFERENCES informe(id),
 estado_anterior VARCHAR(40), estado_nuevo VARCHAR(40) NOT NULL, actor_id UUID NOT NULL, creado_en TIMESTAMPTZ NOT NULL
);
