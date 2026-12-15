
ALTER TABLE escuela_acceso ADD COLUMN activo boolean NOT NULL DEFAULT true, ADD COLUMN version bigint NOT NULL DEFAULT 0;
INSERT INTO escuela_acceso(id,nombre) VALUES
('00000000-0000-0000-0000-000000000001','Escuela profesional de ingeniería de sistemas'),
('00000000-0000-0000-0000-000000000002','Escuela profesional de ingeniería ambiental'),
('00000000-0000-0000-0000-000000000003','Escuela profesional de ingeniería electrónica y telecomunicaciones'),
('00000000-0000-0000-0000-000000000004','Escuela profesional de ingeniería mecánica y eléctrica'),
('00000000-0000-0000-0000-000000000005','Escuela profesional de Administración de empresas') ON CONFLICT(id) DO NOTHING;
UPDATE escuela_acceso SET nombre='Escuela profesional de ingeniería de sistemas' WHERE id='00000000-0000-0000-0000-000000000001' AND nombre IN('Escuela del prototipo','Ingeniería de Sistemas');
INSERT INTO escuela_acceso(id,nombre) SELECT DISTINCT escuela_id,'Escuela '||escuela_id::text FROM usuario ON CONFLICT(id) DO NOTHING;
CREATE UNIQUE INDEX escuela_nombre_unico ON escuela_acceso(lower(nombre));
ALTER TABLE usuario ADD CONSTRAINT usuario_escuela_fk FOREIGN KEY(escuela_id) REFERENCES escuela_acceso(id);
CREATE UNIQUE INDEX responsable_habilitado_por_escuela ON usuario(escuela_id,rol) WHERE activo AND rol IN('SECRETARIA','COMISION');
CREATE TABLE auditoria_escuela(id uuid PRIMARY KEY,actor_id uuid NOT NULL,escuela_id uuid NOT NULL REFERENCES escuela_acceso(id),accion varchar(40) NOT NULL,datos jsonb NOT NULL,creado_en timestamptz NOT NULL DEFAULT now());
CREATE INDEX usuario_escuela_rol_activo ON usuario(escuela_id,rol,activo);
