
CREATE SEQUENCE serie_escuela_codigo_seq;
CREATE TABLE serie_tramite_escuela(escuela_id uuid PRIMARY KEY,codigo varchar(12) NOT NULL UNIQUE DEFAULT ('EP'||nextval('serie_escuela_codigo_seq')::text));
INSERT INTO serie_tramite_escuela(escuela_id,codigo) VALUES
('00000000-0000-0000-0000-000000000001','SIS'),('00000000-0000-0000-0000-000000000002','AMB'),
('00000000-0000-0000-0000-000000000003','ETEL'),('00000000-0000-0000-0000-000000000004','MEC'),
('00000000-0000-0000-0000-000000000005','ADM');
INSERT INTO serie_tramite_escuela(escuela_id) SELECT DISTINCT escuela_id FROM expediente ON CONFLICT(escuela_id) DO NOTHING;
CREATE TABLE correlativo_tramite_escuela(escuela_id uuid NOT NULL REFERENCES serie_tramite_escuela(escuela_id),anio integer NOT NULL,ultimo bigint NOT NULL CHECK(ultimo>0),PRIMARY KEY(escuela_id,anio));
ALTER TABLE expediente ADD COLUMN numero_anterior varchar(40);
UPDATE expediente SET numero_anterior=numero,numero=NULL;
WITH numerados AS(SELECT e.id,s.codigo,extract(year FROM e.creado_en AT TIME ZONE 'America/Lima')::integer anio,row_number() OVER(PARTITION BY e.escuela_id,extract(year FROM e.creado_en AT TIME ZONE 'America/Lima') ORDER BY e.creado_en,e.id) n FROM expediente e JOIN serie_tramite_escuela s ON s.escuela_id=e.escuela_id)
UPDATE expediente e SET numero=n.codigo||'-'||n.anio::text||'-'||lpad(n.n::text,greatest(6,length(n.n::text)), '0') FROM numerados n WHERE n.id=e.id;
INSERT INTO correlativo_tramite_escuela(escuela_id,anio,ultimo) SELECT escuela_id,extract(year FROM creado_en AT TIME ZONE 'America/Lima')::integer,count(*) FROM expediente GROUP BY escuela_id,extract(year FROM creado_en AT TIME ZONE 'America/Lima');
