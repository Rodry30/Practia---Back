# Diagramas pendientes para el informe

Registro de incrementos implementados. Priorizar el software; crear las figuras y
actualizar TA_2 posteriormente, cuando se solicite. Añadir una sección por incremento.
Los diagramas deben reflejar el código probado y distinguir las operaciones pendientes.

## CU06 — Secretaría revisa requisitos (13/12/2026)

Referencia de implementación: docs/casos-de-uso/CU06/README.md y expedientes-service.
Evidencias: 14 unitarias nuevas, 36 HTTP, tres expedientes con persistencia comprobada
y siete comprobaciones de interfaz. Se retiraron las solicitudes técnicas con respaldo.

### Caso de uso

Mantener CU06 Revisar requisitos del expediente y el actor Secretaría de Escuela.
Precondiciones: usuario autenticado, misma Escuela y expediente PRESENTADO recibido
por CU02/CU17. Mostrar consulta de bandeja, originales y revisión por documento como
pasos de CU06. No usar «include» entre CU02 y CU06: son objetivos de actores distintos.
CU07 Derivar y CU08 Comunicar siguen siendo casos separados pendientes.

### Secuencia

Líneas: Secretaría, Bandeja/Revision Angular, Gateway, SecretariaExpedientesController,
RevisarRequisitosUseCase, repositorios JDBC y PostgreSQL; volumen privado para descarga.
Mostrar JWT, autorización SECRETARIA y Escuela del token, selección de expediente,
descarga autorizada, seis decisiones y motivos. Al finalizar: POST con revisionId,
versionEsperada e items; BEGIN, SELECT del expediente FOR UPDATE, validación de estado
y pertenencia, búsqueda de revisión anterior, resultado calculado, guardado de revisión,
items, estado, versión, historial y outbox; COMMIT y respuesta 201.
Alternativas: mismo id/actor/contenido → 200 sin nuevas escrituras; revisión distinta
o versión obsoleta → 409; documento ajeno/incompleto → 400; otra Escuela → 404;
sin JWT → 401; rol incorrecto → 403; error SQL → rollback. No dibujar notificación
entregada: el evento solo queda persistido, sin publicador ni consumidor implementados.

### Clases y estados

Añadir RevisionAdministrativa y su Item, relacionados con SolicitudConstancia/Expediente
y Documento. Una revisión inicial final por expediente; un item por documento recibido.
Mostrar id, secretariaId, resultado, fecha, huella y decisiones/motivos; método crear
y estadoDestino. Incluir RevisionAdministrativaRepository, JdbcRevisionAdministrativaRepository,
RevisarRequisitosUseCase, ContextoSecretaria y el controlador. Mantener los contratos
SolicitudRepository y ArchivoSolicitudPort para recuperar originales sin exponer rutas.
Transiciones: PRESENTADO → REQUISITOS_CONFORMES si todos conformes;
PRESENTADO → RECHAZADO si al menos uno no conforme y con motivo.
Ambas registran actor/fecha e incrementan versión. No dibujar reapertura, borrado,
reasignación docente ni aprobación académica en CU06.

### Vistas compartidas y trazabilidad

Conservar los cinco contextos DDD, el C4 nivel 2, los contenedores y un solo storage:
CU06 utiliza BC-02 y los originales de CU02, sin nuevos servicios. En la vista de
componentes, añadir bandeja, revisión, repositorio y descarga detrás del Gateway.
No cambiar BC-03: sus observaciones y versiones académicas son independientes.
Trazar RF-03.2 (revisión administrativa), RF-04.2 (originales autorizados),
RNF-SEG-03 (Escuela/rol) y RNF-TRA-01 (responsable, fecha e historial) a pruebas.
Para el informe, crear ficha CU06 y tabla de trazabilidad; no afirmar CU07/CU08 completos.

### Estilo que se debe conservar

Usar las imágenes existentes de ARCHIVOS PRACTIA como referencia: fondo blanco,
Arial en figuras, contornos finos, cajas claras; azul para estudiante/portal,
verde azulado para Secretaría y BC-02, violeta para Comisión/BC-03,
ámbar para apoyos y rosado para IA. Guardar PNG, SVG y fuente draw.io editable.
No renumerar CU00–CU22. La numeración de figuras/tablas se asignará al editar el
informe según su estado de ese momento; no asumir que el documento permanece igual.

## CU07 — Derivar expediente a la Comisión (13/12/2026)

Estado: implementado. Referencia: docs/casos-de-uso/CU07/README.md. Evidencias:
16 unitarias nuevas, 38 comprobaciones HTTP CU07, 36 de regresión CU06 y seis de interfaz.
No crear figuras ni modificar TA_2 automáticamente; incorporar esta sección cuando
se retome el informe. Conservar el estilo y los identificadores del registro anterior.

### Caso de uso y alcance

Mantener CU07 Derivar expediente a la Comisión, actor principal Secretaría y actor
destinatario Comisión de Prácticas. Precondición: CU06 finalizado con todos los requisitos
conformes y misma Escuela. Expresar la consulta de los derivados por Comisión como
recepción complementaria de este incremento. No declarar CU10 (asignación de docente),
CU11 (derivación del informe) ni una notificación entregada como implementados.
CU06 y CU07 son pasos consecutivos; no forzar una relación «include» entre ambos.

### Secuencia

Mostrar Secretaría → Portal Angular → Gateway → SecretariaExpedientesController →
DerivarExpedienteUseCase → repositorios JDBC → PostgreSQL. POST con derivacionId,
versionEsperada y observacion. Autorización SECRETARIA y Escuela del JWT; BEGIN y
SELECT expediente FOR UPDATE; cargar originales/revisión conforme completa; buscar
derivación anterior. En éxito: insertar derivación ligada a esa revisión y Escuela,
REQUISITOS_CONFORMES → DERIVADO_COMISION, versión +1, historial y outbox; COMMIT y 201.
Alternativas: reintento idéntico → 200 sin escribir; otro contenido/id/actor, versión
obsoleta o estado inválido → 409; ajeno/inexistente → 404; rol → 403; sesión → 401;
error SQL → rollback íntegro. No dibujar envío por RabbitMQ como ya entregado.

Como segunda secuencia breve, Comisión → portal → ComisionExpedientesController →
ConsultarExpedientesComisionUseCase → repositorios de BC-02. La consulta exige
derivación confirmada y misma Escuela; la descarga abre el original por ArchivoSolicitudPort.
No se copian archivos ni se comparte la base de datos con BC-03.

### Clases y estados

Añadir DerivacionComision: id, expedienteId, revisionAdministrativaId, escuelaId,
secretariaId, observacion, creadoEn y huella. Un Expediente tiene 0..1 derivaciones
iniciales y cada derivación referencia exactamente su revisión administrativa conforme.
Incluir DerivacionComisionRepository/JdbcDerivacionComisionRepository,
DerivarExpedienteUseCase, ConsultarExpedientesComisionUseCase, ContextoComision,
ComisionExpedientesController y el DTO sin rutas privadas ni huella.
Conservar SolicitudConstancia/Expediente, revisión administrativa, historial y outbox.
Mostrar la transición REQUISITOS_CONFORMES → DERIVADO_COMISION y las prohibiciones
desde PRESENTADO y RECHAZADO. No dibujar asignación docente ni revisión académica.

### Vistas compartidas, trazabilidad y estilo

