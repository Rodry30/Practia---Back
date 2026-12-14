# CU16 — Dar conformidad al informe

> Actualización posterior: CU13 ya valida el informe y conserva el PDF firmado de Comisión. Ver [CU13](../CU13/README.md). CU09 y CU05 siguen pendientes; la evidencia original de CU16 se conserva a continuación.

Implementado el 13/12/2026. Actor: docente calificador asignado. Continúa la revisión
CU14 sobre la última versión remitida en CU11, inicial o corregida. Prepara CU13,
validación de la Comisión. TA_2 no se modifica; este detalle queda para el informe posterior.

## Propósito y alcance

El docente elige entre registrar observaciones (CU15) y dar conformidad (CU16). Al
dar conformidad declara que revisó la versión recibida y no tiene observaciones
pendientes. Puede añadir un comentario opcional. El sistema registra versión, docente,
fecha y resultado CONFORME, y deja el informe pendiente de validación por la Comisión.

El BPMN indica que el docente informa a la Comisión que el informe es correcto; la
firma y validación de la Comisión corresponden al siguiente paso. CU16 no exige un
PDF de observaciones ni crea un documento firmado ficticio. Se conserva el informe
evaluado, las versiones anteriores y sus evidencias. No se certifica ninguna firma.

Acceso: Docente → Evaluaciones → Revisar informe → Dar conformidad al informe.
La Comisión consulta el resultado en Expedientes → Revisión del informe. El cargo
muestra fecha, versión y comentario; indica que queda pendiente de validación.

## Precondiciones y datos

1. Sesión DOCENTE con Escuela identificada y asignación al informe.
2. La Comisión ha remitido esa versión al docente; no basta con que exista una versión nueva.
3. Estado PENDIENTE_REVISION y versión esperada igual a la última entregada al docente.
4. No hay otro resultado de revisión para esa versión, salvo reintento idéntico de CU16.
5. Confirmación explícita y comentario opcional de hasta 2000 caracteres.
6. Informe disponible y coincidente con su tamaño y SHA-256 registrados.

Docente y Escuela proceden del JWT y de la asignación; el cuerpo no cambia esas identidades.
El comentario se conserva separado conceptualmente de las observaciones: en el DTO
existente utiliza el campo observaciones por compatibilidad y se presenta como Comentario.

## Flujo principal

1. El docente abre el informe recibido e identifica el número de versión.
2. Descarga y revisa el PDF. Selecciona Dar conformidad al informe.
3. Escribe un comentario opcional y confirma que no tiene observaciones pendientes.
4. El backend valida identidad, Escuela, versión, confirmación, estado y ausencia de revisión previa.
5. Verifica la integridad del PDF sin escribir ni modificar archivos.
6. En una transacción local bloquea el expediente, relee revisión y versión entregada,
   e impide aprobar una versión anterior que haya dejado de ser la vigente recibida.
7. Guarda una revisión CONFORME y cambia PENDIENTE_REVISION → CONFORME_DOCENTE;
   registra historial y evento InformeConformePorDocente en la misma transacción.
8. Devuelve el cargo. La Comisión ve la conformidad y continúa posteriormente con CU13.

## Alternativas

| Situación | Resultado |
|---|---|
| Sin sesión / rol distinto | 401 / 403 |
| Otro docente o Escuela ajena | 404 |
| Falta confirmación o identificadores / comentario excesivo | 400 |
| Versión distinta de la última recibida | 409; actualizar |
| Ya existe resultado observado o conforme con otra clave/datos | 409; no reemplazar |
| Estado distinto de PENDIENTE_REVISION | 409, salvo replay idéntico ya confirmado |
| Archivo ausente o integridad incorrecta | Error controlado; no registrar conformidad |
| Misma clave, docente, versión y comentario | 200; recuperar el cargo |
| Reintentos idénticos simultáneos | Un 201 y un 200; una sola conformidad |
| Intento posterior de registrar observaciones sobre versión conforme | 409 |
| Intento de formalizar observaciones de una revisión conforme en CU12 | 409; seguir CU13 |
| Descarga de un PDF de observaciones inexistente para CONFORME | 404, sin error por ruta nula |
| Fallo SQL | Rollback local de estado, revisión, historial y outbox; archivos intactos |

Una revisión por versión es un resultado inmutable: no se convierte una observación
ya registrada en conformidad sobre la misma versión ni se sustituye una conformidad
por observaciones. La rama observada exige subsanación y revisión de la versión corregida.
La interfaz congela la elección y los datos mientras guarda o la respuesta es incierta.

## Diseño y persistencia

