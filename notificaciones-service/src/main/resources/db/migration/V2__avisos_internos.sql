CREATE TABLE aviso_interno (
 id uuid PRIMARY KEY,evento_id uuid NOT NULL,escuela_id uuid NOT NULL,
 rol varchar(40) NOT NULL CHECK(rol IN('ESTUDIANTE','SECRETARIA','COMISION','DOCENTE','ADMINISTRADOR')),
 destinatario_id uuid,tipo varchar(150) NOT NULL,titulo varchar(150) NOT NULL,
 contenido varchar(1000) NOT NULL,destino varchar(250) NOT NULL,creado_en timestamptz NOT NULL
);
CREATE UNIQUE INDEX aviso_unico_destinatario ON aviso_interno(evento_id,escuela_id,rol,coalesce(destinatario_id,'00000000-0000-0000-0000-000000000000'::uuid));
CREATE INDEX aviso_bandeja ON aviso_interno(escuela_id,rol,creado_en DESC,id DESC);
CREATE TABLE aviso_lectura(aviso_id uuid NOT NULL REFERENCES aviso_interno(id),usuario_id uuid NOT NULL,leido_en timestamptz NOT NULL DEFAULT now(),PRIMARY KEY(aviso_id,usuario_id));