Cinco contextos y C4 nivel 2 sin nuevos contenedores: todo el incremento reside en
BC-02 y el portal existente. En componentes, añadir formulario de derivación, consulta
de Comisión, puertos y adaptador JDBC; los originales continúan en el mismo storage.
BC-03 mantiene la evaluación académica para los siguientes incrementos.
Trazar RF-03.3 (derivar conforme a la Comisión), RF-04.2 (originales autorizados),
RNF-SEG-03 (rol/Escuela) y RNF-TRA-01 (responsable, fecha, revisión y estado) a las pruebas.
Usar verde azulado para BC-02/Secretaría y violeta para el actor Comisión. Guardar
fuentes draw.io y exportaciones PNG/SVG cuando se produzcan las imágenes. Ajustar
numeración de figuras/tablas al documento vigente entonces; conservar CU00–CU22.

## CU10 — Asignar docente calificador (13/12/2026)

Implementado en BC-03 Evaluación, apoyado por BC-02 Expedientes y BC-01 Identidad.
Referencia: docs/casos-de-uso/CU10/README.md. Evidencia: 17 unitarias nuevas,
81 unitarias totales correctas, 34 comprobaciones HTTP y seis de interfaz.
Mantener esta sección como instrucciones; no editar TA_2 ni generar imágenes aún.

### Caso de uso

Mantener CU10 Asignar docente calificador, actor Comisión de Prácticas. Precondiciones:
expediente derivado por CU07 a su Escuela y docente activo de esa misma Escuela.
Describir búsqueda paginada y selección como pasos de CU10. Poscondición: asignación
inicial única, con responsable y fecha. CU11 (envío del informe), revisión docente,
chat e IA no forman parte de este incremento. No dibujar una notificación entregada.

### Secuencia e integración entre contextos

Mostrar Comisión → Angular → Gateway → Identidad para buscar docentes activos.
La confirmación envía asignacionId, docenteId y versionExpedienteEsperada a
AsignacionCalificadorController de Evaluación → AsignarCalificadorUseCase.
Por HttpElegibilidadAsignacionAdapter: consultar detalle derivado en Expedientes
y docente disponible en Identidad, delegando el JWT del usuario; traducir los DTO
a registros del puerto. No dibujar SQL contra las bases de otros contextos.
Después de las verificaciones remotas: BEGIN local en evaluacion_db, bloqueo por
expediente/Escuela, relectura de asignación, insertar cabecera de informe DOCENTE_ASIGNADO,
asignación, historial y outbox DocenteCalificadorAsignado, COMMIT y 201.
Alternativas: mismo envío → 200 sin duplicar; distinto id/docente/actor o versión
obsoleta → 409; inactivo/ajeno/no derivado → 404/409 según contrato; otro rol → 403;
sesión inválida → 401; dependencia no disponible → 503 sin crear datos; fallo SQL → rollback.
Las comprobaciones REST preceden la transacción local: no representar atomicidad distribuida.

### Clases, modelo y estados

Añadir AsignacionCalificador con id, informeId, expedienteId, estudianteId, escuelaId,
docenteId, docenteNombre histórico, comisionId, derivacionId, versionExpediente,
fecha y huella. Una asignación inicial y una cabecera Informe por expediente.
Incluir AsignacionCalificadorRepository/JdbcAsignacionCalificadorRepository,
ElegibilidadAsignacionPort, HttpElegibilidadAsignacionAdapter y AsignarCalificadorUseCase.
El DTO público omite huella. BC-01 aporta una proyección de docentes activos, sin
contraseñas ni correo. Las referencias entre contextos son identificadores.
El Informe inicia DOCENTE_ASIGNADO, sin VersionInforme ni archivo: CU11 los incorporará.
El expediente de BC-02 conserva DERIVADO_COMISION; no confundir sus estados con los
del informe de BC-03. No dibujar una reasignación ni un cambio automático tras inactivar docente.

### Vistas compartidas y trazabilidad

C4 nivel 2: conservar contenedores y storage; añadir/precisar REST BC-03 → BC-02
(expediente derivado) y BC-03 → BC-01 (docente elegible), y acceso del portal al
directorio a través del Gateway. En componentes, añadir selector/búsqueda Angular,
caso de uso, puertos y adaptadores. En mapa DDD: contratos publicados de Identidad
y Expedientes consumidos/traducidos por Evaluación; no una base compartida.
Trazar RF-06.1 (asignación inicial), RNF-SEG-03 (rol/Escuela), RNF-TRA-01
(responsable/fecha/derivación) y RNF-MAN-01 (puerto de integración) a las pruebas.
Conservar la paleta, tipografía y fuentes draw.io del registro anterior. Mantener CU00–CU22;
la numeración de figuras se resolverá al editar el documento vigente posteriormente.


## CU11 — Derivar informe al docente asignado (13/12/2026)

Confirmación del negocio: RQ-03 es el primer entregable del informe de prácticas,
no la estructura. La estructura es REF-01, material de consulta en Requisitos y formatos,
sin obligación de adjuntarla. Corregir esa etiqueta en cualquier diagrama previo que
la presente como documento entregado. Los restantes cinco adjuntos no cambian.
El docente adjuntará otro PDF con observaciones firmadas al registrar la revisión
(CU14/CU15); conservar el original. Esa funcionalidad aún no está implementada.

Mantener paleta, tipografía Arial, contenedores y estilo de los diagramas existentes
en ARCHIVOS PRACTIA. Conservar numeración CU00–CU22. Guardar editable .drawio y PNG/SVG
cuando se elaboren; no crear una batería de UML por cada caso si puede actualizarse
el modelo general. Vincular RF-CU11-01/02 y RN/RNF de docs/casos-de-uso/CU11/README.md.

- Casos de uso: CU11, Comisión como actor iniciador, docente asignado como receptor;
  precondición CU10 completado. Evitar «include CU10» por una mera precedencia temporal.
  Añadir la recepción/descarga en el alcance de entrega sin marcar CU14/CU15 como completos.
- Secuencia CU11: Comisión → Angular → Gateway → EnvioInformeController →
  EnviarInformeUseCase → repositorio asignación; consultar fuente BC02 por REST con JWT,
  verificar Escuela/derivación/versión y seleccionar RQ-03; descargar con límite 10 MB;
  comprobar tamaño/hash; iniciar TX local, bloqueo/relectura, copiar PDF al área BC03,
  insertar versión 1/envío/historial/outbox, cambiar estado y confirmar; devolver cargo.
  Docente → bandeja filtrada → descarga autenticada. Fragmentos alt: sin asignación,
  documento distinto, integridad inválida, error de origen, reintento idéntico/409 y
  fallo SQL con retirada de copia. Separar HTTP previo de la TX; no dibujar TX distribuida.
- Clases: EnvioInforme relacionado con AsignacionCalificador, Informe y VersionInforme;
  una entrega inicial por informe, una versión referenciada. Agregar EnviarInformeUseCase,
  InformeOrigenPort/HttpInformeOrigenAdapter, ArchivoInformePort/ArchivoInformeLocalAdapter,
  EnvioInformeRepository/JdbcEnvioInformeRepository y controladores Comisión/Docente.
  Mostrar documentoOrigenId como referencia entre contextos, nunca FK a la base BC02.
- Componentes/C4 nivel 2: BC03 consulta BC02 vía REST autorizada para obtener metadatos y
  el PDF; escribe su propia base y su área privada de archivos. Mantener UN storage físico
  practia_files con subáreas de propiedad de cada servicio; ambas copias conservan el mismo
  contenido inicial. No añadir S3 ni montar la subárea BC02 en Evaluación.
- Mapa DDD: conservar los cinco contextos; BC02 suministra el documento de origen y
  BC03 lo adapta mediante su puerto. No hay nueva relación directa con la BD ajena.
