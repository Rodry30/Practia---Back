# CU04/CU18 — Subsanar informe adjuntando una nueva versión

> Actualización posterior: las remisiones de correcciones Secretaría → Comisión → mismo docente ya están implementadas. Ver [CU07/CU11 remisiones](../CU07-CU11-remisiones/README.md). Se conserva a continuación el alcance original de esta entrega.

Implementado el 13/12/2026. Actor: estudiante titular. Continúa CU08.
CU04 subsana el informe y utiliza CU18 para adjuntar su nueva versión. No vuelve a
presentarse CU02 ni se crea otro expediente o una asignación de docente nueva.
TA_2 no se modifica; este detalle se conserva para documentar posteriormente.

## Regla del negocio y alcance

El estudiante envía **solo un PDF del informe corregido**. Se conservan los seis
documentos iniciales de CU02, el primer entregable, el PDF con observaciones firmadas,
la formalización, comunicación y el mismo docente calificador. Se añade una fila de
versión del informe y un registro de subsanación; los archivos anteriores no se reemplazan.

Se contrastó el BPMN aportado: en la fase de subsanación Secretaría recibe el informe
corregido, lo remite a la Comisión y esta lo envía al docente ya asignado. Por ello,
CU04 termina en **SUBSANACION_PRESENTADA**, pendiente de esas remisiones. No entrega
automáticamente la versión corregida al docente ni omite Secretaría/Comisión.

En esta entrega el titular y Secretaría pueden consultar y descargar las versiones
original/corregida. La Comisión y el docente conservan los archivos ya entregados;
no obtienen acceso anticipado a la nueva versión por estas rutas. La remisión posterior
de la corrección es el siguiente desarrollo, conservando la asignación inicial.

## Acceso y precondiciones

- Estudiante: Mis observaciones → abrir expediente → Subsanar el informe.
  La pantalla muestra el docente conservado, un selector PDF, comentario opcional,
  declaración de envío, cargo persistente e historial de versiones descargables.
- Secretaría: Comunicar observaciones → Comunicadas → abrir expediente → Versiones
  del informe. Se identifica la subsanación presentada y se descarga la corrección.

1. Sesión ESTUDIANTE, Escuela identificada y titularidad del informe.
2. Observaciones formalizadas y comunicadas al titular en CU12/CU08.
3. Informe en estado OBSERVACIONES_COMUNICADAS y versión observada coincidente.
4. Una comunicación sin subsanación registrada, salvo reintento idéntico.
5. Un PDF no vacío de hasta 10 MB y confirmación de que corresponde al informe corregido.
6. Comentario opcional: máximo 2000 caracteres tras quitar espacios externos.

El estudiante no puede cambiar docente, Escuela, titular ni documentos del expediente
desde este comando. Esos datos provienen de los registros existentes y del JWT.
No se exige firma del estudiante ni una nueva carga de requisitos administrativos.

## Flujo principal

1. El estudiante consulta las observaciones comunicadas y el PDF firmado del docente.
2. Abre la sección de subsanación, identifica la versión observada y su docente actual.
3. Selecciona únicamente el PDF corregido, añade comentario opcional y confirma el envío.
4. El backend valida titularidad, Escuela, declaración, comunicación y versión esperadas,
   estado y archivo; rechaza más de un PDF o partes de archivo adicionales.
5. Calcula SHA-256 del archivo y huella del envío para reconocer reintentos idénticos.
6. En transacción local bloquea el expediente y relee la comunicación/subsanación.
7. Asigna el siguiente número de versión, crea un archivo privado con UUID nuevo,
   inserta version_informe y subsanacion_informe, y cambia a SUBSANACION_PRESENTADA.
8. Registra historial y evento InformeSubsanadoPresentado en la misma transacción.
9. Devuelve cargo con número/nombre de versión, fecha, comentario y docente conservado.
10. El historial permite descargar el primer entregable y la corrección; Secretaría
    dispone de la nueva versión para continuar el flujo del BPMN.