CU16 pertenece a BC03 Evaluación de Informes. Se mantienen los cinco contextos y un
solo volumen practia_files. BC02 conserva el expediente en DERIVADO_COMISION y sus
seis documentos. La conformidad es académica del docente, no validación institucional
de Comisión, emisión de constancia o aprobación por IA.

DarConformidadUseCase usa EnvioInformeRepository, RevisionInformeRepository y
ArchivoInformePort (lectura). Comparte el bloqueo por expediente con CU14 y las remisiones.
Se relee la versión entregada dentro de la transacción; la actualización SQL condicionada
exige docente, Escuela, estado y versión realmente entregada más reciente.

RevisionInforme incorpora resultado OBSERVADO/CONFORME. Los constructores existentes
de CU14 conservan OBSERVADO. La migración V9 limita esos resultados y exige que CONFORME
carezca de nombre/ruta/tamaño/hash de PDF de observaciones, mantenga firma_declarada=false
y tenga huella para idempotencia. La unicidad version_id evita dos resultados por versión.
El comentario se guarda en observaciones; metadata de adjunto nula se representa en
el DTO como nombre null y tamaño 0. La vista no muestra descarga de PDF para CONFORME.

RevisarInformeUseCase ahora devuelve el resultado real persistido. La descarga de
observaciones comprueba que sea OBSERVADO. CU12 rechaza explícitamente la revisión
CONFORME, para no confundirla con formalización de observaciones.

La transacción guarda revisión, estado, historial y outbox. El evento queda pendiente
de publicación; no se envía correo ni se genera constancia automáticamente. El archivo
fuente y las versiones anteriores se leen sin alteración; CU16 no crea PDF adicionales.

## API

POST /api/evaluacion/docente/informes/{informeId}/conformidad, application/json:
{revisionId: UUID, versionId: UUID, comentario: string opcional, confirmada: true}.
201 nuevo registro; 200 reintento idéntico. Comentario nulo se normaliza a cadena vacía
y se quitan espacios externos. Respuesta no-store, con el contrato de resultado de revisión.

Las consultas GET de revisión existentes, tanto docente como Comisión, muestran
resultado CONFORME. Las rutas de descarga del informe y del historial permanecen
disponibles; la de PDF de observaciones devuelve 404 para una revisión conforme.

## Trazabilidad

| Requisito / regla | Diseño e implementación | Evidencia esencial |
|---|---|---|
| RF-CU16-01 Dar conformidad a versión recibida | DarConformidadUseCase + selección última entregada | HTTP conformidad de v2 y versión anterior 409 |
| RF-CU16-02 Responsable, fecha y comentario | Revisión CONFORME y cargo | POST/GET reales y persistencia |
| RN-CU16-01 Confirmación explícita | confirmada requerida y formulario | Unitaria + HTTP 400 sin confirmación |
| RN-CU16-02 Resultado único e inmutable | Índice por versión, bloqueo y huella | HTTP simultáneos 201/200 y conflictos posteriores |
| RNF-CU16-01 Autorización | JWT, docente asignado y Escuela | HTTP 401/403/404 y unitaria docente ajeno |
| RN-CU16-03 Conservar informe y seguir CU13 | Solo lectura, CONFORME_DOCENTE | PDF y seis requisitos intactos; Comisión consulta resultado |
| RNF-CU16-02 Integridad y consistencia | Hash del PDF y TX local | Unitaria integridad inválida; una conformidad y evento |

## Pruebas esenciales

Cinco unitarias nuevas y diez escenarios HTTP, todos correctos. Una única solicitud
técnica recorrió v1 observada → subsanación v2 → ambas remisiones → conformidad v2.
Se verificaron sesión/rol/docente, confirmación, versión obsoleta, replay simultáneo,
conflicto, consulta por Comisión, ausencia de PDF ficticio y conservación de originales.

Persistencia: dos versiones, dos revisiones (v1 OBSERVADO, v2 CONFORME), una conformidad,
una asignación, nueve entradas de historial y nueve eventos contando los antecedentes;
cero eventos publicados. Seis documentos iniciales intactos. Java 21 y Angular de
producción compilan; Docker actualizado. Sin regresión completa ni prueba visual extensa.
Se respaldaron y retiraron una solicitud, una cuenta temporal y nueve archivos técnicos.
CU16 no creó archivos. Evidencia: subcarpeta 2026-12-13.

## Continuación

Siguiente caso: CU13 Validar informe por la Comisión, seguido de CU09 Emitir constancia.
Las instrucciones de diagramas se conservan en docs/diagramas-pendientes.md.
