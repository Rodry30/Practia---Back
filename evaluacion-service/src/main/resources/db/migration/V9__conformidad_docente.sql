ALTER TABLE revision ADD CONSTRAINT revision_resultado_admitido CHECK(resultado IN('OBSERVADO','CONFORME'));
ALTER TABLE revision ADD CONSTRAINT conforme_sin_pdf_observaciones CHECK(
 resultado<>'CONFORME' OR (nombre_original IS NULL AND ruta_archivo IS NULL AND tamanio IS NULL
  AND sha256 IS NULL AND NOT firma_declarada AND huella IS NOT NULL));
