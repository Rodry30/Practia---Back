ALTER TABLE subsanacion_informe ADD CONSTRAINT subsanacion_version_informe_unicos UNIQUE(id,version_nueva_id,informe_id);
CREATE TABLE remision_subsanacion (
 id uuid PRIMARY KEY,subsanacion_id uuid NOT NULL,version_id uuid NOT NULL,informe_id uuid NOT NULL,
 escuela_id uuid NOT NULL,docente_id uuid NOT NULL,destino varchar(20) NOT NULL CHECK(destino IN('COMISION','DOCENTE')),
 actor_id uuid NOT NULL,remitida_en timestamptz NOT NULL,nota varchar(2000) NOT NULL,huella char(64) NOT NULL,
 UNIQUE(subsanacion_id,destino),
 FOREIGN KEY(subsanacion_id,version_id,informe_id) REFERENCES subsanacion_informe(id,version_nueva_id,informe_id),
 FOREIGN KEY(informe_id,escuela_id) REFERENCES informe(id,escuela_id)
);
CREATE INDEX remision_version_destino_idx ON remision_subsanacion(version_id,destino);
