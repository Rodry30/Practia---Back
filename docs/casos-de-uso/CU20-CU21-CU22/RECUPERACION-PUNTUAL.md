# Recuperación puntual de un análisis — 2026-12-14

Solicitud expresa: habilitar un único intento adicional del análisis
96741c5d-36c8-4447-be0c-be0c1413863e recuperando el PDF original.

## Controles esenciales

Se comprobó FALLIDO con 3 intentos y texto temporal eliminado; misma escuela,
docente asignado, última versión PENDIENTE_REVISION y sin revisión formal.
Se leyó el PDF original sin modificarlo: 10 páginas, 12938 caracteres extraídos
mediante PDFBox 3.0.8, con marcas de página y los límites del módulo IA.
Se verificó SHA-256 contra la versión y el análisis previos; no se envió otro PDF.
Se restauró solo el texto temporal y PENDIENTE, sin reiniciar el contador.
Se dejó el evento de auditoría AnalisisPreliminarRehabilitado en outbox con
3 intentos previos y 1 adicional autorizado. Copias temporales retiradas.

## Resultado observado

El worker ejecutó el cuarto intento a las 23:31:50 (America/Lima) y registró
ERROR_HTTP_PROVEEDOR, HTTP 503 a las 23:31:53. Gemini no completó el análisis.
Estado final FALLIDO, intentos=4, hallazgos=0, texto temporal eliminado.
No se alteraron documentos, asignaciones ni revisiones del negocio. No se amplió
el límite general de tres intentos ni se habilitaron reintentos automáticos.
El evento de outbox es evidencia local; no implica publicación en RabbitMQ.

No se ejecutaron pruebas adicionales de API: la comprobación fue este único
intento real solicitado. El bloqueo permanece en la disponibilidad del proveedor.
No se cambió modelo, clave, facturación, frontend ni TA_2.

Diagramas futuros: secuencia CU20/CU21 puede representar recuperación puntual
autorizada desde el PDF con comprobación de versión y huella, seguida de la misma
cola y worker. Alternativa 503: FALLIDO, mensaje específico y revisión manual.
Esta recuperación operativa no añade un nuevo caso de uso de la interfaz.
