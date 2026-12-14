CREATE TABLE validacion_informe (
 id uuid PRIMARY KEY,revision_id uuid NOT NULL UNIQUE,version_id uuid NOT NULL UNIQUE,
 informe_id uuid NOT NULL,escuela_id uuid NOT NULL,comision_id uuid NOT NULL,docente_id uuid NOT NULL,
 validada_en timestamptz NOT NULL,comentario varchar(2000) NOT NULL,
 nombre_pdf varchar(255) NOT NULL,ruta_archivo text NOT NULL,tamanio bigint NOT NULL CHECK(tamanio>0),
 sha256 char(64) NOT NULL,sha256_origen char(64) NOT NULL,firma_declarada boolean NOT NULL CHECK(firma_declarada),huella char(64) NOT NULL,
 FOREIGN KEY(revision_id,version_id) REFERENCES revision(id,version_id),
 FOREIGN KEY(version_id,informe_id) REFERENCES version_informe(id,informe_id),
 FOREIGN KEY(informe_id,escuela_id) REFERENCES informe(id,escuela_id)
);
CREATE INDEX validacion_escuela_fecha_idx ON validacion_informe(escuela_id,validada_en DESC);
