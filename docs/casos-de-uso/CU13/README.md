# CU13 — Validar el informe por la Comisión

Implementado el 13/12/2026. Actor principal: Comisión de Prácticas. Receptor: Secretaría.
Continúa CU16 Conformidad del docente y prepara CU09 Emitir constancia. TA_2 no se modifica;
el detalle y las instrucciones de diagramas se conservan para documentar después.

## Propósito y regla del negocio

El BPMN indica Firmar informe y enviar validación a Secretaría. Por ello la Comisión
valida la versión conforme por el docente y adjunta un PDF de ese informe firmado.
El sistema conserva la versión académica sin reemplazarla y guarda el firmado como
evidencia independiente de la validación. No es otra versión enviada por el estudiante.

La Comisión confirma la validación y declara que el PDF corresponde a la versión y
contiene sus firmas. No se genera una firma automáticamente ni se certifica su autenticidad.
Se comprueba formato básico PDF, tamaño e integridad de archivos; la correspondencia
del contenido firmado con el evaluado forma parte de la confirmación humana.

El resultado queda disponible en el portal de Secretaría para CU09. No se emite una
constancia ni se envía correo en este paso. Los eventos continúan pendientes de publicación.

## Acceso

- Comisión: Validar informes → Revisar y validar → Revisión del informe → Validación.
  Rutas /comision/validaciones y /comision/expedientes/{id}.
- Secretaría: Informes validados → Ver informe firmado. Rutas /secretaria/validaciones
  y /secretaria/validaciones/{id}. Solo consulta validaciones ya registradas de su Escuela.
- Docente asignado: Evaluaciones → Revisar informe, consulta la validación y descarga
  el firmado. El historial del informe académico permanece disponible por sus rutas existentes.

## Precondiciones y datos

1. Sesión COMISION con Escuela identificada y expediente de esa Escuela.
2. Última versión efectivamente remitida al docente, no una corrección todavía sin entregar.
3. Revisión CONFORME de CU16 para esa versión y el docente asignado.
4. Estado CONFORME_DOCENTE y ausencia de validación previa, salvo replay idéntico.
5. Un PDF firmado no vacío, máximo 10 MB; declaración de firmas y confirmación explícita.
6. Comentario opcional, máximo 2000 caracteres tras quitar espacios externos.
7. Archivo académico conforme disponible y coincidente con sus metadatos SHA-256/tamaño.

Identidad del responsable y Escuela proceden del JWT; docente y revisión proceden
de los antecedentes. El comando no cambia asignación ni documentos iniciales.

## Flujo principal

1. Comisión consulta su bandeja de versiones conformes pendientes de validar.
2. Abre el expediente y consulta conformidad y versión entregada al docente.
3. Descarga el informe conforme y prepara el PDF firmado por la Comisión.
4. Adjunta únicamente ese PDF, añade comentario opcional y confirma firmas y validación.
5. El backend valida ámbito, revisión conforme, docente, versión, estado y archivo.
6. Verifica el PDF académico de origen sin modificarlo y calcula hash/huella del adjunto.
7. En una transacción local bloquea el expediente, relee validación y versión entregada,
   crea un archivo con UUID nuevo y registra la validación y sus metadatos.
8. Cambia CONFORME_DOCENTE → INFORME_VALIDADO; guarda historial y outbox en la misma TX.
9. Presenta el cargo y retira el informe de la bandeja de pendientes de Comisión.
10. Secretaría consulta el registro y descarga el firmado desde Informes validados;
    puede continuar después con CU09. Docente conserva acceso a la evidencia validada.

## Alternativas

| Situación | Resultado |
|---|---|
| Sin sesión / rol no autorizado | 401 / 403 |
| Otra Escuela o docente ajeno al informe | 404 |
| Secretaría consulta antes de que exista validación | 404 para detalle y archivo |
| No existe conformidad, resultado observado o docente/revisión no coinciden | 409 |
| Versión esperada distinta de la última entregada | 409 |
| Confirmación/declaración ausentes o comentario excesivo | 400 |
| PDF vacío o más de un adjunto | 400 |
| Formato PDF básico inválido / mayor de 10 MB | 415 / 413 |
| Archivo conforme de origen no disponible o alterado | Error controlado; no registrar validación |
| Misma clave, actor, versión, revisión, comentario, nombre y contenido | 200; recuperar el cargo |
| Otra clave o datos para validación existente | 409; no reemplazar PDF ni registro |
| Dos reintentos idénticos simultáneos | Un 201 y un 200; una validación y archivo nuevo |
| Fallo SQL tras guardar adjunto | Rollback local y retirada solo del archivo nuevo |
| Respuesta incierta | Mantener clave/datos/archivo para reintentar o actualizar |

La validación es inmutable. No modifica el resultado del docente ni el PDF evaluado.
No habilita una nueva subsanación o una emisión de constancia automática.

## Arquitectura y datos

La validación académica pertenece a BC03 Evaluación de Informes. Se mantienen los cinco
contextos y el único volumen practia_files. BC02 conserva los seis adjuntos iniciales
y el expediente en DERIVADO_COMISION. INFORME_VALIDADO es un estado de BC03.

ValidarInformeUseCase usa EnvioInformeRepository.buscarEntregado, RevisionInformeRepository,
ValidacionInformeRepository y ArchivoInformePort. La versión se relee dentro del bloqueo
por expediente. La actualización SQL exige conformidad del mismo docente y la última
versión realmente entregada. Los filtros de consulta aplican Escuela y, para DOCENTE,
la asignación a su identidad. Secretaría no obtiene una validación provisional.

