CREATE TABLE inicializacion_usuarios (
 clave varchar(80) PRIMARY KEY,
 cantidad integer NOT NULL CHECK(cantidad>0),
 aplicada_en timestamptz NOT NULL DEFAULT now()
);
