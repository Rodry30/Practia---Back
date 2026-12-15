# Cambio verificado a Gemini 3.5 Flash-Lite — 2026-12-14

Modelo predeterminado y activo: gemini-3.5-flash-lite. Se conserva la clave privada
de .env y no se modifica la facturación. Google publica entrada/salida gratuitas
para este modelo dentro del nivel gratuito; la cuota real depende del proyecto.
Fuente: https://aistudio.google.com/docs/pricing#gemini-3.5-flash-lite

## Comprobaciones esenciales realizadas

1. Una generación breve con texto ficticio, mismo contrato JSON: HTTP 200 y STOP.
2. GeminiRevisionAdapterTest: 4 pruebas correctas; ninguna batería adicional.
3. Imagen Docker Java 21 reconstruida y servicio IA actualizado sin reiniciar otros servicios.
4. Un intento real del análisis 96741c5d-36c8-4447-be0c-be0c1413863e usando
   la misma versión del PDF original, con escuela/docente/estado/huella verificados.
   Se recuperaron 10 páginas y 12938 caracteres. Se conservaron los 4 intentos
   anteriores; el intento 5 concluyó COMPLETADO con 5 hallazgos y sin error.
   Inicio 23:35:05, completado 23:35:09 (America/Lima). Texto temporal eliminado.
5. Pantalla docente actualizada mediante Actualizar análisis: COMPLETADO,
   GEMINI / gemini-3.5-flash-lite, cinco hallazgos y casillas de selección visibles.
   No se seleccionaron ni incorporaron hallazgos a una revisión formal.

El evento AnalisisPreliminarRehabilitado conserva modelo anterior/nuevo y el
contador previo. PDF, documentos del expediente, docente y revisiones intactos.
No se cambió el límite general de reintentos ni se estableció fallback automático.
El éxito prueba ejecución y consulta del análisis; no certifica exactitud académica
ni verifica como verdadero el contenido de las sugerencias del proveedor.

## Diagramas pendientes

En C4 mantener Gemini como proveedor externo configurable de BC05; el nombre del
modelo es configuración. En secuencia CU20/CU21 mostrar JSON validado, persistencia
y consulta COMPLETADO con hallazgos. CU22 conserva selección/adaptación humana.
No se modifica TA_2 ni se añade un contexto de negocio.
