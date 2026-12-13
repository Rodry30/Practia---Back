ALTER TABLE formalizacion_observaciones ADD CONSTRAINT formalizacion_id_escuela_unicos UNIQUE(id,escuela_id);
CREATE TABLE comunicacion_observaciones (
 id uuid PRIMARY KEY,formalizacion_id uuid NOT NULL UNIQUE,escuela_id uuid NOT NULL,
 secretaria_id uuid NOT NULL,comunicada_en timestamptz NOT NULL,
 mensaje_secretaria varchar(2000) NOT NULL,huella char(64) NOT NULL,
 FOREIGN KEY(formalizacion_id,escuela_id) REFERENCES formalizacion_observaciones(id,escuela_id)
);
CREATE INDEX informe_estudiante_escuela_idx ON informe(estudiante_id,escuela_id);
