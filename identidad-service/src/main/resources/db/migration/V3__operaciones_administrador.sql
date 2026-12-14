CREATE TABLE auditoria_operacion_admin (
 id uuid PRIMARY KEY, administrador_id uuid NOT NULL, usuario_id uuid NOT NULL,
 accion varchar(20) NOT NULL, metodo varchar(10), ruta varchar(500), creado_en timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX auditoria_operacion_admin_actor ON auditoria_operacion_admin(administrador_id,creado_en);