## Alternativas y controles

| Situación | Resultado |
|---|---|
| Sin sesión o rol diferente | 401 / 403 |
| Estudiante ajeno o Escuela diferente | 404; tampoco consulta historial o archivos |
| Todavía no hay observaciones comunicadas | 409 |
| Declaración o identificadores ausentes / comentario excesivo | 400 |
| Archivo vacío o más de un PDF | 400 |
| Archivo con extensión/cabecera/final no compatibles con PDF | 415 |
| Archivo mayor de 10 MB | 413 |
| Comunicación/versión cambió o estado no subsanable | 409; actualizar |
| Reintento con misma clave y datos/contenido | 200; recuperar cargo y versión existentes |
| Otra clave o contenido para comunicación ya subsanada | 409; no agregar otra versión |
| Dos envíos idénticos simultáneos | Uno 201 y otro 200; una sola versión nueva |
| Fallo SQL después de crear archivo | Rollback y retirada solo de la copia nueva |
| Respuesta incierta | Conservar clave/datos/archivo para reintentar o consultar el cargo |

La comprobación del PDF es de extensión, cabecera, marcador final y tamaño, como en
los adjuntos existentes. No interpreta automáticamente si el contenido corrige todas
las observaciones. Esa decisión corresponde al docente cuando reciba la nueva versión.

## Arquitectura y datos

CU04/CU18 se registra en **BC03 Evaluación de Informes**; BC02 conserva el expediente
inicial y sus seis adjuntos. No hay acceso a bases ajenas ni nuevas llamadas entre
contextos. El estado BC02 permanece DERIVADO_COMISION; el estado académico BC03 pasa
OBSERVACIONES_COMUNICADAS → SUBSANACION_PRESENTADA. Se mantienen cinco contextos.

SubsanarInformeUseCase usa SubsanacionInformeRepository, ComunicacionObservacionesRepository
y ArchivoInformePort. La migración V7 crea subsanacion_informe, vinculada a comunicación,
informe y versiones anterior/nueva. Registra estudiante, docente y nombre histórico,
fecha, comentario y huella. La comunicación es única para evitar más de una subsanación
del mismo ciclo; una comunicación posterior podrá habilitar otra corrección.

El número siguiente se calcula bajo bloqueo por expediente. Las FK de versión+informe,
la unicidad de versión nueva y la restricción ya existente (informe_id,numero) conservan
la secuencia y evitan duplicados. Se comprueba que la comunicación formalizada corresponda
al mismo informe y versión observada. El UPDATE de estado exige Escuela, estudiante y
docente originales; no cambia ninguno de esos campos ni asignacion_calificador.

El archivo se guarda con UUID nuevo en la subárea de informes del único volumen
practia_files, usando CREATE_NEW. La versión observada y las observaciones firmadas
son archivos independientes, conservados. La descarga verifica tamaño y SHA-256.
El historial devuelve hasta 100 versiones, ordenadas de mayor a menor número, con
metadatos públicos; las rutas físicas, hashes, huellas y JWT no se exponen en esos DTO.

La transacción local incluye versión, subsanación, estado, historial y outbox. El storage
no tiene una transacción distribuida con PostgreSQL: se elimina la copia ante fallos
conocidos; la reconciliación de huérfanos por caída abrupta sigue pendiente.
El evento InformeSubsanadoPresentado queda en outbox, sin publicación ni correo automático.

Las consultas actuales del docente siguen utilizando envio_informe.version_id, que
identifica la versión entregada en CU11. CU04 no actualiza ese puntero ni su envío inicial.
La remisión posterior deberá conservar historial de entregas y habilitar la nueva versión
al mismo docente, sin reemplazar evidencia histórica. Las rutas nuevas de versiones se
limitan al estudiante titular y Secretaría de la Escuela; no a Comisión o docente.

## API

