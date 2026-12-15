# Revisión del informe en tres pestañas

La pantalla del docente separa Informe, Mi revisión y Asistente IA. La Comisión conserva su pantalla y sus controles originales. No cambia contratos, permisos ni reglas del negocio.

- Informe: estado, versión, fecha, descarga autenticada, vista previa PDF bajo demanda y versiones plegables. Se identifica el expediente sin inventar datos personales que la API no devuelve.
- Mi revisión: resultado observado/conforme, texto, plantilla Word, PDF firmado y confirmaciones originales. Se conservan las reglas de firma, idempotencia y recuperación ante respuesta incierta.
- Asistente IA: hallazgos plegables, selección y procedencia, consentimiento al solicitar análisis y metadatos desplegables. Incorporar o recuperar un borrador abre Mi revisión. Nunca registra una evaluación automáticamente.
- Los paneles se ocultan sin destruir el formulario: texto, archivo y selección IA permanecen al cambiar de pestaña. Flechas, Inicio y Fin navegan las pestañas con semántica ARIA. La consulta periódica de IA solo funciona en su pestaña activa.
- La vista previa usa el endpoint autenticado existente y una URL blob local revocada al actualizar o salir. No expone rutas de storage. El chat mantiene el acceso actual a Conversaciones.

## Diagramas para documentar después
Actualizar el boceto de interfaz del docente con tres pestañas. En la secuencia CU14, representar consulta/descarga del original y registro de revisión; la vista previa usa la misma consulta de archivo. Para CU20–22, representar selección explícita de hallazgos y transferencia de borrador a Mi revisión antes de guardar CU14. Sin cambios en contextos DDD, clases de dominio ni C4. No modificar TA_2.

## Validación esencial
- npm run build: correcto (compilación Angular y plantillas).
- docker compose up -d --build portal-web: correcto.
- Inspección del despliegue: la ruta redirige a iniciar sesión por sesión vencida; la comprobación visual autenticada queda pendiente. No se registraron revisiones ni se solicitó otro análisis IA durante esta comprobación.

