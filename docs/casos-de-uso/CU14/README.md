# CU14 — Revisar informe

> Actualización posterior: CU16 ya registra la conformidad del docente sobre la versión entregada. Ver [CU16](../CU16/README.md). CU13 y CU09 siguen pendientes; la evidencia original de esta entrega se conserva a continuación.

> Actualización posterior: CU12 Formalizar observaciones ya está implementado. Ver [CU12](../CU12/README.md). La evidencia y el alcance originales de CU14 se conservan a continuación.

Implementado el 13/12/2026. Actor: docente calificador asignado. Continúa CU11.
Incluye, por solicitud del responsable, el registro de observaciones y la carga del
PDF con observaciones firmadas correspondiente a CU15. No renumerar ni eliminar CU15
del catálogo de casos: es la funcionalidad de registro observada integrada en esta entrega.
La conformidad académica sin observaciones corresponde a CU16 y sigue pendiente.

## Propósito y acceso

El docente consulta el primer entregable recibido, descarga el original, lo revisa,
registra un resumen y adjunta un PDF con sus observaciones firmadas. La revisión queda
vinculada a la versión evaluada. El original del estudiante se conserva sin reemplazo.
La Comisión puede consultar el resultado y descargar el PDF para formalizarlo después
(CU12); no se publica automáticamente al estudiante ni se altera su expediente original.

- Docente: Evaluaciones → Informes recibidos → Revisar informe (/docente/informes/{id}).
- Comisión: Expedientes derivados → abrir expediente → Docente calificador →
  Envío del informe → Revisión del informe. Consulta y descarga, sin editar la revisión.
- Tras registrar, se presenta el cargo de revisión; la bandeja distingue Pendiente de
  revisión de Observado por docente. La pantalla conserva el acceso a ambos archivos.

## Reglas de negocio confirmadas

RQ-03 es el primer entregable del informe de prácticas elaborado por el estudiante.
La estructura (REF-01) es material de consulta para prepararlo, no un adjunto exigido.
El PDF con observaciones firmadas es un **adjunto de la revisión del docente**, no una
nueva versión entregada por el estudiante ni un reemplazo del archivo original.
La futura subsanación CU04/CU18 contendrá solo una nueva versión del informe;
se conservarán los requisitos del expediente y el docente asignado.

El docente declara que el PDF contiene las observaciones firmadas. Se registra esa
declaración y su identidad autenticada. **No se genera una firma ni se certifica su
autenticidad o validez criptográfica.** El control de PDF comprueba extensión, cabecera,
marcador de fin y tamaño; no incluye análisis estructural completo ni antivirus.

## Precondiciones y datos

1. Sesión DOCENTE con Escuela identificada y asignación al informe.
2. Informe enviado formalmente por la Comisión (CU11), estado PENDIENTE_REVISION.
3. Versión del comando igual a la versión recibida.
4. Resumen de observaciones obligatorio: entre 1 y 5000 caracteres tras quitar espacios externos.
5. Un PDF no vacío, máximo 10 MB, y confirmación explícita de que contiene las firmas.

El formulario envía revisionId, versionId, observaciones, firmaDeclarada y archivo.
El backend obtiene docente y Escuela del JWT; no acepta identidades sustituidas en el cuerpo.

## Flujo principal

1. El docente abre un informe de su bandeja y consulta la versión recibida.
2. Descarga el PDF original del estudiante para revisarlo.
3. Escribe el resumen, selecciona el PDF con observaciones firmadas y confirma la declaración.
4. El sistema valida identidad, Escuela, asignación, versión, estado, campos y archivo.
5. Calcula el hash del PDF y la huella del envío para reconocer un reintento idéntico.
6. En una transacción local, bloquea el expediente, vuelve a comprobar si existe revisión,
   escribe el archivo con un nombre interno nuevo y registra revisión, historial y outbox.
7. Cambia informe PENDIENTE_REVISION → OBSERVADO_DOCENTE y devuelve cargo con fecha,
   docente, versión, resumen, nombre del PDF y declaración de firma registrada.
8. El docente y la Comisión pueden descargar el adjunto de observaciones por una ruta
   autenticada. La Comisión lo recibe pendiente de formalización en CU12.

## Alternativas

| Situación | Resultado |
|---|---|
| Sin sesión / rol diferente | 401 / 403 |
| Docente no asignado o Escuela distinta | 404; no consultar ni descargar el informe ajeno |
| No se ha enviado el informe en CU11 | 404; todavía no está disponible para revisar |
| Resumen vacío, demasiado largo o datos incompletos | 400 |
| Falta PDF o declaración de firma | 400 |
| Archivo sin contenido PDF aceptable | 415; un archivo vacío devuelve 400 |
| PDF mayor de 10 MB | 413 |
| La versión o el estado ya no corresponden | 409; actualizar |
| Misma clave, versión, docente, resumen, nombre y contenido | 200; recuperar el mismo cargo |
| Otra clave o contenido sobre una versión ya revisada | 409; no reemplazar la revisión |
| Fallo de persistencia tras copiar | Rollback local y eliminación de la copia nueva; original intacto |
| Respuesta incierta en la interfaz | Conservar datos y clave para reintentar, o actualizar para consultar el cargo |

## Diseño y persistencia

Todo el registro ocurre en **BC03 Evaluación de Informes**. No se modifica BC02 ni
se añaden servicios o contextos. El estado del expediente de BC02 permanece
DERIVADO_COMISION; OBSERVADO_DOCENTE es un estado del informe académico en BC03.
Una observación del docente no equivale todavía a observaciones formalizadas o
comunicadas al estudiante por la Comisión/Secretaría.

