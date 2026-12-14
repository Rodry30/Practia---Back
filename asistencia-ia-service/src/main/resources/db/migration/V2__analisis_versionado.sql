ALTER TABLE analisis_preliminar ADD COLUMN informe_id uuid,ADD COLUMN expediente_id uuid,ADD COLUMN escuela_id uuid,
ADD COLUMN numero_version integer,ADD COLUMN nombre_informe varchar(255),ADD COLUMN sha256_origen char(64),
ADD COLUMN texto_informe text,ADD COLUMN intentos integer NOT NULL DEFAULT 0,ADD COLUMN intento_id uuid,ADD COLUMN iniciado_en timestamptz;
CREATE UNIQUE INDEX analisis_version_docente ON analisis_preliminar(version_informe_id,solicitado_por);
CREATE INDEX analisis_pendiente ON analisis_preliminar(creado_en) WHERE estado='PENDIENTE';
