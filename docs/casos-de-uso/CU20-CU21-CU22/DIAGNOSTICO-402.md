# Diagnóstico de bloqueo Gemini — 2026-12-14

El proyecto reconoce la clave y el modelo mediante GET models (200), pero una
generación mínima con texto técnico ficticio devuelve HTTP 402 RESOURCE_EXHAUSTED:
créditos prepagados agotados. No se enviaron informes reales en el diagnóstico.
No se modifica facturación, claves ni estados de los análisis existentes.

El worker ahora registra inicio/fin/error con ID, proveedor, código y HTTP.
Nunca registra cuerpos del proveedor, texto del informe, URLs ni claves.
El error almacenado para futuras ejecuciones distingue 402 (saldo), 429 (cuota),
401/403 (acceso), 404 (modelo), 400 (contrato), conexión y respuesta incompleta.
La pantalla existente CU21 muestra el mensaje específico conservando FALLIDO.

Ver logs: docker compose logs -f asistencia-ia-service
Revisar el proyecto de la clave en https://aistudio.google.com/projects y su nivel
de facturación. Si se requiere costo cero, utilizar un proyecto que disponga de
nivel gratuito; crear otra clave del mismo proyecto no repone saldo.
No reintentar el informe hasta resolverlo: el análisis ya registra dos intentos
de un máximo de tres. Los errores anteriores permanecen como evidencia histórica.

Prueba esencial DiagnosticoIaTest: mapeo HTTP y ausencia de datos privados.
Diagramas CU20/CU21: alternativa proveedor 402 -> FALLIDO -> aviso específico;
sin aprobación automática ni cambio de CU22 o TA_2.