- Estados: expediente BC02 permanece DERIVADO_COMISION; informe BC03 pasa
  DOCENTE_ASIGNADO → PENDIENTE_REVISION. No llamar esto conformidad académica.
- Evento InformeDerivadoAlDocente queda en outbox; representar cualquier publicación
  hacia Notificaciones como pendiente, sin afirmar envío efectivo ni agregar sexto contexto.
- Despliegue: los servicios conservan Docker y PostgreSQL separados lógicamente; sin
  cambios de proveedor. La copia se sirve solo por API autenticada; no URL pública.
- Trazabilidad/pruebas: referenciar 5 unitarias y 12 comprobaciones HTTP correctas del
  13/12/2026; una versión y un envío, sin duplicados; PDF idéntico y aislamiento de docente.
  No afirmar regresión completa, notificaciones entregadas ni firma validada automáticamente.


## CU14 — Revisar informe con PDF de observaciones firmadas (13/12/2026)

Estado: implementado CU14 junto con la capacidad de registrar observaciones de CU15,
por solicitud expresa del responsable. Mantener ambos identificadores en el catálogo.
La rama conforme CU16 sigue pendiente. Esta sección actualiza los pendientes descritos
en CU11: ya existe registro y descarga del PDF de observaciones por docente y Comisión.

Mantener el estilo de los diagramas en ARCHIVOS PRACTIA: paleta, Arial, formas, bordes y
alineación. Preferir actualizar modelos generales. Cuando se dibuje, conservar .drawio
y exportar PNG/SVG; no cambiar la numeración CU00–CU22 ni crear un sexto contexto.
Trazabilidad: docs/casos-de-uso/CU14/README.md y evidencia del 13/12/2026.

- Casos de uso: docente inicia CU14 sobre informe recibido en CU11. El registro observado
  CU15 usa resumen y PDF firmado declarado. Comisión es receptora para CU12. No añadir
  un include incondicional a CU15: una revisión puede seguir posteriormente la rama
  conforme CU16. La entrega actual cubre el flujo observado y no implementa CU16.
- Secuencia CU14/CU15: Docente → Angular → Gateway → RevisionInformeController →
  RevisarInformeUseCase; consultar EnvioInformeRepository por informe+docente+Escuela;
  descargar original por ruta existente; POST multipart con versión, resumen, declaración
  y PDF; validar versión/estado/archivo; calcular hash y huella; TX local con bloqueo por
  expediente y relectura; escribir adjunto nuevo en almacenamiento privado; insertar
  revision, actualizar informe a OBSERVADO_DOCENTE, historial y outbox; commit y cargo.
  Comisión consulta y descarga evidencia, sin editar. Fragmentos alt: 401/403/404,
  falta de PDF/declaración, versión incorrecta, replay 200, conflicto 409 y fallo SQL
  con eliminación solo del archivo nuevo. No dibujar certificado o firma generada por IA.
- Clases: Informe 1..* VersionInforme; VersionInforme 0..1 Revision por esta regla de
  revisión; Revision conserva docenteId, resultado OBSERVADO, observaciones, fecha,
  nombre/ruta/tamaño/hash del PDF, firmaDeclarada y huella. El PDF es un adjunto de
  Revision, NO otra VersionInforme. Conservar relaciones locales y referencia al expediente.
  Agregar RevisarInformeUseCase, RevisionInformeRepository/JdbcRevisionInformeRepository,
  RevisionInformeController; reutilizar EnvioInformeRepository y ArchivoInformePort.
- Estados: informe PENDIENTE_REVISION → OBSERVADO_DOCENTE. Mantener expediente BC02
  DERIVADO_COMISION. OBSERVADO_DOCENTE no significa formalizado por Comisión ni comunicado
  al estudiante. Mostrar CU12 y futura subsanación como pasos siguientes pendientes.
- C4/componentes: Angular docente y Comisión → Gateway → BC03 Evaluación; BC03 escribe
  su PostgreSQL y un adjunto nuevo en la subárea informes del mismo practia_files.
  Conservar el original en BC02 y su copia inicial BC03. No nuevo servicio de firmas,
  volumen, proveedor de almacenamiento ni consulta directa a otras bases.
- Contextos DDD: cinco contextos sin cambios. Revisar y registrar observaciones son de
  Evaluación. Formalizar/coordinar el trámite sigue su flujo de Comisión; no confundir
  roles de usuario con nuevos bounded contexts.
- Evento InformeObservadoPorDocente: guardado en outbox local. Publicación y entrega de
  notificaciones pendientes; no dibujar comunicación efectiva al estudiante en CU14.
- Despliegue: actualizar Evaluación y portal Docker; migración BC03 V4 y multipart
  10 MB/PDF, 11 MB/petición. Descargas por API autorizada, sin URL pública de storage.
- Seguridad de firmas: firmaDeclarada representa declaración del docente autenticado.
  No afirmar validación criptográfica, certificación ni firma automática del sistema.
- Pruebas/trazabilidad: 5 unitarias y 10 HTTP esenciales correctas, original intacto,
  una revisión sobre una versión, adjunto separado y docente ajeno denegado. No afirmar
  regresión completa, revisión visual de extremo a extremo o autenticidad de la firma.


## CU12 — Formalizar observaciones por la Comisión (13/12/2026)

Estado: implementado. Actualiza el pendiente de formalización mencionado en CU14.
Mantener estilo de ARCHIVOS PRACTIA: paleta, Arial, contenedores, bordes y alineación.
Conservar fuentes .drawio y exportaciones PNG/SVG cuando se dibuje, sin modificar TA_2
ahora. No renumerar CU00–CU22 ni crear contextos por actor. Detalle y trazabilidad:
docs/casos-de-uso/CU12/README.md, con evidencia del 13/12/2026.

- Casos de uso: Comisión inicia CU12 sobre revisión observada CU14/CU15; confirma
  ratificación y puede añadir nota administrativa. CU08 comunicar observaciones por
  Secretaría es el siguiente paso, todavía pendiente. Una precedencia temporal no
  requiere dibujar include. No presentar CU12 como firma digital o emisión de otro PDF.
- Secuencia: Comisión → Angular → Gateway → FormalizacionObservacionesController →
  FormalizarObservacionesUseCase; buscar informe por expediente+Escuela, revisión de la
  versión y docente asignado; validar confirmación/estado; leer el PDF existente y
  comprobar tamaño/hash; TX local, bloqueo por expediente y relectura; guardar registro
  con instantánea de texto/metadatos, cambiar estado, historial y outbox; commit y cargo.
  No hay escritura de archivos ni llamadas a BC02 en CU12. Alternativas: sin revisión,
  otra Escuela/rol, sin confirmación, hash inválido, replay 200 y conflicto 409.
- Clases: FormalizacionObservaciones se vincula 0..1 por Revision (una formalización
  por revisión), y referencia VersionInforme, Informe y Escuela; conservar responsable,
  fecha, nota administrativa, instantánea del resumen y metadatos/hash del PDF ratificado.
  No dibujar otro archivo de versión ni alterar Revision. Agregar FormalizarObservacionesUseCase,
  FormalizacionObservacionesRepository/JdbcFormalizacionObservacionesRepository y controlador;
  reutilizar repositorios de envío/revisión y ArchivoInformePort (solo lectura).
- Estados: informe BC03 OBSERVADO_DOCENTE → OBSERVACIONES_FORMALIZADAS. Expediente BC02
  permanece DERIVADO_COMISION. Formalizado no equivale a comunicado al estudiante ni a
  subsanación habilitada. Mostrar CU08 y CU04/CU18 como continuación pendiente.
