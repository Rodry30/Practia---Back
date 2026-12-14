# CU03 — Consultar estado y observaciones

Implementado el 13/12/2026. Actor: Estudiante. Integra la consulta del trámite propio
sin modificar el proceso, las escrituras de los otros CU o TA_2. Detalle y diagramas
se conservan localmente para incorporarlos después al documento.

## Alcance

Mis solicitudes muestra una bandeja propia paginada y permite abrir el seguimiento.
El detalle integra estado administrativo, etapa académica, docente asignado, revisión
de requisitos, últimas observaciones comunicadas e historial por fecha de ambos contextos.
El estudiante accede al cargo y documentos originales, la gestión de observaciones/
subsanación y la descarga de constancia cuando está emitida. Se reutilizan esos CU;
no se crean copias de archivos ni se reenvían documentos al consultar.

Acceso: menú Expedientes, tarjeta Expedientes del Inicio o botón Ver estado y
observaciones del cargo de solicitud. Rutas /mis-solicitudes y /mis-solicitudes/{id},
protegidas por estudianteGuard. La navegación pendiente se recupera tras login.

## Reglas y visibilidad

- JWT ESTUDIANTE y filtro por titular y Escuela en los dos contextos.
- La lista proyecta solo id, numero, asunto, estado administrativo y presentadoEn;
  consulta paginada sin cargar documentos por fila. Página 0..10000, tamaño 1..50.
- El detalle valida propiedad antes de consultar revisión e historial administrativo.
  Expone por documento su tipo, resultado y observación administrativa final.
- BC03 valida propiedad local del informe antes de devolver su docente e historial.
  OBSERVADO_DOCENTE y OBSERVACIONES_FORMALIZADAS se presentan como EN_REVISION tanto
  en estado como en historial. CU03 no expone el texto de observaciones sin CU08.
- Las observaciones se consultan por el contrato de CU08, que exige comunicación de
  Secretaría. Se muestra la última comunicación disponible, que puede corresponder
  a una versión previa; no se presenta como una nueva observación del estado actual.
- El estado principal del detalle da prioridad a CONSTANCIA_EMITIDA y RECHAZADO de BC02;
  en otros casos muestra la etapa BC03 cuando está disponible. La bandeja conserva
  explícitamente el estado administrativo y remite al detalle para la etapa académica.
- Historial: últimos 200 registros de cada contexto, con aviso si hay más. Orden por
  fecha y desempate estable por contexto/id. Se omiten actores internos, rutas y hashes.
  No existe una transacción o un reloj global entre las dos fuentes.
- Operaciones de lectura: no cambian estado, versión, documentos, asignación, historial
  ni eventos. Consultar no implica correo entregado o notificación leída.

## Flujo principal

1. Estudiante abre Mis solicitudes y selecciona su número de expediente.
2. Angular consulta BC02 para identidad del trámite, requisitos e historial administrativo.
3. Tras ese acceso válido, consulta en paralelo BC03 para avance académico y el contrato
   existente de observaciones comunicadas. Cada API recibe el JWT del estudiante.
4. Integra la etapa visible y ordena los hitos por fecha, señalando su contexto.
5. Presenta motivos de requisitos rechazados y observaciones académicas publicadas.
6. Ofrece enlaces a cargo/documentos, PDF de observaciones y corrección, o constancia.
7. Actualizar vuelve a leer las fuentes, sin escribir registros de negocio.

## Errores y disponibilidad parcial

401 sin sesión; 403 otro rol; 404 para trámite ajeno/inexistente sin revelar datos.
Una bandeja vacía devuelve 200. Paginación inválida devuelve 400.
El detalle administrativo ausente bloquea la composición. Un 404 académico indica que
no hay seguimiento disponible para esa cuenta (por ejemplo, aún sin asignación).
Un 404 de CU08 significa que no hay observaciones comunicadas disponibles.
Otros errores académicos conservan el detalle administrativo y muestran advertencias
separadas para etapa u observaciones, con acción Actualizar. No se confunden con ausencia
de observaciones. No se garantiza una foto atómica de ambos contextos; cambios simultáneos
pueden verse en consultas sucesivas. No se simula avance ni se consulta SQL de otra base.

## Arquitectura y contratos

| Método | Ruta | Responsable |
|---|---|---|
| GET | /api/expedientes/solicitudes?pagina=0&tamanio=20 | BC02 lista propia |
| GET | /api/expedientes/solicitudes/{id}/seguimiento | BC02 detalle administrativo |
| GET | /api/evaluacion/estudiante/expedientes/{id}/seguimiento | BC03 avance académico |
| GET | /api/evaluacion/estudiante/expedientes/{id}/observaciones | CU08 existente |

SeguimientoSolicitudController y ConsultarSeguimientoSolicitudUseCase usan
SolicitudRepository, RevisionAdministrativaRepository y SeguimientoSolicitudPort.
JdbcSeguimientoSolicitudAdapter accede solo a expedientes_db. SeguimientoInformeController,
ConsultarSeguimientoInformeUseCase y SeguimientoInformePort/JDBC acceden a evaluacion_db.
Angular SeguimientoService compone las lecturas por Gateway. Las rutas existentes ya están
protegidas por rol. Respuestas no-store y DTO mínimos. No se agregan microservicios,
almacenamiento, claves entre bases, migraciones o publicadores de eventos.

## Trazabilidad

| Requisito | Diseño | Evidencia |
|---|---|---|
| Encontrar solicitudes propias | Lista SQL filtrada, paginación y bandeja | Unitaria paginación + HTTP lista |
| Consultar etapa e historial | Proyecciones BC02/BC03 y composición Angular | HTTP administrativo/académico |
| Entender requisitos rechazados | Revisión por documento sin rutas | Unitaria motivos administrativos |
| Reservar observaciones hasta CU08 | Estados públicos y contrato de comunicación | Unitaria y HTTP antes/después de CU08 |
| Aislar cuentas y Escuelas | Propiedad antes de consultar antecedentes | Unitarias y HTTP ajeno/otra Escuela |
| Mantener el expediente | Lecturas sin escrituras | HTTP repetición y snapshots |

## Validación esencial y límites

5 unitarias (3 BC02 y 2 BC03) y 12 escenarios HTTP correctos, además de tipos Angular
y compilación Java 21/Angular producción en Docker. Sin regresión completa o prueba
visual de navegador; no se provocó una caída de BC03 por HTTP. La degradación parcial
se implementó en Angular y fue comprobada por compilación, no por una prueba de caída.
Los motivos de rechazo se verificaron con una unitaria; la fixture HTTP tuvo requisitos
conformes y recorrió revisión, formalización y comunicación de observaciones.
Una solicitud técnica y una cuenta ajena fueron retiradas con respaldo de sus 8 PDF.
Evidencia en 2026-12-13/. No se enviaron correos ni se publicaron eventos.

## Continuación

CU03 completa la consulta del flujo principal. Restan CU19 (chat) y CU20/CU21/CU22 (IA),
además de la entrega real de notificaciones. Ver ../../estado-casos-de-uso.md e
instrucciones de diagramas en ../../diagramas-pendientes.md, sección CU03.