RevisarInformeUseCase usa EnvioInformeRepository para validar el destinatario,
RevisionInformeRepository para el registro y ArchivoInformePort para el adjunto.
Las rutas de docente y Comisión aplican controles de rol y ámbito independientes.
La descarga verifica tamaño y SHA-256. Los DTO no exponen rutas físicas, huellas ni JWT.

La migración V4 amplía revision con nombre_original, ruta_archivo, tamanio, sha256,
firma_declarada y huella. Hay una revisión por version_id y el registro OBSERVADO
requiere adjunto y declaración de firma. El comando guarda resultado OBSERVADO;
el informe pasa a OBSERVADO_DOCENTE. El evento es InformeObservadoPorDocente.
La revisión se enlaza con version_informe mediante su FK local. No hay nuevas FK entre bases.

Se mantiene un solo volumen practia_files y la subárea privada de Evaluación.
ArchivoInformeLocalAdapter crea otro archivo bajo STORAGE_ROOT/informes/{informeId}/,
con un UUID interno y CREATE_NEW. No sobrescribe la versión del estudiante. No se añade
otra fila version_informe por este adjunto: es evidencia de una revisión de esa versión.
El expediente inicial conserva sus seis PDFs y Evaluación conserva original más adjunto.

La actualización de estado, revisión, historial y outbox es transaccional en PostgreSQL.
Se usa el bloqueo por expediente compartido con CU11, relectura y restricciones únicas.
El almacenamiento de archivos no participa de una transacción distribuida: la limpieza
atiende fallos conocidos; la reconciliación de huérfanos por caída abrupta sigue pendiente.
Los eventos quedan en outbox: **su publicación y el envío de notificaciones siguen pendientes**.

## API

| Método | Ruta | Acceso |
|---|---|---|
| GET | /api/evaluacion/docente/informes/{informeId}/revision | Docente asignado; original identificado y revisión opcional |
| POST | misma ruta | Docente asignado; 201 nuevo / 200 reintento |
| GET | misma ruta + /archivo | Docente asignado; PDF de observaciones |
| GET | /api/evaluacion/comision/expedientes/{expedienteId}/revision | Comisión de la misma Escuela; consulta |
| GET | misma ruta + /archivo | Comisión de la misma Escuela; PDF de observaciones |

POST multipart/form-data: parte datos (application/json) y parte archivo (PDF).
datos = {revisionId: UUID, versionId: UUID, observaciones: string, firmaDeclarada: true}.
No indicar manualmente el boundary desde Angular: HttpClient lo genera con FormData.
Límite Spring: 10 MB por archivo y 11 MB por petición. Respuestas y descargas no-store.
La ruta original /api/evaluacion/docente/informes/{id}/archivo sigue devolviendo
el PDF del estudiante, incluso después de registrar las observaciones.

## Trazabilidad para el documento posterior

| Requisito / regla | Diseño | Implementación | Evidencia esencial |
|---|---|---|---|
| RF-CU14-01 Revisar la versión recibida | Informe, VersionInforme, asignación | Consulta y ruta docente protegida | HTTP versión recibida y acceso ajeno denegado |
| RF-CU14-02 Registrar observaciones con PDF firmado declarado | RevisionInforme → versión, adjunto independiente | RevisarInformeUseCase + V4 + formulario | Unitaria declaración/PDF; HTTP 201 y falta de archivo 400 |
| RN-CU14-01 Preservar el informe original | Archivo de versión distinto del adjunto de revisión | ArchivoInformePort, sin UPDATE de version_informe | HTTP original idéntico por bytes y SHA-256 |
| RN-CU14-02 Una revisión por versión, sin sustitución silenciosa | Clave, huella, índice único y bloqueo | RevisionInformeRepository + idempotencia | HTTP reintento 200 y otra clave 409 |
| RF-CU14-03 Remitir el resultado para formalización de Comisión | OBSERVADO_DOCENTE; consulta por Escuela | API Comisión, historial y outbox | Descarga Comisión y persistencia: 1 revisión, 1 versión |
| RNF-CU14-01 Autorización y trazabilidad | JWT, docente asignado, Escuela | Controladores y consultas filtradas | HTTP 401/403/404; docente/fecha/declaración persistidos |
| RNF-CU14-02 Consistencia ante errores | TX local y compensación de archivo | Use case + repositorio + almacenamiento | Unitaria fallo SQL elimina solo copia nueva |

## Verificación esencial

Se ejecutaron únicamente **5 pruebas unitarias de CU14** y **10 comprobaciones HTTP**
con una sola solicitud técnica recorriendo el flujo previo. Todas correctas.
Se comprobó registro multipart real, ausencia de archivo, restricciones de sesión/rol,
acceso de otro docente, reintento, conflicto, descarga de ambos actores y original intacto.
Persistencia: una versión del estudiante, una revisión, estado OBSERVADO_DOCENTE,
tres entradas de historial y tres eventos contando CU10/CU11; ningún evento publicado.
La fixture usa un PDF técnico y declaración de prueba; no demuestra una firma auténtica.

Compilación Java 21 y Angular de producción correctas, contenedores Evaluación y portal
actualizados. No se ejecutó regresión completa ni prueba visual de extremo a extremo.
Se respaldaron y retiraron una solicitud, una cuenta temporal y ocho archivos técnicos,
sin alterar expedientes reales. Evidencia JSON en 2026-12-13 de este caso.

## Continuación

Seguir la rama observada con **CU12 Formalizar observaciones** por la Comisión, antes
de comunicarlas al estudiante y habilitar la subsanación. CU16 cubre la rama conforme.
Chat, asistencia IA, publicación de eventos y notificaciones no se implementan en CU14.
Las instrucciones específicas de diagramas están en docs/diagramas-pendientes.md.
TA_2 no se modifica y no se generan imágenes en esta entrega.
