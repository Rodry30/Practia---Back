> Actualización: la Guía de la Comisión fue retirada. Ahora se exigen cinco adjuntos; ver [ajuste vigente](../../ajustes/retirar-guia-comision/README.md). La evidencia original se conserva como historial.

# CU02 — Presentar solicitud de constancia (incluye CU17)

Implementado el 13/12/2026 en BC-02 Expedientes y Constancias.
El estudiante presenta seis PDFs, obtiene un cargo PRESENTADO y recupera los originales.
El cargo acredita recepción; Secretaría aún debe revisar los documentos.

## Reglas confirmadas para el proyecto

Un PDF obligatorio por código:

| Código | Documento |
|---|---|
| RQ-01 | Pago de caja |
| RQ-02 | Solicitud de prácticas |
| RQ-03 | Estructura de prácticas |
| RQ-04 | Guía de la Comisión de Prácticas de la Escuela |
| RQ-05 | Historial académico |
| RQ-06 | Constancia o constancia de servicios legalizada |

Lista confirmada por el responsable del proyecto. Ratificación institucional pendiente.
Se aceptan PDF, hasta 10 MB por archivo y 50 MB de documentos por envío.
La política está versionada por Escuela. El demo la siembra si no existe; no sobrescribe
políticas previas. El catálogo de formatos oficiales de CU01 conserva BORRADOR.

## API y seguridad

| Método | Ruta | Respuesta |
|---|---|---|
| GET | /api/expedientes/solicitudes/politica | 200 política propia; 409 ausente |
| POST | /api/expedientes/solicitudes | 201 cargo nuevo; 200 reintento idéntico |
| GET | /api/expedientes/solicitudes/{id} | 200 cargo propio; 404 ajeno/inexistente |
| GET | /api/expedientes/solicitudes/{id}/documentos/{documentoId} | PDF original propio; 404 ajeno/inexistente |

Todas las rutas exigen JWT y ESTUDIANTE. Titular y Escuela proceden del token.
El POST recibe `multipart/form-data`: parte `datos` JSON (`claveEnvio` UUID,
`asunto`, `declaracion` true, `politicaVersion`, `tipos` con RQ-01..06) y partes
`archivos` en el mismo orden de `tipos`. No se debe fijar manualmente el boundary.
Errores: 400 datos/adjuntos, 401 sin sesión, 403 rol/contexto, 409 política o clave,
413 tamaño, 415 formato y 503 almacenamiento/datos. Respuestas privadas sin caché.

La clave de envío es única por titular y Escuela. La huella incluye asunto normalizado,
versión, declaración, tipo, nombre saneado y hash de cada PDF, ordenados por tipo.
Un bloqueo transaccional serializa reintentos de una clave. Distinta clave representa
una nueva presentación; no se impone una prohibición de múltiples trámites aún no
acordada. Se rechaza reutilizar una clave confirmada con contenido diferente.

## Persistencia y arquitectura

V3 amplía expediente y documento_expediente, crea politica_presentacion e historial.
Se confirman en una transacción PostgreSQL expediente, seis documentos, historial
y outbox SolicitudConstanciaPresentada. El publicador y los consumidores siguen pendientes.
El volumen privado practia_files se conserva: bajo su subdirectorio expedientes,
BC-02 guarda solicitudes/<expedienteUUID>/<documentoUUID>.pdf. No expone rutas.
Los puertos SolicitudRepository y ArchivoSolicitudPort separan persistencia y archivos.

Los originales de la recepción no constituyen revisiones académicas; BC-03 conserva
la responsabilidad sobre las versiones, observaciones y conformidad del informe.
No se han implementado CU03 ni las operaciones administrativas con este incremento.

## Frontend

`/solicitudes/nueva`: formulario para estudiantes desde menú e Inicio.
`/solicitudes/:id`: cargo y descarga autenticada. Un enlace directo conserva su destino
al pasar por el login, con una lista de rutas internas admitidas.
Se bloquea el doble envío. Ante una respuesta incierta se conservan clave y archivos
en memoria para reintentar el mismo contenido; cerrar o recargar pierde ese estado.
No se ha implementado un borrador persistente.

## Evidencia del 13/12/2026

- Maven verify: 14 pruebas CU02 y 10 de regresión CU01, todas correctas.
- HTTP CU02: 29/29 comprobaciones, incluida concurrencia 201+200 con el mismo cargo.
- Integración: ocho comprobaciones de migración, persistencia e identidad correctas.
- Regresión HTTP CU01: 15/15 correctas.
- Interfaz: cinco comprobaciones correctas, incluido retorno al cargo tras login.
- Angular: tipos y build correctos. Backend y frontend Docker actualizados.

Pendiente: seleccionar y enviar los seis archivos exclusivamente desde navegador.
El selector automatizado se interrumpió sin seleccionar archivos; el POST multipart,
cargo, recuperación y descarga sí se comprobaron por HTTP. Un tercer cargo técnico
se recuperó visualmente después del login. Las tres solicitudes de prueba y dos
cuentas temporales se retiraron con respaldo; no se reinició la numeración.

Se comprueban extensión, cabecera y cierre PDF; no se certifica estructura interna,
contenido, autenticidad, pago o legalización. La compensación elimina archivos de un
rollback conocido; falta conciliación ante caída abrupta entre archivos y commit.
H-CU00-01 y la entrega de eventos siguen pendientes.

Pruebas: `mvn -pl expedientes-service -am verify` desde la raíz backend.
El test PresentarSolicitudTest incluye fallo controlado de persistencia, retirada
de archivos, idempotencia, política y protección de rutas. La integración real usa
PostgreSQL Docker y cuentas técnicas temporales. Los JSON de evidencia no guardan secretos.

TA_2 contiene ficha, reglas, flujos, criterios, trazabilidad, resultados y tres
diagramas del incremento (caso de uso, secuencia y clases), manteniendo los cinco contextos.
