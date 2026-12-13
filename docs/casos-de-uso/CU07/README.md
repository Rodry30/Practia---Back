# CU07 — Derivar expediente a la Comisión

Actor principal: Secretaría de Escuela. Destinatario: Comisión de Prácticas de la
misma Escuela como grupo, sin seleccionar ni asignar un docente. Contexto: BC-02.
Continúa CU06 y habilita la recepción del expediente para CU10 Asignar docente.

## Aplicación

- Secretaría: /secretaria/expedientes; abrir un expediente con requisitos conformes.
  Observación opcional (hasta 1000 caracteres) y botón Derivar a la Comisión.
- Comisión: /comision/expedientes; bandeja paginada, detalle de derivación, revisión
  administrativa y descarga autenticada de los seis originales. Consulta solamente.
- El cargo del estudiante refleja DERIVADO_COMISION. La consulta general CU03 sigue pendiente.

No se deriva un PRESENTADO, un RECHAZADO ni un expediente con revisión incompleta.
Se verifica la revisión conforme y la correspondencia de todas sus decisiones con
los documentos, además del estado y la versión. Destino y Escuela se determinan en
el servidor, nunca desde un selector manipulable del cliente.

## Contrato

| Método | Ruta | Acceso |
|---|---|---|
| POST | /api/expedientes/secretaria/expedientes/{id}/derivacion | SECRETARIA de la Escuela |
| GET | /api/expedientes/comision/expedientes | COMISION de la Escuela |
| GET | /api/expedientes/comision/expedientes/{id} | COMISION; expediente previamente derivado |
| GET | /api/expedientes/comision/expedientes/{id}/documentos/{documentoId} | COMISION; documento del expediente derivado |

POST JSON: derivacionId UUID, versionEsperada entera y observacion opcional.
201 registra; 200 recupera un reintento idéntico (mismo id, actor, versión y contenido
normalizado); 400 datos inválidos; 401 sin sesión; 403 otro rol; 404 otra Escuela
o recurso no disponible; 409 estado/versión/revisión inválidos, duplicados o id reutilizado.
La bandeja admite pagina desde 0 y tamanio entre 1 y 50 (20 por defecto).
La bandeja de Secretaría añade el filtro estado=DERIVADO_COMISION.

## Persistencia

V5 añade derivacion_comision: destino por Escuela, responsable, fecha, observación,
referencia a la revisión conforme y huella. Una derivación por expediente. Las claves
foráneas ligan la revisión y la Escuela al mismo expediente.
Un bloqueo FOR UPDATE serializa las peticiones. Estado DERIVADO_COMISION, versión,
derivación, historial y outbox ExpedienteDerivadoComision se confirman en una transacción
PostgreSQL. La derivación no copia ni modifica los archivos originales.

La bandeja de Comisión consulta los datos confirmados de BC-02; no depende de que
se entregue una notificación. El outbox todavía no tiene publicador/consumidor para
este flujo y no se afirma que se haya enviado un aviso. Los cinco contextos y un solo
volumen privado se conservan. Evaluación (BC-03) no recibe una versión del informe
ni un calificador hasta implementar los casos correspondientes.

## Pruebas del 13/12/2026

- Maven verify: 54 unitarias correctas; 16 nuevas CU07 y 38 anteriores.
- CU07 HTTP: 38/38; estados previos, roles, Escuela, concurrencia con igual/distinto
  identificador, rollback real por id reutilizado, recepción y descarga en Comisión.
- Regresión HTTP CU06: 36/36.
- Interfaz: seis comprobaciones correctas, incluida derivación desde navegador y
  recepción con el rol Comisión. Angular tipos y build de producción correctos.
- V5 comprobada. Tres derivaciones finales con versión 2, tres registros de historial
  y tres eventos outbox por expediente (presentación, revisión y derivación).

Cinco expedientes técnicos CU07 y tres de regresión CU06 respaldados y retirados.
Dos usuarios técnicos de otra Escuela retirados. No se modificaron expedientes
anteriores ni se enviaron notificaciones. Evidencia JSON sin tokens ni contraseñas.

Ejecutar unitarias desde la raíz backend: mvn -pl expedientes-service -am verify.
Las instrucciones de diagramas están en ../../diagramas-pendientes.md. TA_2 no se modificó.
Siguiente caso operativo: CU10 Asignar docente calificador, desde la Comisión.
