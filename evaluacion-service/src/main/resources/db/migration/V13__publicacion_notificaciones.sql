CREATE TABLE notificaciones_inicio(id integer PRIMARY KEY CHECK(id=1),habilitado_en timestamptz NOT NULL DEFAULT now());
INSERT INTO notificaciones_inicio(id) VALUES(1);
