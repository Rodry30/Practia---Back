# Navegación docente y paso de envío

La verificación de una asignación real encontró estado DOCENTE_ASIGNADO y ausencia de
envio_informe. CU10 registra al calificador; CU11 entrega el informe y crea su primera
versión. La bandeja docente consulta informes efectivamente enviados, no asignaciones
pendientes. Esta regla de proceso se conserva; no se avanzó el trámite real durante la revisión.

Corrección: menú/tarjeta docente Informes recibidos → /docente/informes. El enlace
genérico /expedientes redirige a la sección correspondiente a cada rol, en lugar de
una pantalla pendiente. Comisión muestra aviso explícito cuando falta Enviar informe
al docente. No cambian APIs, asignaciones, versiones, documentos o permisos.

Validación: consulta de estado/asignación/envío en PostgreSQL y compilación Angular
de producción en Docker. Sin prueba visual ni regresión completa. TA_2 sin cambios.
Diagramas futuros: mantener CU10 y CU11 separados; después de asignar mostrar envío
pendiente y solo tras CU11 disponibilidad en bandeja docente. No añadir envío automático.
