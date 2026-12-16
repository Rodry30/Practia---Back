# Numeración interna y titular del trámite

## Comportamiento
Cada Escuela tiene una serie estable y un correlativo propio por año (zona horaria America/Lima): `SIS-2026-000001`, `AMB-2026-000001`, `ETEL-2026-000001`, `MEC-2026-000001` y `ADM-2026-000001`. Las Escuelas que se agreguen reciben automáticamente una serie `EPn`, independiente de las demás. La serie se conserva aunque cambie el nombre de la Escuela.

El número identifica el expediente y el informe asociado durante todo el trámite. Las subsanaciones conservan ese número y se distinguen por versión. Los UUID siguen siendo claves técnicas y destinos de enlaces; la interfaz muestra el número y el nombre del estudiante, sin sustituir claves ni modificar relaciones. El número oficial de la constancia se registra aparte y conserva su significado y valor.

Los expedientes existentes se numeran por Escuela y año, en orden de fecha de presentación y UUID como desempate. Su referencia anterior queda en `expediente.numero_anterior`. La migración mantiene las mismas filas, UUID, archivos, relaciones, historial y estados. Antes de aplicarla se guardó un respaldo local de las referencias para comprobar esta correspondencia; no se incorpora información personal de ese respaldo al repositorio.

## Consistencia
BC02 administra `serie_tramite_escuela` y `correlativo_tramite_escuela`. El incremento usa una operación atómica `INSERT ... ON CONFLICT DO UPDATE ... RETURNING` dentro de la transacción de presentación. Los envíos simultáneos no comparten correlativo. Un reintento idempotente encuentra el expediente previo antes de consumir otro número. La restricción única del número del expediente permanece vigente.

## Referencia visible
Un componente común muestra número y titular. Se integra en las bandejas y detalles de Secretaría, Comisión, docente, seguimiento del estudiante, cargo de solicitud, observaciones, subsanaciones, validaciones, emisión y consulta de constancias y chat. El asistente IA utiliza la bandeja y revisión docente con la misma referencia. Las fechas, versiones y nombres de archivos conservan sus campos respectivos. La administración muestra el nombre de Escuela, en lugar de su UUID, también al operar como otro usuario.

Las consultas se agrupan en lotes de hasta 50 expedientes y se reutilizan durante dos minutos por token de sesión, evitando solicitar lo mismo en cada bloque del formulario. Un cambio de sesión o contexto descarta la caché; una respuesta tardía no actualiza el contexto nuevo. No se usan nombres ni números inventados al fallar la consulta: se muestra un aviso para reintentar.

## Autorización y datos
POST `/api/expedientes/referencias` es una consulta de lectura autenticada. Retorna solo referencias autorizadas: estudiante titular y su Escuela; Secretaría de la misma Escuela; Comisión de la misma Escuela con expediente derivado; docente asignado con informe recibido; Administrador global. Una referencia ajena se omite de la respuesta sin confirmar su existencia.

BC02 solicita los nombres actuales en lote a BC01 (`/api/auth/estudiantes/nombres`) reenviando el token del actor. BC01 limita los nombres por Escuela y, para el estudiante, a su propia cuenta. Para el docente, BC02 comprueba previamente en BC03 `/api/evaluacion/docente/expedientes/{id}/referencia-acceso`, que debe autorizar su asignación y recepción. Estas consultas no otorgan acceso a documentos ni modifican permisos del flujo.

No hay consultas cruzadas a las bases de otros contextos ni un nuevo microservicio. Las respuestas usan `Cache-Control: no-store`; la reutilización breve en memoria del frontend se limita a la sesión vigente.

## Ajuste de arranque relacionado
La carga demo ya no vuelve a crear una cuenta por un correo de demostración que haya sido renombrado. Si el rol ya tiene cuentas en la Escuela, respeta esos registros, incluso si están deshabilitados. Para Administrador respeta una cuenta administradora existente en cualquier Escuela. Esto evita que un reinicio intente insertar otra Secretaría habilitada e infrinja la exclusividad confirmada para el proceso. No se cambian contraseñas ni se reactivan responsables históricos.

## Documentación y diagramas posteriores
No se modifica TA_2.

- CU02: generación de correlativo escolar/anual en la transacción; el recibo muestra número y titular. Reintentar el mismo envío conserva el número.
- CU03 y bandejas: identificar el caso por número y nombre; conservar versiones y estado como información independiente.
- CU04/CU18: una nueva versión no genera otro expediente ni otro correlativo.
- CU19: lista y cabecera del chat identifican número y estudiante, con el archivo como información secundaria.
- Clases de BC02: relación entre Escuela (referencia externa), serie y contador anual; Expediente tiene `numero` y `numeroAnterior`. Restricciones únicas de serie y contador por Escuela/año. Las claves UUID se mantienen.
- Secuencia de lectura: frontend agrupa referencias; BC02 verifica alcance del actor; consulta nombres de BC01 y, cuando corresponde, autorización del docente en BC03. Separar esta proyección de lectura de las transacciones del trámite.
- C4/contextos: conservar los cinco contextos; documentar las consultas autenticadas BC02 → BC01 y BC02 → BC03 para la proyección de referencia.
- Bocetos: número y titular en lugar de UUID; número oficial de constancia y versión del informe separados del número interno.

## Verificación esencial
Compilación de Identidad, Expedientes y Evaluación correcta. Las 14 pruebas de presentación pasaron, con comprobaciones de Escuela en el número y de que un reintento no solicita otro correlativo. Compilación Angular y navegación por roles correctas. El resultado de la comprobación HTTP se conserva junto a este detalle. Los formularios se compilaron; no se afirman comprobaciones visuales autenticadas que no se hayan realizado.

La comprobación HTTP terminó con siete grupos de verificaciones correctas: migración, nombres de los trámites existentes, envíos concurrentes, correlativo independiente, idempotencia y permisos positivos/negativos. Se retiraron las Escuelas, cuentas, expedientes y archivos temporales; solo se conservan las marcas técnicas de deduplicación para impedir que un mensaje de prueba tardío recree un aviso. Ver resultado-http.json.
