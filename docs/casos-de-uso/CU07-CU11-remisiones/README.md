# CU07/CU11 — Remisión del informe corregido

> Actualización posterior: CU16 ya registra la conformidad del docente sobre la versión entregada. Ver [CU16](../CU16/README.md). CU13 y CU09 siguen pendientes; la evidencia original de esta entrega se conserva a continuación.

Implementado el 13/12/2026. Extiende CU07 para la remisión de la corrección por
Secretaría a la Comisión y CU11 para su envío por la Comisión al docente ya asignado.
Continúa CU04/CU18. Se conservan los identificadores del catálogo; no se crea otro
caso de uso por cada versión. TA_2 no se modifica en esta entrega.

## Propósito y reglas

El BPMN aportado separa la subsanación del expediente inicial: Secretaría recibe el
informe corregido, lo remite a la Comisión y esta lo envía al mismo docente calificador.
Se implementan esas dos acciones explícitas, con cargo independiente por etapa y
versión. No se vuelve a adjuntar el archivo ni se modifica la asignación inicial.

El original y todas las versiones corregidas permanecen almacenados. El envío inicial
CU11 se conserva inmutable. La nueva remisión referencia el archivo existente y habilita
su acceso según etapa. No se crean copias, documentos, asignaciones o expedientes nuevos.

## Acceso

- Secretaría: Correcciones pendientes → Ver y remitir → Remitir a la Comisión.
  La bandeja /secretaria/subsanaciones enlaza /secretaria/observaciones/{expedienteId}.
- Comisión: Correcciones pendientes → Ver y remitir → Remitir al docente asignado.
  La bandeja /comision/subsanaciones enlaza /comision/expedientes/{expedienteId}.
- Docente: Evaluaciones → Revisar informe. Ve el número de la última versión remitida,
  puede descargarla y registrar su revisión. El historial conserva los informes anteriores
  que recibió, con sus PDF descargables.
- Estudiante: el cargo de subsanación reconoce presentación, recepción por Comisión
  y remisión al docente al actualizar. Los requisitos iniciales permanecen en su expediente.

## Precondiciones

1. Secretaría o Comisión autenticada con Escuela identificada.
2. Subsanación CU04/CU18 existente, con versión concreta, número y docente conservado.
3. Para enviar a Comisión: estado SUBSANACION_PRESENTADA.
4. Para enviar a docente: estado SUBSANACION_EN_COMISION y cargo previo de Secretaría
   para la misma subsanación/versión.
5. Confirmación explícita de remisión. Nota administrativa opcional, hasta 2000 caracteres.
6. El docente registrado coincide con el de la subsanación y el PDF supera verificación
   de tamaño y SHA-256. No se permite elegir otro destinatario en el comando.

## Flujos principales

### Secretaría → Comisión (CU07, rama de subsanación)

1. Secretaría consulta su bandeja de correcciones pendientes de su Escuela.
2. Abre la corrección, identifica versión y docente y puede descargar el PDF.
3. Añade nota opcional y confirma Remitir a la Comisión.
4. El backend valida ámbito, versión/subsanación, estado, docente e integridad.
5. En una transacción local bloquea el expediente y relee la remisión para idempotencia.
6. Registra destino COMISION, actor, fecha y nota; cambia a SUBSANACION_EN_COMISION;
   guarda historial y outbox.
7. Comisión ya puede ver la corrección en su bandeja y descargar esa versión. El docente
   todavía conserva acceso solo a las versiones previamente entregadas.

### Comisión → mismo docente (CU11, rama de subsanación)

1. Comisión consulta las correcciones recibidas de Secretaría y pendientes de remitir.
2. Abre la corrección y confirma su envío al docente conservado, con nota opcional.
3. El backend exige la remisión previa de Secretaría para esa misma versión.
4. En transacción local registra destino DOCENTE, actor, fecha, nota, historial y outbox;
   cambia a PENDIENTE_REVISION.
5. El docente consulta la última versión realmente remitida y puede revisarla con CU14/CU15.
6. Si vuelve a observar, CU12/CU08/CU04 operan sobre esa versión: el siguiente envío genera
   una nueva versión y se repiten las dos remisiones sin volver a asignar docente.

