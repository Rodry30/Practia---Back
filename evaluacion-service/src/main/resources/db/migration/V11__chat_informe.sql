ALTER TABLE mensaje ADD COLUMN secuencia bigint GENERATED ALWAYS AS IDENTITY;
ALTER TABLE mensaje ADD CONSTRAINT uq_mensaje_secuencia UNIQUE(secuencia);
ALTER TABLE mensaje ADD CONSTRAINT ck_mensaje_texto CHECK(length(trim(contenido))>0 AND length(contenido)<=2000);
CREATE INDEX idx_mensaje_conversacion_secuencia ON mensaje(conversacion_id,secuencia);
