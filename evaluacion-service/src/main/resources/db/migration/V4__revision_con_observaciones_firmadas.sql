ALTER TABLE revision ADD COLUMN nombre_original varchar(255), ADD COLUMN ruta_archivo text,
ADD COLUMN tamanio bigint CHECK(tamanio>0), ADD COLUMN sha256 char(64),
ADD COLUMN firma_declarada boolean NOT NULL DEFAULT false, ADD COLUMN huella char(64);
CREATE UNIQUE INDEX revision_version_unica_idx ON revision(version_id);
ALTER TABLE revision ADD CONSTRAINT observada_requiere_adjunto CHECK (
resultado <> 'OBSERVADO' OR (nombre_original IS NOT NULL AND ruta_archivo IS NOT NULL
AND tamanio IS NOT NULL AND sha256 IS NOT NULL AND firma_declarada AND huella IS NOT NULL));
