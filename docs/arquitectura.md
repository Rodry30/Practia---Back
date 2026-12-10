# Contextos y responsabilidades

| Contexto | Servicio | Datos propios |
|---|---|---|
| BC-01 Identidad y Accesos | identidad-service | Usuarios, roles, Escuela |
| BC-02 Expedientes y Constancias | expedientes-service | Solicitudes, documentos, constancias |
| BC-03 Evaluación de Informes | evaluacion-service | Versiones, revisiones, conversaciones, mensajes |
| BC-04 Notificaciones | notificaciones-service | Avisos, lecturas, eventos procesados |
| BC-05 Asistencia de Revisión con IA | asistencia-ia-service | Trabajos, hallazgos, trazabilidad |

El Gateway enruta a Identidad, Expedientes, Evaluación y Notificaciones.
Evaluación será el coordinador del análisis de IA. El servicio de IA deberá obtener
la versión autorizada mediante Evaluación; nunca leer directamente el almacenamiento.
El chat pertenece a Evaluación y solo admite estudiante y docente asignado.
Los mensajes no reemplazan las observaciones formales. Ningún análisis modifica
la calificación ni el estado del expediente automáticamente.

El proyecto es una base estructural: las integraciones de negocio descritas todavía
no están implementadas. El proveedor de IA se encuentra detrás de RevisionIaPort.
Las tablas Outbox y las colas preparan el desarrollo posterior; no existe aún un
publicador ni consumidores de negocio. No hay transacciones entre bases de datos.
