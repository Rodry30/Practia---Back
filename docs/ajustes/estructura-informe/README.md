# Plantilla orientativa del informe de prácticas — 2026-12-15

En Requisitos y formatos, tarjeta REF-01 Estructura del informe de prácticas,
se añade Descargar plantilla Word cuando no hay un formato institucional publicado.
Si formatoDisponible=true se conserva la descarga oficial del catálogo existente.
La plantilla orientativa no cambia el estado BORRADOR ni sustituye la validación
institucional. No se modifica el catálogo backend ni se añaden adjuntos obligatorios.

Archivo: frontend public/formatos/informe/estructura-informe-practicas.docx.
Fuente reproducible: scripts/generar-estructura-informe.py, requiere python-docx.
Contenido nativo editable: carátula, instrucciones, índice sugerido, introducción,
datos y contexto, objetivos, cronograma, actividades, métodos, dificultades,
resultados/evidencias, aprendizajes, conclusiones, recomendaciones, referencias y anexos.
No se encontró una estructura institucional en los archivos de referencia; los títulos
y la organización se presentan expresamente como orientativos y adaptables.

El estudiante reemplaza los campos, elimina las instrucciones, desarrolla su informe
y lo exporta a PDF. En CU02 adjunta el primer entregable real del informe (RQ-03),
no esta plantilla vacía. En CU04/CU18 subsana solo una nueva versión del informe.
Se mantienen los cinco documentos vigentes, el docente y los permisos de Estudiante.
El recurso público contiene únicamente campos en blanco, sin datos de personas reales.

Pruebas esenciales: compilación Angular, revisión visual de todas las páginas de la
plantilla renderizada y descarga HTTP con comprobación del paquete Word nativo.
Sin pruebas de backend ni llamadas a IA por este cambio de material informativo.

Diagramas pendientes: en CU01, alternativa de descarga orientativa REF-01 y prioridad
del formato oficial si existe. CU02 sigue recibiendo el informe desarrollado en PDF;
no se agrega una entrada documental al BPMN ni cambia el C4 o el mapa DDD.
TA_2 sin cambios.
