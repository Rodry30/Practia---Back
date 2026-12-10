CREATE TABLE aviso (id UUID PRIMARY KEY, evento_id UUID NOT NULL, destinatario_id UUID NOT NULL, tipo VARCHAR(80) NOT NULL, contenido TEXT NOT NULL, creado_en TIMESTAMPTZ NOT NULL DEFAULT now(), leido_en TIMESTAMPTZ, UNIQUE(evento_id,destinatario_id));
CREATE TABLE evento_procesado (evento_id UUID PRIMARY KEY, procesado_en TIMESTAMPTZ NOT NULL DEFAULT now());
