ALTER TABLE version_informe ADD COLUMN nombre_original varchar(255), ADD COLUMN tamanio bigint CHECK(tamanio>0);
CREATE TABLE envio_informe (
 id uuid PRIMARY KEY, informe_id uuid NOT NULL UNIQUE REFERENCES informe(id),
 version_id uuid NOT NULL UNIQUE REFERENCES version_informe(id),
 asignacion_id uuid NOT NULL UNIQUE REFERENCES asignacion_calificador(id),
 documento_origen_id uuid NOT NULL, comision_id uuid NOT NULL, enviado_en timestamptz NOT NULL
);
CREATE INDEX informe_docente_escuela_idx ON informe(docente_id,escuela_id,creado_en DESC);
