# CU11 — Derivar informe al docente asignado

> Actualización posterior: las remisiones de correcciones Secretaría → Comisión → mismo docente ya están implementadas. Ver [CU07/CU11 remisiones](../CU07-CU11-remisiones/README.md). Se conserva a continuación el alcance original de esta entrega.

> Actualización posterior: CU14 y el registro del PDF con observaciones firmadas de CU15 ya están implementados. Ver [CU14](../CU14/README.md). El contenido siguiente conserva el alcance y la evidencia de la entrega CU11.

## Propósito y actores

Actor principal: Comisión de Prácticas. Receptor: docente calificador asignado.
Continúa CU10 y hace disponible el informe para CU14 Revisar informe. Solo se
implementa la entrega y recepción; todavía no el registro de la revisión académica.
Acceso Comisión: /comision/expedientes → abrir expediente → Docente calificador →
Enviar informe al docente. Acceso docente: menú Evaluaciones → /docente/informes.

## Aclaración del negocio confirmada el 13/12/2026

RQ-03 es el **primer entregable del informe de prácticas**, elaborado por el estudiante.
No es la estructura o plantilla. La estructura permanece como **material de consulta**
(REF-01), en Requisitos y formatos, para preparar el envío; no se exige como adjunto.
Su archivo oficial aún no se ha incorporado y no se ofrece una descarga ficticia.
Se mantienen los otros cinco adjuntos de CU02 hasta recibir otra regla del responsable.
La nueva política demo es cu02-equipo-v2; los cargos anteriores conservan su versión.

El usuario confirmó además que el docente adjuntará **otro PDF con las observaciones
firmadas** cuando registre su revisión. Ese PDF no reemplazará el original del estudiante.
Su carga y revisión corresponden al siguiente desarrollo CU14/CU15; no se implementan
firmas automáticas ni validación criptográfica de firmas en CU11. Para subsanar, el
estudiante enviará solo una nueva versión del informe, conservando el expediente.

## Precondiciones

1. Sesión COMISION con Escuela identificada.
2. Expediente derivado por Secretaría a la Comisión de esa Escuela (CU07).
3. Asignación inicial registrada (CU10); misma derivación y versión del expediente.
4. Un único adjunto RQ-03, PDF aceptado previamente en CU02, máximo 10 MB.

## Flujo principal

1. La Comisión abre el expediente y consulta la asignación registrada.
2. El sistema identifica RQ-03 y muestra el nombre y tamaño del primer entregable.
3. La Comisión confirma el envío; no vuelve a adjuntar ningún archivo.
4. BC03 consulta BC02 por REST con el JWT del usuario, comprueba la Escuela,
   derivación y versión, y descarga exclusivamente el documento identificado.
5. Verifica tamaño y SHA-256 contra los metadatos del original. Si difieren, detiene el envío.
6. Conserva una copia privada en el área de informes del único volumen de archivos.
7. En una transacción local registra versión 1, envío, actor, fecha, documento de
   origen, historial y outbox; cambia el informe DOCENTE_ASIGNADO → PENDIENTE_REVISION.
8. La Comisión recibe el cargo. El docente asignado ve el informe en su bandeja y
   puede descargar exactamente el PDF del estudiante mediante una ruta autenticada.

## Alternativas y controles

| Situación | Resultado |
|---|---|
| No hay asignación | 409; primero completar CU10 |
| No hay sesión / rol ajeno | 401 / 403 |
| Escuela ajena, origen no accesible | Operación denegada sin acceso a los archivos |
| Asignación o documento no coinciden | 409; actualizar antes de enviar |
| Origen remoto no disponible | Error controlado; sin copia confirmada |
| Tamaño o hash no coinciden | 409; no registrar envío |
| Reintento con la misma clave y datos | 200; recuperar el mismo envío |
| Otra clave o datos para un envío existente | 409; conservar entrega inicial |
| Otro docente intenta descargar | 404; no se revela el archivo |
| Fallo SQL después de copiar | Rollback local y retirada de la copia creada |

## Diseño, datos e integración

BC02 conserva expediente y documentos originales. Su estado permanece DERIVADO_COMISION;
BC03 posee los estados académicos DOCENTE_ASIGNADO y PENDIENTE_REVISION. No confundir
ambos estados al documentar el flujo. BC03 no consulta la base de BC02 ni monta su carpeta.
La interacción es REST autorizada, con tiempos máximos y lectura limitada a 10 MB.
Las verificaciones remotas ocurren antes de la transacción local; no se afirma atomicidad
distribuida. Las restricciones únicas y el bloqueo por expediente impiden doble entrega.