- C4/componentes/DDD: conservar los cinco contextos y el único storage practia_files.
  CU12 se resuelve dentro de BC03 y su PostgreSQL; el storage se lee para verificar el
  PDF existente. No añadir otro microservicio de Comisión, copia de PDF, volumen o firma.
  La relación REST BC03→BC02 de CU11 permanece en la arquitectura general, pero no es
  una llamada realizada al formalizar. Sin consultas directas a bases ajenas.
- Eventos: ObservacionesFormalizadas guardado en outbox de BC03; publicación y consumo
  para comunicación/notificaciones siguen pendientes. No dibujar correo enviado ni
  recepción automática por Secretaría/estudiante como comportamiento ya implementado.
- Despliegue: migración BC03 V5 y actualización Docker de Evaluación y portal; sin
  nuevos proveedores, puertos públicos o cambios de propiedad de archivos.
- Evidencia: 5 unitarias y 10 HTTP esenciales correctas; una versión, revisión y
  formalización; ambos PDF intactos; actor, fecha y nota conservados; cero eventos publicados.
  No afirmar prueba visual de extremo a extremo, regresión completa o firma certificada.


## CU08 — Comunicar observaciones al estudiante (13/12/2026)

Implementado; actualiza el pendiente señalado en CU12. Mantener estilo de ARCHIVOS
PRACTIA (paleta, Arial, formas, alineación). Guardar .drawio y PNG/SVG cuando se dibuje.
No modificar TA_2 ahora. Conservar CU00–CU22 y los cinco contextos. Referencia:
docs/casos-de-uso/CU08/README.md y evidencia del 13/12/2026.

- Casos de uso: Secretaría inicia CU08 sobre CU12 formalizado. Estudiante titular
  recibe disponibilidad en portal y consulta/descarga. CU04/CU18 será la continuación;
  no marcar subsanación como implementada ni exigir de nuevo los otros documentos.
- Secuencia: Secretaría → Angular → Gateway → ComunicacionObservacionesController →
  ComunicarObservacionesUseCase; fuente filtrada por Escuela y formalización existente;
  confirmar comunicación y verificar PDF; TX con bloqueo/relectura; comunicación,
  estado, historial y outbox; cargo. Estudiante → lista propia → detalle/PDF, solo si
  comunicación existe. Alternativas: sin sesión/rol, Escuela o titular ajenos, antes
  de comunicar, confirmación ausente, PDF no íntegro, replay 200 y conflicto 409.
- Clases: ComunicacionObservaciones 0..1 por FormalizacionObservaciones; responsable
  secretariaId, fecha, mensaje y huella. Conservar referencia de formalización y Escuela.
  Agregar ComunicarObservacionesUseCase y repositorio/adapter JDBC; reutilizar ArchivoInformePort
  solo para lectura. No crear otra VersionInforme ni duplicar los PDF.
- Estados: informe BC03 OBSERVACIONES_FORMALIZADAS → OBSERVACIONES_COMUNICADAS;
  expediente BC02 permanece DERIVADO_COMISION. Comunicado significa disponible en
  Practia, no lectura confirmada por el estudiante ni correo entregado.
- C4/componentes/DDD: Angular Secretaría/Estudiante → Gateway → BC03 para esta revisión.
  BC03 conserva su propia base y consulta su área de archivos; no nuevas llamadas REST
  entre contextos en CU08. Mantener BC04 para notificaciones y el único practia_files.
  No crear servicios por rol, replicar bases o agregar un segundo storage.
- Evento ObservacionesComunicadasAlEstudiante queda en outbox. Publicación, correo
  y consumo de Notificaciones pendientes: no dibujar una entrega externa efectiva.
- Despliegue: BC03 V6 y portal Docker actualizados. Las rutas estudiante requieren
  ESTUDIANTE, Escuela y titularidad; detalle y archivo denegados antes de comunicar.
- Evidencia: 5 unitarias + 8 escenarios HTTP correctos; una comunicación, originales
  intactos, estudiante ajeno denegado. No afirmar pruebas visuales extensas, firma
  certificada, lectura del estudiante ni regresión completa.


## CU04/CU18 — Subsanar solo el informe y conservar expediente/docente (13/12/2026)

Implementado. Mantener paleta, Arial, formas y alineación de ARCHIVOS PRACTIA; conservar
.drawio editable y PNG/SVG cuando se dibuje. No modificar TA_2 ahora. Mantener CU00–CU22.
Detalle y evidencia: docs/casos-de-uso/CU04-CU18/README.md y carpeta 2026-12-13.

- Casos de uso: estudiante inicia CU04 e incluye CU18 adjuntar nueva versión, con
  observaciones ya comunicadas CU08. No incluir otra vez CU17 expediente completo,
  CU02 nueva solicitud o CU10 nueva asignación. El BPMN indica envío del corregido a
  Secretaría, luego Comisión y mismo docente; no dibujar entrega automática directa.
- Secuencia: Estudiante → Angular Mis observaciones → Gateway → SubsanacionInformeController
  → SubsanarInformeUseCase; titular/School, comunicación y versión esperadas; validar
  declaración y un PDF; calcular hash/huella; TX local, bloqueo y relectura; siguiente
  número, archivo UUID nuevo, versión y subsanación, estado, historial y outbox; commit
  y cargo. Secretaría consulta versiones y descarga. Alternativas: sin observaciones
  comunicadas, estudiante ajeno, varios PDF, replay/simultáneos, conflicto y fallo SQL
  con retirada solo del archivo nuevo. No dibujar notificación publicada.
- Clases: Informe 1..* VersionInforme; SubsanacionInforme vincula comunicación,
  versión observada y nueva versión del mismo informe, con docente/estudiante,
  fecha, comentario y huella. Comunicación 0..1 Subsanacion. La asignación inicial
  se conserva. Los PDF con observaciones siguen siendo adjuntos de Revision, no
  versiones del estudiante. Agregar repositorio/use case/controlador de subsanación;
  reutilizar comunicación y ArchivoInformePort.
- Estados: BC03 OBSERVACIONES_COMUNICADAS → SUBSANACION_PRESENTADA. BC02 permanece
  DERIVADO_COMISION. La nueva versión espera remisión de Secretaría/Comisión; el docente
  mantiene la versión previamente entregada hasta la siguiente etapa, todavía pendiente.
- C4/componentes/DDD: mantener cinco contextos, BC03 posee versiones/subsanación y
  BC02 conserva documentos iniciales. No hay consultas a bases ajenas ni llamadas
  nuevas entre servicios en CU04. Un solo practia_files, archivo nuevo en subárea
  informes; sin sobrescribir original ni PDF de observaciones.
- Despliegue/seguridad: migración BC03 V7 y portal Docker. Nuevas rutas solo para
  estudiante titular y Secretaría de su Escuela. No acceso anticipado a la nueva versión
  por Comisión/docente. Descargas autenticadas y verificadas, sin URL pública.
- Evento InformeSubsanadoPresentado queda en outbox. Publicación/correo pendientes.
  La presentación no implica revisión aprobada, nueva asignación ni constancia emitida.
- Evidencia: 5 unitarias y 9 HTTP esenciales correctos; dos versiones, una subsanación,
  una asignación; seis documentos iniciales intactos; simultáneos 201/200; estudiante
  ajeno denegado. No afirmar regresión completa o verificación visual extensa.
- Próxima actualización: representar remisiones Secretaría → Comisión → docente como
  acciones separadas sobre la versión corregida, con historial de entregas y la misma
  asignación. Todavía no están implementadas en esta entrega CU04/CU18.


