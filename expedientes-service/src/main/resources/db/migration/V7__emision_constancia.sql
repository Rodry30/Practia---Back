ALTER TABLE constancia ADD CONSTRAINT constancia_expediente_unico UNIQUE(expediente_id);
CREATE UNIQUE INDEX constancia_numero_canonico_idx ON constancia(lower(numero));
ALTER TABLE constancia ADD COLUMN escuela_id uuid NOT NULL,ADD COLUMN estudiante_id uuid NOT NULL,
ADD COLUMN secretaria_id uuid NOT NULL,ADD COLUMN validacion_id uuid NOT NULL UNIQUE,
ADD COLUMN informe_id uuid NOT NULL,ADD COLUMN version_informe_id uuid NOT NULL,
ADD COLUMN numero_version_informe integer NOT NULL CHECK(numero_version_informe>0),
ADD COLUMN revision_conforme_id uuid NOT NULL,ADD COLUMN comision_id uuid NOT NULL,
ADD COLUMN docente_id uuid NOT NULL,ADD COLUMN validada_en timestamptz NOT NULL,
ADD COLUMN hash_informe_validado char(64) NOT NULL,
ADD COLUMN version_expediente_origen integer NOT NULL,
ADD COLUMN nombre_original varchar(180) NOT NULL,
ADD COLUMN tamanio bigint NOT NULL CHECK(tamanio>0),ADD COLUMN sha256 char(64) NOT NULL,
ADD COLUMN firma_declarada boolean NOT NULL CHECK(firma_declarada),ADD COLUMN huella char(64) NOT NULL,
ADD CONSTRAINT constancia_expediente_escuela_fk FOREIGN KEY(expediente_id,escuela_id) REFERENCES expediente(id,escuela_id);
