# CU09 — Emitir constancia

Implementado el 13/12/2026. Actor: Secretaría. Continúa CU13 y prepara CU05,
descarga de la constancia por el estudiante. TA_2 no se modifica.

## Alcance y decisiones

Secretaría registra el número oficial completo y adjunta el PDF definitivo preparado
por la Escuela, declarando sus firmas y confirmando la emisión. No se dispone todavía
de una plantilla institucional: el sistema no genera texto oficial ni firmas.
El PDF admite hasta 10 MB y se comprueban formato básico e integridad, sin certificar
criptográficamente firmas ni interpretar el contenido del documento.

Acceso: Secretaría → Informes validados → detalle → Emitir constancia.
La sección Secretaría → Constancias permite consultar lo emitido y descargar su PDF.
La descarga por el estudiante corresponde al siguiente CU05 y sigue pendiente.

## Precondiciones

- JWT SECRETARIA con Escuela; expediente perteneciente a esa Escuela.
- Todos los documentos iniciales revisados y conformes; derivación original registrada.
- Expediente DERIVADO_COMISION y versión administrativa esperada vigente.
- Validación de Comisión en BC03 sobre el informe conforme y su PDF firmado disponible.
- Número oficial completo entre 1 y 100 caracteres, PDF, declaración y confirmación.

El número completo es único sin distinguir mayúsculas/minúsculas. Debe incluir el
identificador institucional que corresponda (por ejemplo serie/año); no se autogenera.
Existe una sola emisión inmutable por expediente y por validación.

## Flujo y persistencia

1. Secretaría abre el informe validado y consulta los antecedentes administrativos.
2. Registra el número, selecciona el PDF definitivo y confirma las declaraciones.
3. BC02 consulta por REST a BC03 con el mismo JWT y obtiene la validación y su PDF.
   Verifica referencias y tamaño, y calcula el hash del informe firmado para el snapshot.
4. Antes de escribir se verifican requisitos, derivación, Escuela, versión e idempotencia.
5. Una transacción local BC02 bloquea el expediente y vuelve a comprobar las reglas;
   guarda el PDF, la constancia y sus antecedentes, historial y evento outbox.
6. El expediente pasa a CONSTANCIA_EMITIDA y aumenta su versión administrativa.
   BC03 conserva INFORME_VALIDADO, sus versiones y el docente asignado.
7. Secretaría consulta el cargo y descarga el documento emitido.

Las lecturas remotas preceden la transacción local; no hay transacción distribuida.
El snapshot conserva los IDs de validación, versión, revisión conforme, Comisión,
docente y el hash del informe validado, sin claves foráneas entre bases de contextos.
El evento ConstanciaEmitida queda en outbox: publicación y correo siguen pendientes.

El PDF ocupa la subárea expedientes/constancias del mismo volumen privado compartido
practia_files; BC02 lo ve en /app/archivos/constancias/{expediente}/{constancia}.pdf.
Los documentos originales y los archivos académicos permanecen intactos. La descarga
autorizada verifica tamaño y SHA-256 y no expone rutas físicas ni enlaces públicos.

## Errores y concurrencia

- 400: datos incompletos, PDF inválido, falta de confirmación o declaración.
- 403: rol diferente de SECRETARIA; 404: expediente fuera del ámbito de Escuela.
- 409: requisitos no conformes, informe aún no validado, versión obsoleta, número
  duplicado o emisión diferente ya registrada.
- 503: indisponibilidad de la fuente de validación; no se emite con datos ficticios.
- Mismo identificador, datos y PDF: replay 200; primera creación 201. Dos solicitudes
  concurrentes idénticas generan una sola constancia. Una modificación posterior se rechaza.
- Si falla la persistencia se revierte la transacción y se elimina solo el PDF nuevo;
  la reconciliación de huérfanos por caída abrupta continúa pendiente.

El cargo y el replay ya emitidos usan el snapshot local. La consulta histórica de
asignación de Comisión se conserva después de la emisión sin exigir nuevamente el
estado DERIVADO_COMISION. Las reglas para crear una asignación siguen vigentes.

## API (Secretaría)

| Método | Ruta | Resultado |
|---|---|---|
| GET | /api/expedientes/secretaria/constancias | Lista paginada, máximo 50 |
| GET | /api/expedientes/secretaria/expedientes/{id}/constancia | Antecedentes y cargo |
| POST | /api/expedientes/secretaria/expedientes/{id}/constancia | Emisión multipart datos + archivo |
| GET | /api/expedientes/secretaria/expedientes/{id}/constancia/archivo | PDF autorizado |

Comando: emisionId, validacionId, versionExpedienteEsperada, numero,
firmaDeclarada y confirmada. Actor y Escuela proceden del JWT.
Compose configura EVALUACION_URL en BC02; no se agrega otro servicio o almacenamiento.
V7 incorpora las referencias, metadatos, unicidad e integridad de la emisión.

## Trazabilidad y pruebas esenciales

| Regla | Diseño / implementación | Evidencia |
|---|---|---|
| Emitir tras requisitos y validación | EmitirConstanciaUseCase + puertos REST | Unitarias y HTTP sin validación / consulta válida |
| Ámbito Secretaría/Escuela | Controlador, JWT y repositorio | HTTP docente 403 y otra Escuela 404 |
| Emisión única y confirmada | Bloqueo local, índices, huella | HTTP confirmación, versión, concurrencia y replay |
| Conservar originales y docente | Snapshot y archivo separado | HTTP seis adjuntos, informe e historial intactos |
| Archivo íntegro y privado | ArchivoConstanciaPort / volumen | HTTP descarga y acceso restringido |
| Consulta histórica tras emisión | AsignarCalificadorUseCase.consultar | Una unitaria y HTTP de historial |

Resultado: 6 pruebas unitarias (5 de emisión y 1 de historial) y 11 escenarios HTTP
correctos. Compilación Java 21 y Angular de producción en Docker correctas.
Sin regresión completa ni prueba visual del navegador. Evidencia en 2026-12-13/.
Una solicitud técnica, una cuenta temporal y sus 11 archivos fueron retirados con
respaldo local al terminar. No se publicaron eventos ni se enviaron correos.

## Diagramas para documentar después

Consultar la sección CU09 de ../../diagramas-pendientes.md. La siguiente funcionalidad
es CU05: permitir al estudiante titular consultar y descargar la constancia emitida.


## Continuidad CU05 (13/12/2026)

La consulta y descarga del estudiante ya están implementadas; ver [CU05](../CU05/README.md).
La evidencia original de CU09 se conserva como registro histórico.