## CU07/CU11 — Remisiones de versiones corregidas (13/12/2026)

Implementado el pendiente de CU04/CU18. Mantener los identificadores CU00–CU22,
cinco contextos y estilo de ARCHIVOS PRACTIA (Arial, paleta, formas y alineación).
Guardar .drawio y PNG/SVG cuando se dibuje. TA_2 no se modifica ahora. Detalle:
docs/casos-de-uso/CU07-CU11-remisiones/README.md y evidencia del 13/12/2026.

- Casos de uso: extender CU07 Secretaría → Comisión y CU11 Comisión → mismo docente
  para la corrección de CU04/CU18. No volver a CU10 ni exigir otro expediente. Representar
  las dos confirmaciones, con revisión de la última versión entregada en CU14/CU15.
- Secuencia: Secretaría consulta bandeja/versión y remite; validar Escuela, estado,
  docente, versión y hash; TX con bloqueo, cargo COMISION, historial y outbox. Comisión
  consulta la corrección recibida y remite; exigir cargo anterior; TX con cargo DOCENTE
  y PENDIENTE_REVISION. Docente abre la última versión entregada y conserva las anteriores
  en historial. Alt: salto de etapa, acceso adelantado, actor ajeno, replay/conflicto.
  Los PDF se referencian, no se copian ni adjuntan de nuevo al remitir.
- Clases: SubsanacionInforme tiene hasta dos RemisionSubsanacion, una por destino;
  conservar versión, docente, actor, fecha, nota y huella. FK de subsanación+versión+informe
  y Escuela, todo local a BC03. EnvioInforme inicial permanece inmutable. Agregar puerto,
  adapter JDBC, use case y controlador de remisión. Las consultas académicas seleccionan
  la última versión remitida al docente; no tratar la versión más nueva aún no remitida
  como automáticamente entregada. DTO incluye numeroVersion.
- Estados: SUBSANACION_PRESENTADA → SUBSANACION_EN_COMISION → PENDIENTE_REVISION,
  luego CU14/CU12/CU08 y otra subsanación si vuelve a observar. BC02 sigue DERIVADO_COMISION.
- C4/componentes/DDD: las remisiones académicas se resuelven en BC03, sin nuevo servicio
  por actor, base compartida o llamadas a BC02 en esta etapa. Un storage practia_files;
  solo lectura y verificación de archivos ya guardados. No cambiar el C4 a múltiples storages.
- Seguridad: Comisión no descarga la corrección antes del envío de Secretaría; docente
  asignado solo accede a versiones entregadas por Comisión. Historial filtrado por etapa,
  Escuela e identidad del docente. El estudiante conserva su propio historial.
- Eventos de cada remisión permanecen en outbox. Publicación/correo pendientes; no
  representar avisos externos entregados, conformidad o firma automática.
- Despliegue: migración BC03 V8 y actualización de Evaluación/portal Docker. Nuevas
  bandejas /secretaria/subsanaciones y /comision/subsanaciones, sin puertos nuevos.
- Trazabilidad: 5 unitarias y 10 HTTP esenciales; una solicitud y dos ciclos. Versiones
  1/2/3 conservadas, cuatro remisiones, mismo docente, revisión/formalización de v2 y
  v3 disponible con revisión limpia. Una fila por expediente en bandejas de observaciones.
  No afirmar regresión completa o pruebas visuales extensas.
- Próxima rama: CU16 conformidad del docente, CU13 validación de Comisión y CU09 constancia.


## CU16 — Dar conformidad al informe por el docente (13/12/2026)

Implementado. Mantener CU00–CU22, cinco contextos y estilo de ARCHIVOS PRACTIA:
Arial, paleta, contenedores y alineación. Guardar .drawio y PNG/SVG cuando se dibuje.
TA_2 no se modifica. Detalle/evidencia: docs/casos-de-uso/CU16/README.md y 2026-12-13.

- Casos de uso: docente asignado inicia CU16 como resultado conforme de CU14; CU15
  corresponde a la rama observada. No exigir adjuntar un PDF de observaciones en CU16.
  Comisión recibe el resultado para CU13, todavía pendiente; Secretaría emitirá en CU09.
- Secuencia: Docente → Angular → Gateway → ConformidadInformeController →
  DarConformidadUseCase; validar JWT/versión última entregada/confirmación/estado;
  verificar archivo existente; TX con bloqueo y relectura de versión y revisión;
  guardar Revision CONFORME, estado, historial y outbox; commit y cargo. Comisión
  consulta resultado. Alternativas: docente ajeno, versión anterior, sin confirmación,
  integridad inválida, revisión observada existente, replay/simultáneos y conflicto.
- Clases: Revision tiene resultado OBSERVADO/CONFORME, docente, versión, fecha y huella;
  el comentario conforme usa el campo existente de texto. PDF de observaciones y
  firmaDeclarada solo corresponden a OBSERVADO. CONFORME no crea otro documento,
  adjunto ni firma. Una revisión por versión, sin sustituir resultados anteriores.
  Agregar use case/controller de conformidad y operación guardarConformidad del repositorio.
- Estados: informe PENDIENTE_REVISION → CONFORME_DOCENTE. Representar luego CU13
  validación de Comisión y CU09 constancia como pendientes. No saltar directamente
  a constancia ni confundir conformidad del docente con validación institucional.
  Expediente BC02 permanece DERIVADO_COMISION.
- C4/componentes/DDD: CU16 dentro de BC03 con su PostgreSQL y lectura de su área del
  único storage. Sin nuevas llamadas entre contextos, proveedores o servicios de firma.
- Evento InformeConformePorDocente queda en outbox. Publicación/correo pendientes;
  no dibujar notificación externa efectiva o constancia generada por este paso.
- Despliegue: migración BC03 V9 y actualización Docker de Evaluación y portal;
  ruta POST de conformidad protegida para DOCENTE. Historial original conservado.
- Trazabilidad: 5 unitarias y 10 HTTP esenciales correctos sobre una corrección v2;
  una conformidad, actor y versión correctos, resultados no reemplazables, archivos
  intactos. Sin regresión completa ni prueba visual extensa. Firma no certificada.


## CU13 — Validar informe y adjuntar firmado de Comisión (13/12/2026)

Implementado. Mantener CU00–CU22, cinco contextos y estilo de ARCHIVOS PRACTIA
(Arial, paleta, formas y alineación). Guardar .drawio y PNG/SVG cuando se dibuje.
TA_2 no se modifica. Referencia: docs/casos-de-uso/CU13/README.md y evidencia 2026-12-13.

- Casos de uso: Comisión inicia CU13 después de CU16, adjunta el PDF del informe firmado
  y confirma su validación. Secretaría consulta el resultado para CU09, todavía pendiente.
  No confundir con CU12 observaciones ni con la conformidad del docente o la constancia.
- Secuencia: Comisión → Angular → Gateway → ValidacionInformeController →
  ValidarInformeUseCase; última versión entregada y revisión CONFORME; validar ámbito,
  firmas declaradas y un PDF; verificar origen; TX con bloqueo/relectura, archivo UUID
  nuevo, validación, estado, historial y outbox; commit y cargo. Secretaría consulta y
  descarga el firmado. Alt: sin conformidad, versión antigua, otra Escuela/rol,
  declaración ausente, replay/simultáneos, conflicto y fallo SQL con retirada del nuevo PDF.
