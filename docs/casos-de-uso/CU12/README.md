# CU12 — Formalizar observaciones por la Comisión

> Actualización posterior: CU08 ya comunica las observaciones dentro del portal. Ver [CU08](../CU08/README.md). El correo sigue pendiente y se conserva aquí la evidencia original de CU12.

Implementado el 13/12/2026. Actor: Comisión de Prácticas de la Escuela del expediente.
Continúa CU14/CU15, en la rama observada. Prepara CU08 Comunicar observaciones al estudiante.
No modifica TA_2; este archivo conserva el detalle para incorporarlo después al informe.

## Propósito y alcance

La Comisión revisa las observaciones y el PDF firmado declarado del docente, confirma
que ratifica esa revisión y registra su formalización. Puede añadir una nota administrativa
opcional. Se conserva el texto académico del docente y el PDF recibido; la Comisión
no los reescribe ni los sustituye desde este caso de uso.

La formalización es un registro trazable del sistema sobre una revisión específica.
No exige adjuntar un tercer PDF, generar un oficio ni firmar digitalmente otro documento:
esas reglas no se han definido para el proyecto. Se reutiliza la evidencia de CU14/CU15.
La declaración de firmas del docente se conserva; CU12 no certifica su autenticidad.

El resultado queda listo para continuar con la comunicación de observaciones en CU08.
**No se envía un correo ni se comunica automáticamente al estudiante en esta entrega**.
Tampoco se habilita todavía la subsanación. La publicación de eventos y notificaciones
sigue pendiente. No se afirma que Secretaría ya recibió una notificación.

## Acceso y precondiciones

Comisión → Expedientes derivados → abrir expediente → Docente calificador →
Envío del informe → Revisión del informe → Formalización por la Comisión.

1. Sesión COMISION con Escuela identificada.
2. Expediente derivado a esa Escuela y con informe enviado al docente (CU07/CU10/CU11).
3. Revisión observada registrada por el docente asignado, sobre la versión recibida.
4. Informe en estado OBSERVADO_DOCENTE y revisión con PDF y firma declarada.
5. Archivo de observaciones disponible y coincidente con su tamaño y SHA-256.
6. Confirmación explícita de la Comisión de haber revisado las observaciones y el PDF.

Nota de la Comisión opcional: máximo 2000 caracteres tras quitar espacios externos.
El backend obtiene actor y Escuela del JWT. El cliente envía las referencias esperadas
a revisión y versión para impedir que la pantalla formalice una revisión diferente.

## Flujo principal

1. La Comisión abre el expediente y consulta la revisión del docente.
2. Lee el resumen y puede descargar el PDF con observaciones firmadas de CU14/CU15.
3. Introduce, si corresponde, una nota administrativa y confirma que ratifica la revisión.
4. El sistema verifica rol, Escuela, revisión, versión, docente y estado del informe.
5. Comprueba que el PDF existente pueda leerse y coincida con sus metadatos de integridad.
6. En una transacción local bloquea el expediente y comprueba si ya existe formalización.
7. Guarda referencia a revisión y versión, responsable, fecha, nota y una instantánea
   del resumen del docente y metadatos del PDF. No escribe ni elimina archivos.
8. Cambia informe OBSERVADO_DOCENTE → OBSERVACIONES_FORMALIZADAS; registra historial
   y evento ObservacionesFormalizadas en outbox, dentro de la misma transacción.
9. Presenta un cargo persistente. La pantalla del docente también reconoce el nuevo estado.
10. El flujo puede continuar con CU08 para comunicar las observaciones al estudiante.

## Alternativas y controles

| Situación | Resultado |
|---|---|
| Sin sesión / rol distinto de COMISION | 401 / 403 |
| Comisión de otra Escuela o informe inaccesible | 404 para consulta y registro |
| El docente todavía no registró revisión | 409; completar CU14/CU15 |
| Referencia de revisión/versión diferente | 409; actualizar antes de formalizar |
| Falta confirmación o identificadores | 400 |
| Nota mayor de 2000 caracteres | 400 |
| Estado distinto de OBSERVADO_DOCENTE | 409, salvo reintento idéntico ya confirmado |
| Revisión sin PDF o declaración de firma | 409 |
| PDF ausente, ilegible o con integridad incorrecta | Error controlado; no registrar formalización |
| Misma clave, actor, revisión, versión y nota | 200; devolver el mismo cargo |
| Otra clave, actor o nota sobre una formalización existente | 409; no reemplazar el registro |
| Respuesta incierta | La interfaz conserva clave y datos para reintentar, o permite actualizar |
| Fallo de persistencia | Rollback local; no cambia parcialmente el estado ni se crean archivos |

La nota administrativa no modifica el texto original del docente. El cargo muestra
la nota separada y conserva el nombre del PDF ratificado. La revisión y los adjuntos
siguen disponibles mediante las rutas autorizadas existentes.

## Arquitectura y datos

La formalización de la revisión académica pertenece a **BC03 Evaluación de Informes**,
donde ya están la asignación, versión y revisión del docente. Se conservan los cinco
contextos del proyecto. CU12 no consulta otras bases ni necesita nuevas llamadas REST
a BC02: utiliza los antecedentes que CU11 y CU14 ya incorporaron a Evaluación.

El expediente BC02 permanece DERIVADO_COMISION. OBSERVACIONES_FORMALIZADAS es un
estado del informe BC03; no significa que el estudiante ya fue notificado o que
Secretaría haya registrado la comunicación. CU08 debe coordinar esa etapa posterior.