## Alternativas

| Situación | Resultado |
|---|---|
| Sin sesión / rol ajeno a la etapa | 401 / 403 |
| Otra Escuela / docente ajeno en consulta de versiones | 404 |
| Todavía no hay subsanación visible para la etapa | Consulta sin corrección; bandeja vacía |
| Comisión intenta remitir sin cargo de Secretaría | 409; no salta la primera etapa |
| Comisión/docente intenta descargar antes de recibir | 404 |
| Confirmación ausente o nota excesiva | 400 |
| Subsanación/versión esperadas distintas, docente cambiado o estado incorrecto | 409 |
| PDF no disponible o integridad incorrecta | Error controlado; no registrar remisión |
| Misma clave, actor, etapa, versión y nota | 200; recuperar el mismo cargo |
| Otra clave o datos para etapa ya remitida | 409; no reemplazar el cargo |
| Respuesta incierta | Conservar clave y datos para reintentar o actualizar |
| Fallo SQL | Rollback de remisión, estado, historial y outbox; archivos intactos |

## Cambios de arquitectura y datos

Se mantienen los cinco contextos. El expediente inicial CU07 sigue en BC02; estas
remisiones de versiones académicas pertenecen a BC03 Evaluación. Secretaría y Comisión
son actores del mismo flujo, no nuevos microservicios. No se añaden llamadas a bases
ajenas, copias de archivos, proveedores, volúmenes o puertos públicos.

V8 crea remision_subsanacion: id, subsanacion_id, version_id, informe_id, escuela_id,
docente_id, destino (COMISION/DOCENTE), actor_id, remitida_en, nota y huella. La unicidad
(subsanacion_id,destino) conserva un cargo por etapa. Las FK compuestas aseguran
subsanación, versión e informe correctos y la Escuela correspondiente.

El bloqueo por expediente se comparte con los casos anteriores. La actualización
condicionada exige el estado de origen, la última versión corregida y el mismo docente;
para destino DOCENTE exige también el cargo previo COMISION. Estado, cargo, historial
y outbox se guardan en una TX local. El storage solo se lee para verificar el archivo.

Estados del informe BC03:
SUBSANACION_PRESENTADA → SUBSANACION_EN_COMISION → PENDIENTE_REVISION.
El expediente BC02 permanece DERIVADO_COMISION; sus seis documentos no se modifican.

RemitirSubsanacionUseCase usa RemisionSubsanacionRepository, SubsanacionInformeRepository
y ArchivoInformePort. Las consultas de versiones de Comisión/docente filtran por
recepción en su etapa: envío inicial CU11 o remisión correspondiente de la corrección.
El docente exige además asignación a su identidad y Escuela.

EnvioInformeRepository conserva buscar() para el envío inicial inmutable y añade
buscarEntregado() para la última versión efectivamente remitida. buscarDocente() y su
bandeja también seleccionan esa última versión por número. Se añade numeroVersion
al DTO; desaparecen las etiquetas fijas de Versión 1 en la revisión del docente.
RevisarInformeUseCase y FormalizarObservacionesUseCase resuelven la versión entregada,
evitando revisar o formalizar por error la versión inicial después de una corrección.

La ruta docente /api/evaluacion/docente/informes/{id}/archivo ahora devuelve la última
versión entregada. Para el original y las anteriores se usan las rutas de historial.
envio_informe.version_id permanece apuntando a la versión inicial, sin perder su cargo.
Las revisiones, formalizaciones, comunicaciones y sus PDF anteriores se conservan en
sus registros. La pantalla de revisión muestra la revisión de la versión vigente.

Las bandejas de observaciones CU08 se agrupan por expediente y muestran la formalización
accesible más reciente, sin duplicar filas tras varios ciclos. El detalle por expediente
mantiene la regla de no mostrar al estudiante una comunicación que todavía no existe.