- Clases: ValidacionInforme referencia Revision CONFORME y VersionInforme del mismo
  informe/Escuela, con responsable, fecha, comentario, metadatos/hash del firmado y
  hash del origen. Una validación por versión. Archivo firmado es evidencia de validación,
  NO una nueva versión del estudiante; original, observaciones y versiones previas se conservan.
  Agregar puerto/repositorio JDBC, use case y controlador de validación.
- Estados: BC03 CONFORME_DOCENTE → INFORME_VALIDADO. BC02 mantiene DERIVADO_COMISION.
  La emisión CU09/descarga CU05 son posteriores y no están implementadas en esta entrega.
- C4/DDD/componentes: CU13 reside en BC03 con su PostgreSQL y subárea privada del único
  practia_files; sin nuevo proveedor, storage o microservicio por actor. Las futuras
  consultas de CU09 desde BC02 usarán REST autorizado, nunca acceso SQL a BC03.
- Firmas: la Comisión carga su PDF y declara las firmas. No dibujar firma generada
  automáticamente, certificado o verificación criptográfica del sistema.
- Evento InformeValidadoPorComision en outbox; publicación/correo pendientes. Disponibilidad
  de Secretaría por portal no implica notificación externa entregada.
- Despliegue/seguridad: BC03 V10, Evaluación y portal Docker; nuevos menús Validar informes
  (Comisión) e Informes validados (Secretaría). Lectura por Escuela; docente asignado
  puede consultar. Secretaría no accede antes de validación registrada.
- Evidencia: 5 unitarias y 10 HTTP esenciales; una validación sobre v2 conforme,
  firmado separado, originales intactos, replay sin duplicado. No afirmar firma auténtica,
  prueba visual extensa, regresión completa o emisión de constancia.


## CU09 — Emisión de constancia (13/12/2026)

Conservar tipografía Arial, colores, actores, límites y distribución de los diagramas
existentes. Estas son instrucciones pendientes; no se modificó TA_2 ni se generaron imágenes.

- Casos de uso: Secretaría ejecuta CU09 después de CU13. Registrar número oficial,
  adjuntar PDF definitivo y confirmar emisión. Estudiante descarga por CU05, aún pendiente.
- Actividad/estados: requisitos conformes + derivación + informe validado → emisión.
  BC02 DERIVADO_COMISION → CONSTANCIA_EMITIDA; BC03 permanece INFORME_VALIDADO.
  Mantener la subsanación como envío de nueva versión del informe, sin reenviar requisitos.
- Clases: ConstanciaEmitida en BC02, relación única con Expediente y metadatos del PDF;
  snapshot de validacionId/versionInformeId/revisionConformeId/comisionId/docenteId/hash.
  Referencias lógicas hacia BC03, sin relaciones SQL entre bases. Añadir puertos
  ValidacionParaConstanciaPort, ArchivoConstanciaPort y ConstanciaRepository.
- Secuencia: Secretaría → Angular → Gateway → BC02; autorización y requisitos;
  BC02 → BC03 con JWT para validar antecedentes y descargar firmado antes de la
  transacción local; bloqueo expediente, control versión/idempotencia, guardar PDF,
  constancia, historial y outbox, commit y cargo. Mostrar replay 200, creación 201,
  conflicto 409 y compensación del archivo nuevo en rollback. No dibujar correo enviado.
- C4 nivel 2/componentes: BC02 consume validación de BC03 por REST con su adaptador.
  Misma infraestructura PostgreSQL por contextos y volumen privado único, subárea
  expedientes/constancias. No añadir un servicio de generación PDF o firma certificada.
- Despliegue: EVALUACION_URL en expedientes-service y montaje ya existente; frontend
  independiente. No crear dependencias cíclicas de arranque ni almacenamiento público.
- UI: Informes validados → emitir número/PDF; bandeja Constancias → cargo y descarga
  Secretaría. Historial académico consultable después de emitir; CU05 sigue pendiente.


## CU05 — Consulta y descarga del estudiante (13/12/2026)

Mantener Arial, paleta, formas y alineación del material de ARCHIVOS PRACTIA.
Guardar .drawio y exportación PNG/SVG cuando se dibuje. TA_2 no se modifica ahora.

- Casos de uso: Estudiante ejecuta CU05 después de CU09; consultar sus constancias
  y descargar el PDF definitivo emitido por Secretaría. CU05 no emite ni firma.
- Secuencia: Estudiante → Angular Mis constancias → Gateway → BC02 controlador
  ConstanciasEstudianteController → ConsultarConstanciaEstudianteUseCase → repositorios;
  JWT ESTUDIANTE, propiedad/escuela, estado emitido, archivo local, tamaño y hash,
  respuesta PDF privada y descarga blob. Alternativas 401/403, 404 común, 503 integridad.
  Lista filtra titular/Escuela en SQL; descarga repetida sin cambios ni nuevos eventos.
- Clases/componentes: nuevo use case y controlador de consulta, DTO mínimo y método
  listarPropias en ConstanciaRepository/JDBC. Reutilizar ConstanciaEmitida y
  ArchivoConstanciaPort; no añadir entidad Descarga o copia de la constancia.
- Estados/actividad: CU09 deja CONSTANCIA_EMITIDA; CU05 permite consulta/descarga sin
  cambiar el estado administrativo. BC03 continúa INFORME_VALIDADO. No añadir estado
  ENTREGADO por un GET ni representar un correo enviado.
- C4/DDD/despliegue: lectura en BC02 con su base y la subárea privada existente del
  único volumen practia_files. Sin lectura remota a BC03, URL pública, nuevo storage
  o servicio de descarga. Angular y Gateway mantienen sus despliegues existentes.
- UI: Inicio/Constancias/cargo emitido → lista paginada → detalle → PDF. Dibujar estado
  vacío, error y descarga en curso. Aclarar firma declarada, sin certificación criptográfica.
- Trazabilidad: enlazar CU05 con emisión CU09, controles de titularidad y evidencia
  docs/casos-de-uso/CU05/2026-12-13 (5 unitarias, 10 HTTP; sin prueba visual/regresión total).


## CU03 — Consultar estado y observaciones (13/12/2026)

Mantener los identificadores, Arial, paleta, formas y alineación de ARCHIVOS PRACTIA.
Estas instrucciones se guardan para el informe; TA_2 no se modifica ahora. Guardar
fuente .drawio y PNG/SVG cuando se elaboren las imágenes.

- Casos de uso: Estudiante ejecuta CU03, consulta lista propia y seguimiento por
  expediente; enlaza a CU02/cargo, CU04/CU18/corrección y CU05/descarga. La consulta
  no ejecuta esos CU automáticamente: no añadir include por simple navegación.
- Secuencia: Estudiante → Mis solicitudes Angular → Gateway → BC02 lista y detalle;
  propiedad/escuela → revisión e historial. Tras éxito administrativo, Angular consulta
  BC03 en paralelo para seguimiento y observaciones CU08. Componer etapa y cronología.
  Mostrar 401/403/404 y resultados académicos parciales con aviso; sin transacción global.
- Clases/componentes: DTO Resumen/Hito/Detalle, ConsultarSeguimientoSolicitudUseCase,
  SeguimientoSolicitudPort/JDBC y SeguimientoSolicitudController en BC02; equivalentes
  de SeguimientoInforme en BC03. Lectura de entidades existentes sin entidad o tabla
  Seguimiento nueva; Angular SeguimientoService compone proyecciones.
- Estados/actividad: separar estado administrativo BC02 y académico BC03. Emitida o
  rechazada tiene prioridad visual; OBSERVADO_DOCENTE/OBSERVACIONES_FORMALIZADAS se
  presentan EN_REVISION al estudiante. Textos de observaciones solo después de CU08.
  GET no avanza estados ni crea historial/outbox o una constancia nueva.
