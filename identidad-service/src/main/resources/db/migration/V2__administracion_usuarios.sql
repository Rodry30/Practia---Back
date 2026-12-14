ALTER TABLE usuario DROP CONSTRAINT usuario_rol_check;
ALTER TABLE usuario ADD CONSTRAINT usuario_rol_check CHECK(rol IN('ESTUDIANTE','SECRETARIA','COMISION','DOCENTE','ADMINISTRADOR'));
ALTER TABLE usuario ADD COLUMN version_token bigint NOT NULL DEFAULT 0, ADD COLUMN cambiar_password boolean NOT NULL DEFAULT false;
CREATE UNIQUE INDEX usuario_email_insensible ON usuario(lower(email));
CREATE TABLE escuela_acceso(id uuid PRIMARY KEY,nombre varchar(255) NOT NULL);
INSERT INTO escuela_acceso SELECT DISTINCT escuela_id,CASE WHEN escuela_id='00000000-0000-0000-0000-000000000001'::uuid THEN 'Escuela del prototipo' ELSE 'Escuela '||escuela_id::text END FROM usuario;
CREATE TABLE auditoria_cuenta(id uuid PRIMARY KEY,actor_id uuid,usuario_id uuid NOT NULL,accion varchar(40) NOT NULL,datos jsonb NOT NULL,creado_en timestamptz NOT NULL DEFAULT now());
CREATE INDEX auditoria_cuenta_usuario ON auditoria_cuenta(usuario_id,creado_en);
