-- Retirar RQ-04 de la información vigente; conservar metadatos y adjuntos históricos.
ALTER TABLE requisito_documental ADD COLUMN activo boolean NOT NULL DEFAULT true;
UPDATE catalogo_requisitos SET version=left(version,65)||'-sin-guia-v1',actualizado_en=now()
WHERE id IN(SELECT catalogo_id FROM requisito_documental WHERE codigo='RQ-04');
UPDATE requisito_documental SET activo=false WHERE codigo='RQ-04';
UPDATE politica_presentacion SET tipos_requeridos=array_remove(tipos_requeridos,'RQ-04'),
version=left(version,65)||'-sin-guia-v1',
fuente='La Guía de la Comisión no se exige ni se muestra como requisito. Se adjuntan pago, solicitud, primer entregable del informe, historial académico y constancia de servicios. La estructura continúa como material de consulta. PDF: 10 MB por archivo y 50 MB por envío. Pendiente de validación institucional.'
WHERE 'RQ-04'=ANY(tipos_requeridos);