| Método | Ruta | Acceso / resultado |
|---|---|---|
| GET | /api/evaluacion/estudiante/expedientes/{id}/subsanacion | Titular; elegibilidad y cargo opcional |
| POST | misma ruta | Titular; multipart, 201 nuevo / 200 reintento |
| GET | /api/evaluacion/estudiante/expedientes/{id}/versiones | Titular; historial |
| GET | misma ruta + /{versionId}/archivo | Titular; PDF de esa versión |
| GET | /api/evaluacion/secretaria/expedientes/{id}/versiones | Secretaría de la Escuela |
| GET | misma ruta + /{versionId}/archivo | Secretaría de la Escuela |

POST: parte datos (application/json) y un archivo (PDF).
datos = {subsanacionId: UUID, comunicacionId: UUID, versionObservadaId: UUID,
comentario: string opcional, declaracion: true}.
Angular usa FormData sin construir manualmente el boundary. Se mantienen límites Spring
de 10 MB por archivo y 11 MB por petición y las respuestas/descargas no-store.
No se permite enviar campos para cambiar los seis adjuntos ni el docente.

## Trazabilidad para el informe

| Requisito / regla | Diseño e implementación | Evidencia esencial |
|---|---|---|
| RF-CU04-01 Subsanar solo observaciones comunicadas | Validación de comunicación/versión/estado | Unitaria y HTTP envío anterior a CU08 denegado |
| RF-CU18-01 Adjuntar solo nueva versión del informe | Multipart único, version_informe, V7 | HTTP más de un PDF 400 y versión 2 recibida |
| RN-CU04-01 Conservar expediente y docente | Sin UPDATE en BC02 o asignación; snapshot de docente | HTTP seis documentos y versión entregada intactos; DB una asignación |
| RF-CU04-02 Conservar y consultar versiones | Archivo por UUID e historial autenticado | HTTP descarga nueva y original; dos versiones |
| RNF-CU04-01 Privacidad por Escuela/titular/etapa | JWT y consultas filtradas; acceso Secretaría | HTTP estudiante ajeno denegado y Comisión sin acceso anticipado |
| RNF-CU04-02 Idempotencia y consistencia | Clave, huella, bloqueo, TX y restricciones | Unitarias y HTTP simultáneos 201/200, otra clave 409 |
| RN-CU04-02 Seguir ruta de remisión del BPMN | SUBSANACION_PRESENTADA sin cambiar envío a docente | HTTP Secretaría descarga; docente conserva versión entregada previa |
| RNF-CU04-03 Compensar fallo de persistencia | Eliminación solo de copia nueva | Unitaria fallo SQL y original sin tocar |

## Verificación esencial

Se ejecutaron **5 unitarias nuevas y 9 escenarios HTTP esenciales**, todos correctos,
con una sola solicitud técnica. Se incluyeron dos reintentos simultáneos del mismo
envío, sin duplicar versiones. Se verificaron ambos archivos de informe, seis documentos
iniciales sin cambios, docente conservado, acceso de Secretaría y privacidad del estudiante.

Persistencia: dos versiones, una subsanación, una asignación, estado SUBSANACION_PRESENTADA,
seis entradas de historial y seis eventos contando los casos previos; cero eventos publicados.
La versión entregada antes al docente no cambió. Compilación Java 21 y Angular de producción
correctas; Docker actualizado. No se ejecutaron regresión completa ni prueba visual extensa.
Se respaldaron y retiraron una solicitud, una cuenta temporal y nueve archivos técnicos.
Evidencia: carpeta 2026-12-13. Los datos reales permanecen sin alteraciones.

## Continuación

Siguiente desarrollo: remisión del informe corregido por Secretaría → Comisión →
docente asignado. Debe mantener la asignación, identificar la versión concreta entregada
y permitir otra revisión/formalización/comunicación si vuelven a existir observaciones.
Después se desarrollará la rama de conformidad CU16 y validación/emisión correspondientes.
Instrucciones de diagramas: docs/diagramas-pendientes.md, sección CU04/CU18.
