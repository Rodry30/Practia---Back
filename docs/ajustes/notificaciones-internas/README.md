# Avisos internos de Practia — 2026-12-15

## Alcance y resultado

Servicio transversal BC04, sin renumerar los CU existentes. Avisos persistentes,
contador de no leídos en cabecera/menú, bandeja /notificaciones, filtro, paginación,
lectura individual/todas y enlace interno. Actualización cada 15 s con página visible.
Correo, SMS y push del navegador quedan fuera de alcance. TA_2 sin cambios.

## Eventos y destinatarios

| Evento | Destinatario | Destino |
|---|---|---|
| SolicitudConstanciaPresentada | Secretaría de la Escuela | Expediente recibido |
| RequisitosExpedienteRevisados | Estudiante titular | Seguimiento de solicitud |
| ExpedienteDerivadoComision | Comisión de la Escuela | Expediente derivado |
| DocenteCalificadorAsignado | Docente asignado | Bandeja, con aviso de remisión pendiente |
| InformeDerivadoAlDocente / InformeCorregidoRemitidoAlDocente | Docente asignado | Revisión de informe |
| InformeObservadoPorDocente | Comisión de la Escuela | Expediente para formalizar |
| ObservacionesFormalizadas | Secretaría de la Escuela | Observaciones por comunicar |
| ObservacionesComunicadasAlEstudiante | Estudiante titular | Mis observaciones |
| InformeSubsanadoPresentado | Secretaría de la Escuela | Correcciones pendientes |
| InformeCorregidoRemitidoAComision | Comisión de la Escuela | Correcciones pendientes |
| InformeConformePorDocente | Comisión de la Escuela | Validar informes |
| InformeValidadoPorComision | Secretaría de la Escuela | Informe validado |
| ConstanciaEmitida | Estudiante titular | Descargar constancia |
| MensajeInformeEnviado | El otro participante | Conversación del expediente |
| AnalisisPreliminarCompletado | Docente solicitante | Informe y resultado IA |

No se avisa al estudiante de las observaciones antes de su comunicación formal.
El chat no copia el mensaje al aviso; la IA tampoco copia hallazgos ni texto del PDF.

## Arquitectura y entrega

BC02, BC03 y BC05 añaden publicador de sus respectivas tablas outbox, con planificación
de destinatarios a partir de datos propios, sin acceder a bases ajenas. Un evento por
segundo/servicio, reclamo con FOR UPDATE SKIP LOCKED y transacción local. Publicación
persistente en practia.events, clave notificaciones.v1, con confirmación del broker y
comprobación de devoluciones. Solo entonces se marca publicado_en. Ante fallo, queda
pendiente y se reintenta; nunca se imprime contenido de documentos ni credenciales.

BC04 consume practia.notificaciones. Evento procesado y avisos se guardan en la misma
transacción, con claves únicas: la entrega puede repetirse, el aviso no se duplica.
Lecturas en tabla separada por aviso/usuario; repetir PUT no cambia la lectura inicial.
Mensajes rechazados o con errores de consumo quedan en practia.notificaciones.dlq,
para diagnóstico y reentrega operativa; no existe una pantalla de gestión de DLQ.

Migraciones: BC02 V9, BC03 V13 y BC05 V3 fijan notificaciones_inicio al desplegar.
Se notifican eventos creados desde ese instante; el historial previo no se publica
automáticamente ni se generan avisos retroactivos de pruebas anteriores. BC04 V2
crea aviso_interno y aviso_lectura. Las tablas iniciales aviso permanecen sin uso.

## Seguridad y lectura

Identidad del usuario, Escuela y rol proceden del JWT validado, no de parámetros del
cliente. Gateway conserva validación de cuenta activa y cambio de contraseña.
Avisos personales: solo destinatario/rol/Escuela. Secretaría y Comisión: bandeja de
su rol/Escuela, con lectura individual para cada integrante; los nuevos integrantes
pueden consultar el historial de esa bandeja desde la activación del servicio.
Administrador consulta su bandeja; para operar con otro rol usa el contexto auditado
existente. No hay avisos de negocio globales automáticos para Administrador.
GET y PUT devuelven no-store; aviso ajeno responde 404. Destinos limitados a rutas
internas del rol. Los enlaces siguen sujetos a los permisos del módulo destino.

| Método | Endpoint | Uso |
|---|---|---|
| GET | /api/notificaciones?pagina=0&soloNoLeidas=false | 20 avisos por página |
| GET | /api/notificaciones/no-leidas | Contador propio |
| PUT | /api/notificaciones/{id}/lectura | Leer uno, idempotente |
| PUT | /api/notificaciones/lectura | Leer todos los visibles |

Si no se puede consultar el contador, la bandeja informa indisponibilidad; no se
bloquean los demás casos de uso. El contador se reinicia al cambiar sesión o contexto
de Administrador y se descartan respuestas de una sesión anterior.

## Pruebas esenciales y evidencia

- Cinco unitarias nuevas: destinatario opuesto del chat, etapas de observaciones,
  enlaces seguros, aviso personal obligatorio y rechazo de lectura ajena.
- Una prueba completa con 11 comprobaciones HTTP sobre outbox -> RabbitMQ -> BC04:
  entrega, enlace, usuario/rol/Escuela, sin sesión, lectura idempotente, contador,
  filtro y redelivery sin duplicados ni pérdida del estado leído.
- Matriz de navegación de cinco roles y compilación Angular correctas; imágenes
  Docker Java 21 y frontend compiladas y servicios actualizados.
- Verificación visual con cuenta temporal de Secretaría: campana con 1, bandeja
  No leída, marcar -> Leída y contador 0, Ver detalle -> ruta del expediente correcto.
- Cuatro cuentas, dos Escuelas, expediente y avisos de prueba retirados. No se
  modificaron informes ni trámites reales. No hubo llamadas adicionales a Gemini.

La prueba de extremo a extremo usó eventos técnicos del publicador de BC02; los
otros publicadores compilan y comparten el mismo contrato, pero no se ejecutaron
todos los casos de negocio para generar un aviso por cada tipo de evento.
Evidencia: resultados-http.json. No se afirma certificación de carga ni alta disponibilidad.

## Diagramas para el informe

Conservar estilo y colores anteriores. En C4 nivel 2 activar las relaciones reales
BC02/BC03/BC05 -> RabbitMQ -> BC04 -> PostgreSQL de avisos, portal -> Gateway -> BC04.
En componentes: planificador de destinatarios, publicador outbox, consumidor,
servicio de bandeja y repositorio de lecturas. BC04 no lee bases de otros contextos.
En secuencia: transacción negocio/outbox, confirmación broker, consumo idempotente,
consulta JWT y lectura individual. Alternativas duplicado, broker no disponible,
DLQ, aviso ajeno y fallo de consulta. Clases AvisoInterno, LecturaAviso y EventoProcesado;
trazabilidad a CU02, CU07, CU08, CU09, CU11-CU14, CU16, CU18-CU21 según la tabla.
No dibujar correo ni notificación de escritorio como implementados.