V10 crea validacion_informe con id, revisión/versión/informe/Escuela, responsable de
Comisión, docente, fecha, comentario, nombre/ruta/tamaño/hash del firmado, hash de origen,
firma declarada y huella. Las FK compuestas relacionan versión, revisión e informe de
la misma Escuela. Revisión y versión son únicas: una validación por versión conforme.

El firmado se guarda en un archivo privado distinto, bajo STORAGE_ROOT/informes/{informeId}/,
con UUID nuevo y CREATE_NEW. No se crea otra fila version_informe ni se sobrescribe el
original. Las descargas verifican tamaño y hash; los DTO no exponen rutas físicas,
huellas, hashes o JWT. La validación muestra nombre del firmado y número de versión.

La transacción incluye validación, cambio de estado, historial y outbox. El storage no
comparte transacción distribuida con PostgreSQL: se compensa ante fallos conocidos;
la reconciliación de huérfanos por caída abrupta sigue pendiente. El evento
InformeValidadoPorComision queda guardado, sin publicación o correo implementado.

CU13 no añade llamadas entre servicios ni accesos a bases ajenas. Las rutas de lectura
de Secretaría ofrecen el contrato para que CU09 consulte la validación desde el contexto
de expedientes/constancias mediante REST autorizado, sin acceder a la base de BC03.

## API

| Método | Ruta | Acceso |
|---|---|---|
| GET | /api/evaluacion/comision/validaciones | Comisión; versiones conformes pendientes |
| GET | /api/evaluacion/secretaria/validaciones | Secretaría; informes ya validados |
| GET | /api/evaluacion/{ambito}/expedientes/{id}/validacion | Comisión, Secretaría o docente asignado |
| GET | ruta anterior + /archivo | PDF firmado de una validación existente |
| POST | /api/evaluacion/comision/expedientes/{id}/validacion | Comisión; 201 nuevo / 200 replay |

ambito admite comision, secretaria y docente con su rol correspondiente. Bandejas:
pagina=0, tamanio=20 por defecto, máximo 50. Respuestas/descargas no-store.
GET devuelve validacion opcional, numeroVersion y nombreInforme; para Secretaría
requiere que validacion exista. El docente requiere además estar asignado al informe.

POST multipart: datos JSON y un archivo PDF.
datos = {validacionId: UUID, revisionId: UUID, versionId: UUID, comentario: string opcional,
firmaDeclarada: true, confirmada: true}.
Angular usa FormData; se mantienen 10 MB por archivo y 11 MB por petición. El formato
se comprueba por extensión, cabecera y marcador final; no hay análisis semántico de PDF,
antivirus o validación criptográfica de firma en este caso.

## Trazabilidad

| Requisito / regla | Diseño e implementación | Evidencia esencial |
|---|---|---|
| RF-CU13-01 Validar versión conforme del docente | Fuente versionada, revisión CONFORME y guardia SQL | HTTP sin conformidad/versión anterior 409 |
| RF-CU13-02 Adjuntar informe firmado sin reemplazar el evaluado | ValidacionInforme con archivo independiente | Unitaria hashes origen/firmado y HTTP originales intactos |
| RN-CU13-01 Confirmación y firmas declaradas | Dos confirmaciones y validación backend | Unitaria y HTTP declaración ausente 400 |
| RNF-CU13-01 Acceso por rol/Escuela/etapa | JWT, filtros y lectura posterior de Secretaría | HTTP docente 403, otra Escuela 404, Secretaría antes 404 |
| RNF-CU13-02 Idempotencia y consistencia | Huella, bloqueo, unicidad y TX | HTTP simultáneos 201/200 y conflicto 409; unitaria limpieza por fallo SQL |
| RF-CU13-03 Dejar validación disponible para CU09 | INFORME_VALIDADO y bandeja Secretaría | HTTP cargo y descarga intacta; evento sin publicar |

## Pruebas esenciales

Cinco unitarias nuevas y diez escenarios HTTP, todos correctos. Una sola solicitud
técnica recorrió v1 observada → v2 corregida/remitida/conforme → validación con firmado.
Se comprobaron ámbito, conformidad previa, confirmaciones, versión, replay simultáneo,
cargo, consulta/descarga de Secretaría y conservación del informe y seis requisitos.
El PDF de prueba no demuestra una firma auténtica: se comprueba carga y declaración.

Persistencia: dos versiones académicas, dos revisiones, una validación, una asignación,
diez estados/eventos contando los antecedentes, cero eventos publicados. Java 21 y
Angular de producción compilan; Docker actualizado. Sin regresión completa ni prueba
visual de extremo a extremo. Se respaldaron y retiraron una solicitud, una cuenta
temporal y diez archivos técnicos. Los datos reales no se modificaron.
Evidencia: carpeta 2026-12-13 de este caso.

## Continuación

Siguiente caso: CU09 Emitir constancia por Secretaría, a partir de esta validación y
la conformidad de requisitos de CU06. Después, CU05 permitirá descargar la constancia
al estudiante. Instrucciones de diagramas: docs/diagramas-pendientes.md.


## Continuidad CU09 (13/12/2026)

La emisión posterior ya está implementada en BC02; ver [CU09](../CU09/README.md).
El informe académico conserva INFORME_VALIDADO mientras el expediente administrativo
pasa a CONSTANCIA_EMITIDA. La evidencia anterior de CU13 se conserva como registro histórico.
