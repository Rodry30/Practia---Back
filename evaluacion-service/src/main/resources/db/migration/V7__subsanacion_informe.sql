CREATE TABLE subsanacion_informe (
 id uuid PRIMARY KEY,comunicacion_id uuid NOT NULL UNIQUE REFERENCES comunicacion_observaciones(id),
 informe_id uuid NOT NULL,escuela_id uuid NOT NULL,estudiante_id uuid NOT NULL,
 version_anterior_id uuid NOT NULL,version_nueva_id uuid NOT NULL UNIQUE,
 docente_id uuid NOT NULL,docente_nombre varchar(255) NOT NULL,
 presentada_en timestamptz NOT NULL,comentario varchar(2000) NOT NULL,huella char(64) NOT NULL,
 FOREIGN KEY(informe_id,escuela_id) REFERENCES informe(id,escuela_id),
 FOREIGN KEY(version_anterior_id,informe_id) REFERENCES version_informe(id,informe_id),
 FOREIGN KEY(version_nueva_id,informe_id) REFERENCES version_informe(id,informe_id),
 CHECK(version_anterior_id<>version_nueva_id)
);
