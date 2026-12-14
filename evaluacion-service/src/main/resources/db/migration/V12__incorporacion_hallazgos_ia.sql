CREATE TABLE incorporacion_hallazgos_ia (
 id uuid PRIMARY KEY,version_id uuid NOT NULL REFERENCES version_informe(id),docente_id uuid NOT NULL,
 analisis_id uuid NOT NULL,proveedor varchar(80) NOT NULL,modelo varchar(100) NOT NULL,
 criterios_version varchar(80) NOT NULL,prompt_version varchar(80) NOT NULL,sha256_origen char(64) NOT NULL,
 hallazgos jsonb NOT NULL,texto_adaptado text NOT NULL,huella char(64) NOT NULL,creado_en timestamptz NOT NULL DEFAULT now(),
 revision_id uuid UNIQUE REFERENCES revision(id),resumen_formal text
);
CREATE INDEX incorporacion_ia_version ON incorporacion_hallazgos_ia(version_id,creado_en DESC);
