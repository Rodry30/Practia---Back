ALTER TABLE revision ADD CONSTRAINT revision_id_version_unicos UNIQUE(id,version_id);
ALTER TABLE version_informe ADD CONSTRAINT version_id_informe_unicos UNIQUE(id,informe_id);
ALTER TABLE informe ADD CONSTRAINT informe_id_escuela_unicos UNIQUE(id,escuela_id);
CREATE TABLE formalizacion_observaciones (
 id uuid PRIMARY KEY, revision_id uuid NOT NULL UNIQUE, version_id uuid NOT NULL,
 informe_id uuid NOT NULL, escuela_id uuid NOT NULL, comision_id uuid NOT NULL,
 formalizada_en timestamptz NOT NULL, observacion_comision varchar(2000) NOT NULL,
 observaciones_docente text NOT NULL, nombre_pdf varchar(255) NOT NULL,
 tamanio bigint NOT NULL CHECK(tamanio>0), sha256 char(64) NOT NULL, huella char(64) NOT NULL,
 FOREIGN KEY(revision_id,version_id) REFERENCES revision(id,version_id),
 FOREIGN KEY(version_id,informe_id) REFERENCES version_informe(id,informe_id),
 FOREIGN KEY(informe_id,escuela_id) REFERENCES informe(id,escuela_id)
);