Eventos: InformeCorregidoRemitidoAComision e InformeCorregidoRemitidoAlDocente en outbox.
Publicación y correo siguen pendientes; los actores consultan el portal. No se genera
firma automática ni conformidad académica al remitir.

## API

| Método | Ruta | Acceso |
|---|---|---|
| GET | /api/evaluacion/secretaria/subsanaciones | Secretaría; pendientes, paginado |
| GET | /api/evaluacion/comision/subsanaciones | Comisión; recibidas de Secretaría, pendientes |
| GET/POST | /api/evaluacion/secretaria/expedientes/{id}/remision-corregido | Consulta/cargo o remisión a Comisión |
| GET/POST | /api/evaluacion/comision/expedientes/{id}/remision-corregido | Consulta/cargo o remisión a docente |
| GET | /api/evaluacion/comision/expedientes/{id}/versiones | Solo versiones recibidas por Comisión |
| GET | /api/evaluacion/docente/expedientes/{id}/versiones | Solo versiones entregadas al docente asignado |
| GET | las dos rutas anteriores + /{versionId}/archivo | PDF autorizado de la versión |

POST JSON: {remisionId: UUID, subsanacionId: UUID, versionId: UUID,
nota: string opcional, confirmada: true}. El destino se determina por la ruta y rol,
y el docente por los datos persistidos; no se aceptan destinatarios sustituidos.
Bandejas: pagina=0, tamanio=20; máximo 50. Historial: hasta 100 versiones. Respuestas no-store.

## Trazabilidad

| Requisito / regla | Diseño e implementación | Evidencia esencial |
|---|---|---|
| RF-CU07-R01 Remitir corrección a Comisión | Cargo destino COMISION y transición de estado | HTTP bandeja, remisión y acceso por etapa |
| RF-CU11-R01 Remitir al docente conservado | Cargo DOCENTE exige previo COMISION | Unitaria y HTTP intento de salto 409 |
| RN-R01 Conservar original, documentos y docente | Referencias a archivo/asignación existentes | Dos ciclos, seis documentos, una asignación y envío inicial intactos |
| RN-R02 Revisar/formalizar la versión entregada | Consulta versionada y numeroVersion | HTTP v2 revisada/formalizada/comunicada, v3 remitida con revisión limpia |
| RNF-R01 No adelantar acceso a la siguiente etapa | Historial/descarga filtrados por remisión | Comisión/docente 404 antes; docente ajeno 404 |
| RNF-R02 Idempotencia y consistencia | Clave, huella, bloqueo, TX y unicidad por etapa | HTTP replay/conflicto y cuatro cargos para dos correcciones |
| RF-R03 Historial sin duplicar bandejas | Versiones entregadas y última formalización por expediente | HTTP versiones 1/2/3 y una fila por expediente en CU08 |

## Pruebas esenciales

Cinco unitarias nuevas y diez escenarios HTTP, todos correctos. Se usó una sola
solicitud técnica con dos ciclos, porque la selección de versión era el riesgo principal:
v1 observada → v2 remitida/revisada/observada → v3 remitida al mismo docente.
Se verificaron acceso por etapa, replay/conflicto, historial y privacidad del docente.
No se ejecutó regresión completa ni una prueba visual de extremo a extremo.

Persistencia: tres versiones, dos revisiones, dos subsanaciones, cuatro remisiones,
una asignación, catorce entradas de historial y eventos contando los casos anteriores;
cero eventos publicados. Seis documentos de BC02 y envio_informe.version_id inicial
intactos. Java 21 y Angular producción compilan; Docker actualizado.
Se respaldaron y retiraron una solicitud, una cuenta temporal y once archivos de prueba.
Las remisiones no crearon PDF nuevos; estos pertenecían a los envíos/revisiones del ciclo.
Evidencia en 2026-12-13. Los datos reales no se alteraron.

## Continuación

Siguiente caso: CU16 Dar conformidad al informe por el docente, seguido de CU13
validación de Comisión y CU09 emisión de constancia por Secretaría. La rama observada
ya puede repetir subsanación, remisiones, revisión, formalización y comunicación.
Las instrucciones de diagramas están en docs/diagramas-pendientes.md.
