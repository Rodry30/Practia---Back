-- Aclaración del responsable: RQ-03 es el primer entregable; la estructura es material de consulta.
UPDATE requisito_documental SET nombre='Informe de prácticas (primer entregable)',
descripcion='Adjunta el primer entregable de tu informe de prácticas en PDF. La estructura es material de consulta para prepararlo; no la adjuntes en reemplazo del informe.'
WHERE catalogo_id='10000000-0000-0000-0000-000000000001' AND codigo='RQ-03';
INSERT INTO requisito_documental(id,catalogo_id,codigo,nombre,descripcion,orden)
SELECT '20000000-0000-0000-0000-000000000007',id,'REF-01','Estructura del informe de prácticas',
'Material de consulta para elaborar el informe. No es un adjunto de la solicitud. El archivo oficial de la estructura está pendiente de publicación.',7
FROM catalogo_requisitos WHERE id='10000000-0000-0000-0000-000000000001'
ON CONFLICT(catalogo_id,codigo) DO NOTHING;
UPDATE catalogo_requisitos SET version='levantamiento-v2',actualizado_en=now()
WHERE id='10000000-0000-0000-0000-000000000001';
UPDATE politica_presentacion SET version='cu02-equipo-v2',fuente='Aclaración del responsable el 13/12/2026: RQ-03 es el primer entregable del informe; la estructura es material de consulta. Se mantienen los otros cinco adjuntos. PDF: 10 MB por archivo y 50 MB por envío. Pendiente de validación institucional.'
WHERE escuela_id='00000000-0000-0000-0000-000000000001' AND version='cu02-equipo-v1';