FormalizarObservacionesUseCase usa EnvioInformeRepository para validar ámbito,
RevisionInformeRepository para la fuente, ArchivoInformePort para verificar el PDF
y FormalizacionObservacionesRepository para guardar el registro. El puerto de archivos
solo se lee en CU12. No se añaden servicios, volúmenes, proveedores o firmas automáticas.

La migración V5 crea formalizacion_observaciones, con id, revision_id único, version_id,
informe_id, escuela_id, comision_id, formalizada_en, observacion_comision,
observaciones_docente, nombre_pdf, tamanio, sha256 y huella. Las FK compuestas aseguran
que revisión, versión, informe y Escuela correspondan entre sí, siempre dentro de BC03.
Se conserva una formalización por revisión para permitir futuras versiones de subsanación.

La instantánea identifica exactamente el texto y archivo ratificados. No es una copia
física adicional del PDF. Las rutas físicas, huella, SHA-256 y JWT no se exponen en el cargo.
El informe original del estudiante y el PDF de observaciones del docente permanecen intactos.
RQ-03 sigue siendo el primer entregable; REF-01 continúa como estructura de consulta.

La transacción PostgreSQL incluye actualización condicionada del estado, formalización,
historial y outbox. El bloqueo por expediente y la restricción de revisión única impiden
duplicados; se relee después de adquirir el bloqueo. La verificación del PDF ocurre antes
de la transacción y los archivos fuente son inmutables desde los casos implementados.
El evento queda pendiente de publicación; no hay transacción distribuida ni entrega
efectiva de notificaciones en CU12.

## API

| Método | Ruta | Resultado |
|---|---|---|
| GET | /api/evaluacion/comision/expedientes/{expedienteId}/formalizacion | 200 con formalizacion opcional; solo Comisión de la Escuela |
| POST | misma ruta | 201 nueva formalización / 200 reintento idéntico |

POST application/json:
{formalizacionId: UUID, revisionId: UUID, versionId: UUID,
 observacionComision: string opcional, revisionConfirmada: true}.

Una nota omitida o nula se normaliza a cadena vacía; se quitan espacios externos.
Las respuestas usan no-store. El comando no admite reemplazar docente, Escuela,
texto académico ni archivo. Las descargas siguen usando las rutas de CU11/CU14.

## Trazabilidad para documentar después

| Requisito / regla | Diseño | Implementación | Evidencia esencial |
|---|---|---|---|
| RF-CU12-01 Ratificar la revisión observada | Formalización vinculada a revisión y versión | FormalizarObservacionesUseCase + controlador | HTTP sin revisión 409 y formalización 201 |
| RF-CU12-02 Conservar responsable, fecha y nota | Registro e instantánea inmutables | FormalizacionObservaciones + V5 | HTTP cargo, consulta y persistencia |
| RN-CU12-01 Preservar texto y PDF del docente | Fuente inmutable, nota separada, lectura de archivo | Puertos de revisión y archivo | Unitaria instantánea y hash; HTTP ambos PDF intactos |
| RN-CU12-02 Confirmación explícita de Comisión | revisionConfirmada requerida | Validación backend y formulario | Unitaria y HTTP confirmación falsa 400 |
| RNF-CU12-01 Autorización por rol y Escuela | JWT + consulta filtrada | SecurityConfig existente + controlador/repositorio | HTTP 401/403/404 y unitaria Escuela ajena |
| RNF-CU12-02 Evitar duplicados y sustitución | Clave, huella, bloqueo, índice único | Use case + repositorio | HTTP replay 200 y nota distinta 409 |
| RF-CU12-03 Continuar con comunicación en CU08 | OBSERVACIONES_FORMALIZADAS + outbox | TX local e historial | Persistencia: un registro, estado correcto y evento sin publicar |

## Pruebas esenciales y evidencia

Se ejecutaron **5 unitarias nuevas** y **10 comprobaciones HTTP esenciales**, todas
correctas, con una sola solicitud técnica recorriendo los antecedentes del proceso.
No se ejecutó regresión completa ni una prueba visual de extremo a extremo en navegador.

Unitarias: registro con fuente y responsable, exigencia de confirmación/revisión,
aislamiento de Escuela, reintento/conflicto e integridad inválida del PDF.
HTTP: ausencia de revisión, sesión y rol, confirmación, registro, replay, conflicto,
Comisión ajena, conservación de archivos y consulta persistente con estado actualizado.

Persistencia comprobada: una versión del estudiante, una revisión, una formalización,
cuatro estados en historial y cuatro eventos contando CU10/CU11/CU14; cero publicados.
El expediente BC02 sigue DERIVADO_COMISION. Los dos PDF se descargan con los mismos bytes.
Java 21 y Angular de producción compilan correctamente; contenedores actualizados.
Se respaldaron y retiraron la solicitud, una cuenta temporal de Comisión y ocho archivos
de prueba. CU12 no añadió otro archivo. No se modificaron expedientes reales.
Evidencia JSON: subcarpeta 2026-12-13 de este caso.

## Siguiente paso

Implementar **CU08 Comunicar observaciones**: Secretaría debe consultar la formalización
autorizada, comunicarla al estudiante y permitir después la subsanación CU04/CU18.
Conservar el docente, el expediente inicial y las versiones de informe anteriores.
No dar por implementados envío de notificaciones, subsanación o conformidad CU16.
Instrucciones de diagramas: docs/diagramas-pendientes.md, sección CU12.