V3 de Evaluación añade envio_informe y metadatos a version_informe. Se enlazan envío,
asignación, informe y versión; se conserva documento_origen_id, comision_id y enviado_en.
Solo una entrega inicial y una versión 1 por informe. El nombre y hash son metadatos;
la ruta física y el JWT no se exponen en la bandeja del docente ni en el cargo de envío.
V6 de Expedientes separa el informe requerido de la estructura informativa en el catálogo demo.
Los inicializadores conservan esa distinción también en una instalación nueva.

Existe **un único volumen practia_files** con subáreas privadas expedientes e informes.
La copia de Evaluación usa STORAGE_ROOT/informes/{informeId}/{versionId}.pdf dentro
de su subárea; no existe URL pública. No se incorpora S3 ni un segundo volumen.
Los archivos y PostgreSQL no comparten transacción: se limpia la copia ante fallos
conocidos; queda pendiente reconciliar posibles huérfanos tras caída abrupta del proceso.

El evento InformeDerivadoAlDocente se guarda en outbox. **No se ha implementado todavía
su publicación ni la entrega de notificaciones**: el docente consulta la bandeja del sistema.

## API

| Método | Ruta | Acceso / resultado |
|---|---|---|
| GET | /api/evaluacion/comision/expedientes/{id}/envio | COMISION; fuente o cargo existente |
| POST | misma ruta | COMISION; 201 nuevo, 200 reintento idéntico |
| GET | /api/evaluacion/docente/informes?pagina=0&tamanio=20 | DOCENTE asignado, misma Escuela; máximo 50 |
| GET | /api/evaluacion/docente/informes/{informeId}/archivo | DOCENTE asignado; PDF privado, no-store |

POST: {envioId: UUID, asignacionId: UUID, documentoOrigenId: UUID}.
La primera clave se conserva para reintentar tras una respuesta incierta.

## Trazabilidad para el informe posterior

| Requisito / regla | Diseño | Implementación | Evidencia esencial |
|---|---|---|---|
| RF-CU11-01 Entregar el primer informe al docente asignado | CU11, BC02→BC03, versión 1 | EnviarInformeUseCase + InformeOrigenPort | HTTP fuente RQ-03, envío y descarga idéntica |
| RF-CU11-02 No duplicar ni reemplazar entrega inicial | EnvioInforme, claves únicas, bloqueo | EnvioInformeRepository + V3 | HTTP reintento 200 y otra clave 409 |
| RN-CU11-01 Conservar el original y comprobar integridad | ArchivoInformePort, copia privada | HttpInformeOrigenAdapter + almacenamiento local | Unitaria integridad; HTTP SHA-256 |
| RNF-CU11-01 Acceso por rol, Escuela y docente asignado | JWT, asociación informe-docente | SecurityConfig + consulta filtrada | HTTP 401,403,404; unitaria docente ajeno |
| RNF-CU11-02 Consistencia y trazabilidad | TX local, historial y outbox | JdbcEnvioInformeRepository | Persistencia: una versión, un envío, dos estados/eventos contando CU10 |
| RN-CU11-02 Informe ≠ estructura de consulta | RQ-03 requerido / REF-01 informativo | V6 + catálogo + pantallas | HTTP catálogo corregido y política v2 |

## Verificación realizada

Para reducir tiempo y recursos se ejecutaron solo **5 unitarias nuevas** y **12
comprobaciones HTTP esenciales**, con una única solicitud técnica recorriendo
CU02→CU06→CU07→CU10→CU11. Todas correctas. Compilación Angular de producción y Java 21
en Docker correctas. No se ejecutó regresión completa ni una prueba visual de extremo
a extremo en navegador en esta entrega. Se respalda y retira la solicitud, la cuenta
temporal del docente no asignado y los siete archivos técnicos; no se modifican datos reales.
Resultados: carpeta 2026-12-13 de este caso. Las cinco unitarias cubren entrega,
integridad inválida, reintento, limpieza por fallo SQL y descarga de docente no asignado.

## Diagramas pendientes

Las instrucciones específicas están en docs/diagramas-pendientes.md, sección CU11.
No se modifica TA_2 ni se generan imágenes nuevas en esta entrega.
Próximo caso recomendado: CU14 Revisar informe, seguido del registro del PDF firmado
con observaciones de CU15. Conservar original, versión evaluada, responsable y fecha.
