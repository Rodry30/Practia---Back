# CU08 — Comunicar observaciones al estudiante

> Actualización posterior: CU04/CU18 ya registra la nueva versión sin reenviar requisitos. Ver [CU04/CU18](../CU04-CU18/README.md). Su remisión Secretaría → Comisión → docente es la siguiente etapa; se conserva aquí el alcance original de CU08.

Implementado el 13/12/2026. Actor principal: Secretaría. Receptor: estudiante titular.
Continúa CU12 Formalizar observaciones y prepara CU04/CU18 Subsanar informe.
TA_2 no se modifica; este detalle y las instrucciones de diagramas se guardan para después.

## Comportamiento implementado

Secretaría consulta las revisiones formalizadas de su Escuela, revisa el texto y PDF,
añade un mensaje administrativo opcional y confirma su comunicación. Al confirmarla,
el estudiante titular puede leer el resumen, las notas y descargar el PDF firmado
declarado desde Practia. Se registra responsable, fecha y formalización comunicada.

La comunicación consiste en **poner la información a disposición del estudiante en
el portal**. No implica que la haya leído, ni correo enviado, ni constancia de recepción
externa. El evento se conserva en outbox; su publicación y el correo siguen pendientes.
La firma continúa declarada por el docente; el sistema no certifica su autenticidad.

Accesos:
- Secretaría: menú/inicio → Comunicar observaciones → Pendientes de comunicar o Comunicadas.
  Rutas /secretaria/observaciones y /secretaria/observaciones/{expedienteId}.
- Estudiante: menú/inicio → Mis observaciones. Rutas /mis-observaciones y
  /mis-observaciones/{expedienteId}. Solo se muestran las comunicadas de su propio trámite.
- El detalle conserva enlaces al expediente original y la descarga del PDF de observaciones.

## Precondiciones y reglas

1. Sesión SECRETARIA con Escuela identificada para comunicar.
2. Informe con revisión observada y formalización CU12, estado OBSERVACIONES_FORMALIZADAS.
3. Formalización esperada igual a la mostrada en pantalla y PDF íntegro/disponible.
4. Confirmación explícita de Secretaría. Mensaje opcional de hasta 2000 caracteres.
5. El estudiante requiere rol ESTUDIANTE, misma Escuela y ser titular del informe.
6. Antes de comunicar se deniegan tanto el detalle como el PDF al estudiante, incluso
   si conoce el identificador del expediente o comparte Escuela con su titular.

El texto académico del docente y la nota de la Comisión se conservan separados del
mensaje de Secretaría. No se adjuntan nuevos archivos, no se reemplazan versiones y
no se cambian documentos originales ni asignación del docente. La subsanación sigue
pendiente: solo deberá requerir una nueva versión del informe, conservando los demás requisitos.

## Flujo principal

1. Secretaría abre su bandeja de pendientes de comunicar.
2. Consulta la formalización, el resumen académico, la nota de la Comisión y el PDF.
3. Añade un mensaje opcional y confirma la comunicación al estudiante.
4. El backend valida rol, Escuela, formalización, estado, confirmación y longitud del mensaje.
5. Verifica el PDF existente mediante tamaño y SHA-256; no escribe archivos.
6. En una transacción local bloquea el expediente, relee la fuente y comprueba idempotencia.
7. Registra comunicación, responsable, fecha y mensaje; cambia el informe a
   OBSERVACIONES_COMUNICADAS y guarda historial y evento en outbox.
8. Secretaría recibe el cargo persistente y la comunicación pasa a su bandeja Comunicadas.
9. El estudiante titular la ve en Mis observaciones y puede descargar exactamente el
   mismo PDF ratificado por la Comisión. Otros estudiantes no acceden a ese detalle/archivo.

## Alternativas

| Situación | Resultado |
|---|---|
| Sin sesión / rol no autorizado | 401 / 403 |
| Falta formalización o Escuela ajena | 404; no se publica la revisión preliminar |
| Estudiante antes de comunicación o expediente ajeno | 404 en detalle y PDF |
| Falta confirmación/identificadores o mensaje excesivo | 400 |
| Formalización distinta o estado no comunicable | 409; actualizar |
| PDF no disponible o integridad inválida | Error controlado; no registrar comunicación |
| Misma clave, actor, formalización y mensaje | 200; recuperar cargo sin duplicar |
| Otros datos sobre comunicación ya registrada | 409; no sustituir el mensaje ni la comunicación |
| Respuesta incierta | Conservar clave y datos para reintentar o actualizar |
| Error SQL | Rollback de comunicación/estado/historial/outbox; sin archivos nuevos |

## Diseño y persistencia

La comunicación de esta revisión se registra en **BC03 Evaluación de Informes**, junto
con la fuente formalizada de CU12. Secretaría es un actor autorizado del contexto;
no se crea un microservicio nuevo por actor. BC04 Notificaciones sigue reservado para
avisos y correo. La disponibilidad del contenido en portal no depende de un correo.

