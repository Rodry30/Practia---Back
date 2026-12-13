# CU06 — Revisar requisitos del expediente

Actor: Secretaría de Escuela. Contexto: BC-02 Expedientes y Constancias.
Se desarrolla después de CU02/CU17 porque verifica el expediente recibido y habilita
el siguiente paso operativo, CU07 Derivar a la Comisión.

## Funcionalidad

- Bandeja paginada de la Escuela, con pendientes, conformes, rechazados y todos.
- Consulta de expediente y descarga autenticada de los seis originales.
- Decisión por documento; motivo obligatorio cuando no es conforme (hasta 1500 caracteres).
- Todos conformes → REQUISITOS_CONFORMES. Alguno no conforme → RECHAZADO, según el BPMN.
- Una revisión inicial final por expediente, con responsable, fecha y motivos conservados.
- Bloqueo de fila, versión esperada y reintentos idempotentes sin sobrescritura.

## Acceso y contrato

Frontend: /secretaria/expedientes y /secretaria/expedientes/:id. Acceso desde Inicio
y el menú Expedientes con el rol SECRETARIA. El login conserva destinos internos.
El cargo existente del estudiante muestra el nuevo estado; no se declara CU03 completo.

Base API: /api/expedientes/secretaria/expedientes

| Método | Sufijo | Uso |
|---|---|---|
| GET | vacío | Bandeja; estado=PRESENTADO por defecto; pagina=0; tamanio=20, máximo 50 |
| GET | /{id} | Detalle, versión y revisión registrada |
| GET | /{id}/documentos/{documentoId} | Descargar original de la misma Escuela |
| POST | /{id}/revision | Finalizar revisión administrativa |

POST: JSON con revisionId UUID, versionEsperada y lista items. Cada item contiene
documentoId, conforme booleano y observacion. El resultado se calcula en el servidor;
no se acepta desde el cliente. 201 nuevo; 200 reintento idéntico; 400 datos incompletos;
401 sin JWT; 403 otro rol; 404 ajeno/inexistente; 409 revisión existente, versión obsoleta
o identificador reutilizado. Nunca se acepta una Escuela del formulario.

## Persistencia y límites

V4 crea revision_administrativa e item_revision_administrativa y añade versión a expediente.
Guarda resultado, seis decisiones, cambio de estado, historial y outbox en una transacción
PostgreSQL. Las claves foráneas impiden asociar documentos de otro expediente.
El reintento de una revisión exige la misma clave, actor, versión y contenido normalizado.
La revisión es final y no se reabre desde esta pantalla; cualquier reapertura futura
necesita una regla explícita y nueva evidencia, sin borrar la revisión original.

El evento RequisitosExpedienteRevisados queda pendiente de publicación. No se deriva
automáticamente a Comisión, no se comunica el rechazo de forma oficial, no se califica
el informe ni se emite constancia. Siguientes casos: CU07 y CU08.

## Verificación del 13/12/2026

Maven verify: 38 unitarias correctas, incluidas 14 nuevas de CU06. HTTP CU06: 36/36,
con concurrencia de revisiones, reintento idéntico, rollback real por clave duplicada,
descarga original e impedimento de acceso de otra Escuela. Regresión: CU01 15/15
y CU02 29/29 HTTP. Interfaz: siete comprobaciones correctas, incluida finalización
de rechazo, persistencia y filtro de conformes. Angular: tipos y producción correctos.

Tres expedientes técnicos respaldados y retirados tras comprobar una revisión,
seis items, dos registros de historial, dos outbox y versión 1 por expediente.
No se modificaron expedientes anteriores ni se enviaron notificaciones.

Pruebas unitarias: mvn -pl expedientes-service -am verify.
Instrucciones para diagramas pendientes: ../../diagramas-pendientes.md.
TA_2 no se modificó por indicación del responsable del proyecto.
