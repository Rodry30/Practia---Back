# CU05 — Consultar y descargar la constancia

Implementado el 13/12/2026. Actor: Estudiante titular. Continúa CU09, emisión por
Secretaría, y completa el acceso al resultado del trámite. TA_2 no se modifica;
las instrucciones de diagramas se guardan para documentarlo después.

## Objetivo y alcance

El estudiante consulta sus constancias emitidas y descarga el mismo PDF definitivo
registrado por Secretaría. No genera una nueva constancia ni modifica la emisión,
el expediente, las versiones de informe o el docente. Descargar no cambia el estado
CONSTANCIA_EMITIDA ni añade un evento outbox; no se interpreta como entrega por correo.

Accesos: Inicio → Mis constancias, menú Constancias o el botón Ver y descargar constancia
del cargo de una solicitud con estado CONSTANCIA_EMITIDA.
Rutas Angular /constancias y /constancias/{expedienteId}, protegidas por estudianteGuard.
Lista paginada, estado vacío, detalle, fecha, número, archivo y botón de descarga;
mensajes de error, actualización y bloqueo durante descarga. Conserva el estilo existente.
Los enlaces internos se recuperan tras iniciar sesión mediante una lista permitida.

## Precondiciones y reglas

1. JWT con rol ESTUDIANTE e identidad y Escuela válidas.
2. Expediente perteneciente al estudiante y a la Escuela de su sesión.
3. Estado CONSTANCIA_EMITIDA y registro de emisión de CU09 del mismo titular.
4. PDF privado disponible con tamaño y SHA-256 coincidentes con la emisión.

La lista se filtra en SQL por estudiante y Escuela, relacionando la constancia con
el expediente emitido. El detalle y la descarga verifican la titularidad antes de
leer el archivo. Un UUID conocido no concede acceso. El cliente no decide el titular.
La proyección pública solo expone id, expedienteId, numero, nombre, tamanio y emitidaEn;
no incluye rutas privadas, hashes ni identificadores internos de responsables/revisión.

## Flujo principal

1. El estudiante entra a Mis constancias y consulta la lista de emisiones propias.
2. Abre una constancia y consulta sus datos de emisión.
3. Solicita descargar el PDF.
4. BC02 valida rol, titularidad, Escuela, estado y existencia del registro.
5. Lee el archivo privado existente y verifica tamaño y SHA-256.
6. Devuelve application/pdf como attachment, con no-store y nosniff.
7. Angular descarga el blob con el nombre de la emisión y libera la URL temporal.

No se llama a BC03: CU09 ya conservó los antecedentes y el PDF definitivo en BC02.
Se reutiliza ArchivoConstanciaPort y la subárea expedientes/constancias del único
volumen practia_files. Sin nuevos archivos, tablas, migraciones, servicios o proveedores.

## Alternativas y errores

- Sin sesión: 401; otro rol: 403.
- Otra cuenta, otra Escuela, expediente inexistente o no emitido: 404 con mensaje común,
  sin revelar si existe una constancia ajena.
- Lista sin emisiones: 200 y lista vacía; la UI explica que aparecerá tras CU09.
- Paginación inválida: 400 (página 0..10000, tamaño 1..50; interfaz usa 20).
- Archivo ausente, alterado o no verificable: 503 sin entregar contenido inválido.
- Descargas repetidas devuelven el mismo PDF y conservan estado, versión e historial.
- La firma del PDF procede del documento aportado por Secretaría; no se certifica
  criptográficamente al descargarlo.

## Contrato API

| Método | Ruta | Respuesta |
|---|---|---|
| GET | /api/expedientes/constancias?pagina=0&tamanio=20 | constancias, pagina, tamanio, hayMas |
| GET | /api/expedientes/constancias/{expedienteId} | Metadatos mínimos de la constancia |
| GET | /api/expedientes/constancias/{expedienteId}/archivo | PDF privado verificado |

Se usa el identificador del expediente en las rutas de detalle/archivo, no el de
la constancia. Autorización en SecurityConfig y contexto de SolicitudesController.
ConsultarConstanciaEstudianteUseCase aplica las reglas; JdbcConstanciaRepository
implementa listarPropias; ConstanciasEstudianteController expone las tres lecturas.

## Trazabilidad y pruebas esenciales

| Requisito | Diseño | Evidencia |
|---|---|---|
| Descargar resultado propio | Use case, API y MisConstanciasComponent | Unitaria del titular + HTTP metadatos/PDF |
| Aislar titulares y Escuelas | Propiedad previa y SQL filtrado | Unitaria de acceso + HTTP estudiante ajeno/otra Escuela |
| Exigir emisión | Estado y registro CU09 | Unitaria pendiente + HTTP previo a emitir |
| Mantener integridad | ArchivoConstanciaPort, tamaño y hash | Unitaria PDF alterado + HTTP bytes idénticos |
| Conservar expediente | Operaciones de solo lectura | HTTP descarga repetida sin cambios |
| Lista acotada | Paginación y proyección mínima | Unitaria de límites + HTTP lista/límites |

Pasaron 5 unitarias específicas y 10 escenarios HTTP. Compilación Java 21 y Angular
de producción en Docker correctas. Sin regresión completa ni prueba visual de navegador.
Evidencia en 2026-12-13/. La fixture recorrió el flujo hasta CU09 para disponer de
una emisión; se retiraron la solicitud y la cuenta técnica con respaldo de 11 PDF.
No se enviaron correos ni se publicaron eventos. Datos y PDF de prueba sin validez oficial.

## Diagramas pendientes

Instrucciones en ../../diagramas-pendientes.md, sección CU05. El flujo principal llega
hasta la descarga del resultado. Chat, asistente IA y entrega de notificaciones se
mantienen como funcionalidades adicionales pendientes de implementar y documentar.