- C4/DDD/despliegue: Angular consume dos APIs por Gateway; cada servicio lee su propia
  base. Sin acceso SQL entre contextos, nuevo microservicio o almacenamiento. No añadir
  REST BC02→BC03 por CU03: la composición la realiza el frontend.
- UI: bandeja con número/asunto/estado administrativo → detalle con etapa, docente,
  revisión de requisitos y motivos, última observación comunicada y cronología por fecha.
  Enlazar cargo/PDF/corrección/constancia. Mostrar ausencia, carga, errores y aviso por
  fallo académico, además del límite de 200 hitos por contexto.
- Pruebas/trazabilidad: docs/casos-de-uso/CU03 y evidencia 2026-12-13. 5 unitarias y
  12 HTTP; no afirmar prueba visual, regresión completa o caída real de BC03 probada.


## CU19 — Chat estudiante/docente asignado (13/12/2026)

Mantener Arial, paleta, formas y alineación de ARCHIVOS PRACTIA. Conservar CU19 y los
cinco contextos; guardar .drawio y PNG/SVG cuando se dibuje. TA_2 sin cambios ahora.

- Casos de uso: Estudiante y docente asignado comparten CU19 Intercambiar mensajes
  sobre el informe. Precondición CU11 enviado; chat de coordinación separado de
  CU14/CU15/CU12/CU08. No incluir Secretaría/Comisión como participantes ni adjuntos.
- Secuencia de envío: actor → Angular → Gateway → ChatInformeController →
  ChatInformeUseCase; propiedad/escuela/envío, texto, TX/bloqueo expediente,
  revalidar, recuperar ID o crear conversación y mensaje/outbox, commit 201/200.
  Alternativas 401/403/404, 400, 409 y rollback. Actor tomado del JWT.
- Secuencia de lectura: GET no crea conversación; carga últimos 50 o cursor antes/
  después, respuesta ordenada y mezcla por ID. Consulta periódica cada 8 segundos
  solo mientras pantalla esté visible; sin WebSocket, presencia o lectura confirmada.
  No adelantar cursor con respuesta POST: recuperar novedades desde último conocido.
- Clases: Informe 1—0..1 Conversacion, Conversacion 1—0..* Mensaje; participantes
  derivados de Informe/AsignacionCalificador. Mensaje ID, secuencia, remitente,
  texto y fecha; immutable desde API. Agregar ChatInformeUseCase, ChatInformePort,
  JDBC y controlador. No nueva entidad de archivo o un servicio Chat independiente.
- C4/DDD: chat dentro de BC03 Evaluación, misma base evaluacion_db. Angular consulta
  por Gateway; outbox MensajeInformeEnviado pendiente hacia Notificaciones. No dibujar
  correo entregado, socket o sexto contexto. Los PDF usan el volumen existente y
  no participan del envío de texto.
- Despliegue: Evaluación V11 agrega secuencia/índice/constraint a mensaje, sin nuevo
  contenedor o puerto. Portal Angular independiente con /chat y /chat/{expedienteId}.
- Estados: chat no modifica etapas del informe ni el expediente; persiste entre
  correcciones y validación, sin cierre automático al emitir constancia en BC02.
- UI: bandeja de informes enviados → conversación privada con mensajes propios/recibidos,
  fecha, texto de hasta 2000, anteriores y actualización. Estado vacío y errores;
  ante envío incierto conservar texto/ID para replay. Sin guardar borrador tras recarga.
- Trazabilidad: docs/casos-de-uso/CU19 y evidencia 2026-12-13: 5 unitarias y 13 HTTP,
  sin afirmar prueba visual, polling de navegador, notificación externa o regresión total.


## CU23 — Gestión de personal y cambio inicial (13/12/2026)

Conservar Arial, paleta y formas de ARCHIVOS PRACTIA. TA_2 no se modifica. Generar
fuente .drawio y PNG/SVG después; no afirmar que las imágenes ya se actualizaron.

- Casos de uso: nuevo actor Administrador → CU23 Gestionar usuarios. Subflujos: crear
  personal, consultar, editar datos, activar/desactivar y restablecer contraseña.
  Solo Secretaría, Comisión y Docente; alcance todas las Escuelas. No permisos de
  trámites académicos ni registro de estudiantes dentro de CU23.
- CU24: mantener numeración y renombrar Crear usuario a Registrarse como estudiante.
  Actor Estudiante, pendiente de implementación. No include CU23↔CU24. CU00 debe incluir
  al nuevo actor Administrador como quinto rol autenticado.
- Cambio de contraseña: representar soporte para todos los roles; primer acceso con
  bandera activa debe cambiar antes de funciones. Puede ser extend de Iniciar sesión
  bajo condición cambio requerido, con obligatoriedad especificada en flujo/regla.
  No poner include incondicional desde todos los CU ni asignar nueva numeración sin revisar catálogo.
- Secuencia alta: Admin → Angular → Gateway → Identidad/gestor; sesión vigente/admin,
  validaciones, TX/bloqueo/replay, BCrypt, usuario/auditoría, commit 201/200. Entrega
  personal fuera del sistema; sin correo ni contraseñas en respuesta/auditoría.
- Secuencia primer acceso: login → JWT/flag → cambio-clave; funciones bloqueadas403;
  clave actual+nueva → TX/version++/flagfalse/auditoría → logout → nuevo login.
- Secuencia desactivación/reset: bloqueo de usuario/versión esperada, cambio/version++,
  auditoría/commit. Próxima solicitud con token anterior Gateway→Identidad/sesion401;
  no enrutar al servicio destino. Una operación ya en curso puede terminar.
- Clases: Cuenta/Usuario con rol ADMINISTRADOR, versionToken y cambiarPassword;
  EscuelaAcceso, AuditoriaCuenta, GestionUsuariosUseCase/Port/JDBC, controladores de
  gestión y password; validador vivo y filtro de cambio requerido. Rol/Escuela inmutables
  en edición del personal. Sin relación SQL entre bases de contextos.
- C4/DDD/componentes: todo CU23 en BC01, mismo PostgreSQL. Gateway consulta BC01 por
  REST para vigencia antes de cada API protegida. Mantener servicios internos privados.
  Timeout/fallo de Identidad deniega acceso; no hay caché ni nuevo microservicio.
- Despliegue: Identidad V2, Gateway y portal actualizados; bootstrap de administrador
  por entorno, distinto del demo. Sin secretos literales en diagramas/repositorio.
- UI: rol/catálogo Escuela/contraseña inicial y casilla marcada por defecto editable;
  edición con activación/reset y versión; login→cambio obligatorio→nuevo login.
- Evidencia: docs/casos-de-uso/CU23/2026-12-13, 7 unitarias y 15 HTTP esenciales.
  Sin prueba visual o bootstrap productivo probado. CU24 e IA pendientes.


## CU24 y ampliación del Administrador (13/12/2026)

Mantener Arial, paleta, formas y distribución de ARCHIVOS PRACTIA; guardar .drawio y
PNG/SVG al dibujar después. No se modifica TA_2 ahora. Estas instrucciones sustituyen
la limitación anterior del Administrador a gestión exclusiva de personal.

- Casos de uso: CU24 Registrarse como estudiante, actor Estudiante antes de tener
  cuenta y Administrador con acceso al registro. No include CU23↔CU24. Dominio exacto
  @untels.edu.pe como regla. Registro público y CU00 después, sin login automático.
