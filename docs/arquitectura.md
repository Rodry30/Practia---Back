# Contextos y responsabilidades

| Contexto | Servicio | Datos propios |
|---|---|---|
| BC-01 Identidad y Accesos | identidad-service | Usuarios, roles, Escuela |
| BC-02 Expedientes y Constancias | expedientes-service | Solicitudes, documentos, constancias |
| BC-03 Evaluación de Informes | evaluacion-service | Versiones, revisiones, conversaciones, mensajes |
| BC-04 Notificaciones | notificaciones-service | Avisos, lecturas, eventos procesados |
| BC-05 Asistencia de Revisión con IA | asistencia-ia-service | Trabajos, hallazgos, trazabilidad |

El Gateway enruta a Identidad, Expedientes, Evaluación y Notificaciones.
Evaluación coordina el análisis de IA. El servicio de IA obtiene
la versión autorizada mediante Evaluación; nunca leer directamente el almacenamiento.
El chat pertenece a Evaluación y solo admite estudiante y docente asignado.
Los mensajes no reemplazan las observaciones formales. Ningún análisis modifica
la calificación ni el estado del expediente automáticamente.

Los casos principales están implementados como prototipo. BC05 usa Gemini Flash-Lite
configurable detrás de RevisionIaPort, con revisión humana obligatoria.
BC02, BC03 y BC05 publican avisos desde sus outbox a RabbitMQ con confirmación.
BC04 consume idempotentemente y conserva avisos y lecturas por usuario/rol/Escuela.
No hay acceso entre bases de contextos ni transacciones distribuidas. Correo pendiente.
Detalle y evidencia: ajustes/notificaciones-internas/README.md.