El estado del expediente BC02 permanece DERIVADO_COMISION. El estado académico BC03
pasa OBSERVACIONES_FORMALIZADAS → OBSERVACIONES_COMUNICADAS. El estudiante consulta
ambos ámbitos desde sus secciones. No se sincronizan bases mediante acceso SQL ajeno.
CU08 no añade llamadas entre servicios: los antecedentes están ya dentro de BC03.

ComunicarObservacionesUseCase utiliza ComunicacionObservacionesRepository y
ArchivoInformePort (solo lectura). Las consultas se filtran por Escuela y, para el
estudiante, por estudiante_id del JWT y existencia de comunicación. Listas paginadas:
20 por defecto, máximo 50. Secretaría filtra pendientes/comunicadas; el estudiante
solo ve comunicadas propias. Descargas no-store con comprobación de integridad.

La migración V6 crea comunicacion_observaciones: id, formalizacion_id único,
escuela_id, secretaria_id, comunicada_en, mensaje_secretaria y huella. La FK compuesta
garantiza que formalización y comunicación pertenezcan a la misma Escuela. Se conserva
una comunicación por formalización. El bloqueo por expediente y la restricción única
evitan duplicados; estado, comunicación, historial y outbox se guardan en la misma TX.
La huella normaliza el mensaje sin espacios externos; mensaje nulo se trata como vacío.

Evento: ObservacionesComunicadasAlEstudiante, persistido en outbox sin publicación
implementada. No se afirma que Notificaciones o un proveedor de correo lo hayan recibido.
Los DTO no exponen rutas físicas, huellas, hashes ni tokens. Se mantiene un solo storage
practia_files y se reutiliza el adjunto de revisión; el informe original permanece intacto.

Al implementar nuevas versiones CU04/CU18, ampliar la navegación histórica por versión/
formalización. Actualmente el detalle por expediente elige la última formalización
accesible; los antecedentes implementados tienen una primera versión del informe.

## API

| Método | Ruta | Acceso |
|---|---|---|
| GET | /api/evaluacion/secretaria/observaciones?pendientes=true&pagina=0&tamanio=20 | Secretaría, Escuela propia |
| GET | /api/evaluacion/secretaria/expedientes/{id}/comunicacion | Secretaría, fuente y cargo opcional |
| POST | misma ruta | Secretaría; 201 nuevo / 200 reintento |
| GET | misma ruta + /archivo | Secretaría, PDF formalizado |
| GET | /api/evaluacion/estudiante/observaciones | Estudiante, comunicadas propias |
| GET | /api/evaluacion/estudiante/expedientes/{id}/observaciones | Estudiante titular, solo tras comunicar |
| GET | misma ruta + /archivo | Estudiante titular, mismo requisito |

POST JSON: {comunicacionId: UUID, formalizacionId: UUID,
mensajeSecretaria: string opcional, comunicacionConfirmada: true}.
Identidad del responsable y Escuela proceden del JWT; no se aceptan sustituciones en el cuerpo.

## Trazabilidad

| Requisito / regla | Diseño e implementación | Evidencia esencial |
|---|---|---|
| RF-CU08-01 Comunicar revisión formalizada | Caso de uso + formalización + confirmación | HTTP registro 201 y bandeja Secretaría |
| RF-CU08-02 Consultar texto y PDF en portal | Rutas y bandeja del estudiante | HTTP mensaje visible y PDF idéntico |
| RN-CU08-01 No revelar antes de comunicar | Filtro por comunicación existente | Unitaria + HTTP detalle/PDF 404 antes |
| RNF-CU08-01 Aislar por rol, Escuela y titular | Seguridad JWT y consultas filtradas | HTTP 401/403 y estudiante ajeno 404; unitaria Escuela ajena |
| RN-CU08-02 Conservar originales y mensaje fuente | Lectura de archivo y notas separadas | HTTP ambos PDF intactos; sin escrituras de archivos |
| RNF-CU08-02 Consistencia e idempotencia | TX local, clave, huella, bloqueo, índice único | Unitaria y HTTP replay/conflicto; una comunicación |
| RF-CU08-03 Trazabilidad administrativa | Responsable, fecha, historial y outbox | Persistencia y cargo; no afirmar lectura del estudiante |

## Pruebas esenciales

Cinco unitarias nuevas y ocho escenarios HTTP esenciales, todos correctos. Una sola
solicitud técnica recorrió los antecedentes del proceso. Se verificaron acceso antes
y después de comunicar, aislamiento de otro estudiante de la misma Escuela, roles,
sesión, reintento/conflicto y conservación de los PDF. No se hizo regresión completa
ni prueba visual de extremo a extremo. Java 21 y Angular de producción compilan;
contenedores actualizados.

Persistencia: una versión, revisión, formalización y comunicación; cinco estados y
cinco eventos contando los casos previos; ningún evento publicado. Se respaldaron
y retiraron una solicitud, una cuenta temporal y ocho archivos técnicos. CU08 no crea
PDF adicionales. Evidencia JSON: carpeta 2026-12-13 de este caso.

Próximo caso: CU04/CU18 Subsanar informe, conservando expediente y docente. Las
instrucciones de diagramas se guardan en docs/diagramas-pendientes.md.