- Administrador: representa la capacidad de operar CU de los cuatro actores y Escuelas;
  indicar selección de usuario/rol como precondición contextual, sin afirmar que los
  usuarios normales heredan permisos de otros roles. Puede modelarse una especialización
  de acceso administrativo si se aclara que el contexto seleccionado rige la titularidad;
  evitar líneas ambiguas que eliminen las restricciones de los actores normales.
- Secuencia registro: formulario público→Gateway→BC01 controller/use case; nombre,
  correo normalizado/dominio exacto, Escuela, contraseña; TX/bloqueo/replay/BCrypt,
  usuario ESTUDIANTE y auditoría, commit201/200; nuevo login. Alternativas400/409/503.
  No dibujar correo verificado, código enviado o rol elegido por cliente.
- Secuencia Administrador: sesión real→seleccionar cuenta activa global→BC01 token
  contextual firmado (usuario/rol/Escuela + admin real y dos versiones)→menú del actor.
  Gateway verifica ambas cuentas; audita intentos mutadores con admin/usuario/método/ruta,
  luego dirige al servicio. Registros de negocio mantienen participante seleccionado.
  Volver al Administrador o vencer contexto conserva solo sesión original vigente.
- Clases: RegistrarEstudianteUseCase/Comando/Recibo, RegistroEstudianteController;
  cuenta existente con rol fijo ESTUDIANTE. OperarComoAdministradorUseCase, puerto/JDBC,
  token contextual y AuditoriaOperacionAdmin, separados de auditoría de cuentas.
- C4/DDD: registro y emisión/verificación de contextos en BC01; Gateway conserva
  comprobación viva. Otros contextos validan rol/titularidad/asignación del contexto.
  Misma infraestructura, sin nuevo microservicio o tabla de estudiantes duplicada.
- Despliegue: V3 BC01 auditoría, dos rutas de registro públicas y portal /registro;
  /admin/operar protegido. Tokens en memoria y duración máxima 5 minutos del contexto.
- UI: Login→Crear cuenta estudiante; nombre/correo/Escuela/contraseña/confirmación→éxito
  e Iniciar sesión. Admin→selector global→aviso Modo Administrador con usuario/rol y volver.
- Evidencia: docs/casos-de-uso/CU24 y CU23/OPERACION-GLOBAL.md, 10 unitarias y 17 HTTP.
  Flujo administrativo hasta constancia y otra Escuela; sin prueba visual, validación
  de propiedad del correo, IA implementada o regresión completa.


## Ajuste de requisitos: sin Guía de Comisión

CU01/CU02/CU17: retirar RQ-04 del formulario y de referencias informativas. Ahora se adjuntan RQ-01/02/03/05/06; REF-01 sigue como estructura de consulta. No renumerar códigos ni borrar evidencia histórica. Detalle y pruebas en docs/ajustes/retirar-guia-comision/. Mantener estilo de ARCHIVOS PRACTIA; TA_2 sin cambios.


## CU20/CU21/CU22 — Revisión asistida real configurable (13/12/2026)

Mantener Arial/paleta/formas de ARCHIVOS PRACTIA. No modificar TA_2 ahora; al dibujar
guardar .drawio y PNG/SVG. Eliminar referencias a IA operativa simulada de la versión final.

- Casos de uso: Docente asignado solicita CU20 para versión recibida pendiente, consulta
  CU21 y opcionalmente selecciona/adapta en CU22. Administrador entra por contexto Docente.
  IA es apoyo; CU14/CU15 y CU16 siguen siendo decisiones humanas independientes.
- CU20 secuencia: Angular→Gateway→BC03 permiso/versión→BC05; config/confirmación,
  BC05→BC03 consulta/descarga JWT, extraer PDF/hash/snapshot, TX PENDIENTE, respuesta202.
  Worker reclama, EN_PROCESO→proveedor fuera TX→validar salida→COMPLETADO/hallazgos/outbox
  o FALLIDO. Añadir fallos de PDF, ausencia de clave, rechazo/incompleto y timeout.
- Trabajo durable: cola PostgreSQL BC05, FOR UPDATE SKIP LOCKED, intento_id, máximo3,
  reintento manual y lease5min. No dibujar Rabbit como transporte de trabajo implementado;
  Rabbit y la publicación de eventos permanecen pendientes de integración de outbox.
- CU21: consulta visible cada5s mientras pendiente; estado/error/versión/proveedor/modelo,
  hallazgos y referencia sugerida por verificar. Versiones antiguas solo consulta.
- CU22 secuencia: IDs de hallazgos/versión/texto adaptado/confirmación→BC03→BC05 resultado;
  validar COMPLETADO/hash/pertenencia, bloqueo y borrador con snapshot. CU14 guarda PDF
  firmado/revisión y vincula incorporacionIaId en misma TX. Error de vínculo revierte
  revisión y retira PDF nuevo. Comisión consulta solo procedencia vinculada formalmente.
- Clases: AnalisisPreliminar, HallazgoIa (BC05), estados/metadata/hash/texto temporal,
  RevisionIaPort/OpenAiRevisionAdapter/TextoInformePdf/Worker. BC03 AnalisisIaPort/adapter,
  RevisionAsistidaUseCase e IncorporacionHallazgosIa con relación local versión/revisión.
  Referencia al análisis por UUID/snapshot, sin FK o SQL entre contextos.
- C4/DDD: BC03 orquesta; BC05 procesa en su base, consume PDF autorizado por REST y
  proveedor externo OpenAI por HTTPS. BC05 sin montaje de archivos ni puerto público.
  PDF original sigue en la subárea de informes del único volumen. Clave solo backend.
- Despliegue: V12 BC03/V2 BC05; ASISTENCIA_IA_URL, EVALUACION_URL, AI_PROVIDER=openai,
  OPENAI_API_KEY/AI_MODEL pendientes, base URL configurable. BC05 red edge para salida,
  sin port mapping. No dibujar clave real en configuraciones o figuras.
- Criterios: generales-v1/revision-v1, no rúbrica oficial ni Guía retirada como requisito.
  Hasta100páginas/100000caracteres, sin OCR. No representar verificación de firmas,
  plagio, generación de PDF firmado o aprobación automática.
- UI: Asistente→informe→confirmar envío→estado/hallazgos→elegir/adaptar→usar borrador
  con aviso de reemplazo→editar→adjuntar PDF firmado→registrar. Manual sigue disponible
  sin IA. Mostrar proveedor pendiente de configuración; no inventar resultados.
- Trazabilidad: docs/casos-de-uso/CU20-CU21-CU22. 8 unitarias,16 HTTP y1 worker aislado;
  sin llamada real OpenAI, prueba visual o regresión completa. Credenciales reales pendientes.


## Proveedor Gemini — CU20/CU21/CU22

Gemini API externo conectado por HTTPS a BC05. RevisionIaPort selecciona Gemini u OpenAI.
Secuencia CU20: cola PostgreSQL, worker, generateContent, JSON validado y procedencia.
Alternativas: sin clave, cuota 429, bloqueo o truncamiento; revisión manual siempre disponible.
CU21 conserva proveedor/modelo y CU22 incorporación explícita del docente.
Detalle: casos-de-uso/CU20-CU21-CU22/GEMINI.md. TA_2 sin cambios.


## Avisos internos — 15/12/2026

Actualizar C4/componentes/secuencia con outbox -> RabbitMQ -> BC04, consumo idempotente,
API autenticada, contador y lectura por usuario. Ver ajustes/notificaciones-internas/README.md.
Los apartados anteriores son evidencia histórica: ahora sí existen publicadores y consumidor de avisos.
Correo continúa pendiente. TA_2 sin cambios.
