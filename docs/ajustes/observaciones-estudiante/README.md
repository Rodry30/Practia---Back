# Claridad de Mis observaciones del estudiante

La bandeja identifica la revisión por su propósito y muestra el siguiente paso según el estado, sin usar el nombre del PDF como único título. Conserva nombre, fechas, expediente y paginación.

El detalle separa Observaciones, Mi subsanación y Versiones. El resumen muestra el estado actual del trámite y distingue las observaciones históricas de una nueva corrección pendiente. Cada mensaje identifica su emisor: docente, Comisión o Secretaría. El PDF firmado tiene una zona de descarga y las fechas quedan en un desplegable.

Mi subsanación conserva reglas, límite de PDF, declaración, idempotencia y recuperación de respuesta incierta. El título cambia entre formulario disponible, cargo enviado y seguimiento. Solo se reemplaza el informe; los demás documentos y el docente se conservan. Los paneles se ocultan sin destruir el formulario: cambiar de pestaña no borra el archivo ni el texto. Versiones se actualiza después del envío. La pantalla de Secretaría conserva su flujo.

No se alteran permisos, endpoints ni estados del proceso. La autorización del envío continúa dependiendo de puedeEnviar en la consulta existente, no del mensaje orientativo de la interfaz. No se modifica TA_2.

## Instrucciones para diagramas posteriores
Actualizar el boceto de UI del estudiante: bandeja con siguiente paso y detalle con tres pestañas. En CU03 representar consulta de observaciones y estado; en CU04/CU18, lectura del PDF firmado, envío exclusivo de nueva versión y cargo. Las observaciones previas permanecen como antecedente después de validar el informe. Sin cambios de DDD, C4 ni clases de dominio.

## Comprobaciones esenciales
- Inspección visual previa con la sesión estudiante: una revisión antigua ya validada mostraba el encabezado de subsanación como si estuviera pendiente.
- npm run build: correcto, incluidas las plantillas Angular.
- docker compose up -d --build portal-web: correcto.
- Comprobación visual posterior pendiente: al recargar el navegador solicita iniciar sesión. No se enviaron correcciones ni se modificó el expediente para probar.

