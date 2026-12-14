# CU19 — Intercambiar mensajes sobre el informe

Implementado el 13/12/2026. Actores: Estudiante titular y docente calificador asignado.
Contexto responsable: BC03 Evaluación de Informes, que ya incluye comunicación.
TA_2 no se modifica; ficha, trazabilidad y diagramas pendientes se conservan aquí.

## Propósito y alcance

Permitir coordinación privada sobre el informe sin sustituir las observaciones,
formalizaciones o comunicaciones oficiales. El chat se habilita desde el envío inicial
de CU11. Una conversación por informe, conservada entre versiones y correcciones,
sin cambiar docente, estado, versiones, requisitos o historial académico.

Se implementan mensajes de texto inmutables, lista de conversaciones disponibles,
historial paginado, consultas incrementales y reintento seguro de envío. No incluye
adjuntos, edición/borrado, confirmación de lectura, presencia, WebSocket o correo.
La conversación permanece accesible a sus participantes después de validar el informe;
no se agrega una política de cierre por emisión, que pertenece a BC02.

## Acceso en la aplicación

- Menú y tarjeta Conversaciones, visibles a ESTUDIANTE y DOCENTE; /chat y /chat/{expedienteId}.
- Estudiante: seguimiento CU03 → Conversar con mi docente cuando el informe fue enviado.
- Docente: Revisar informe → Abrir conversaciones de mis informes → elegir expediente.
- Bandeja con nombre del archivo inicial, docente y expediente. No se dispone de un
  nombre de estudiante en BC03; se identifica como estudiante titular del expediente.
- Pantalla con mensajes propios/recibidos, fecha, carga de anteriores y envío de texto.
  Las referencias de archivo corresponden al envío inicial; el chat pertenece al informe
  completo, no solo a esa versión.

## Reglas de negocio y seguridad

1. Sesión ESTUDIANTE o DOCENTE con Escuela válida. Secretaría/Comisión no participan.
2. Para estudiante: i.estudiante_id coincide con el JWT; para docente: i.docente_id
   coincide con el JWT y con la asignación. En ambos casos coincide la Escuela.
3. Debe existir el envío inicial al docente, no basta con haberlo asignado en CU10.
4. El remitente procede del JWT; la petición no permite elegir participante ni conversación.
5. Texto sin espacios exteriores, no vacío, hasta 2000 unidades de longitud Java/JS.
   Se rechazan controles salvo saltos de línea y tabulación. Angular interpola texto;
   no interpreta contenido como HTML ni crea enlaces automáticos.
6. MensajeId UUID generado por el cliente: misma cuenta, informe, texto e ID recuperan
   el mensaje existente. Otro texto/remitente/informe con ese ID produce 409.
7. No hay operaciones de edición ni eliminación de mensajes expuestas al usuario.
8. Los mensajes se almacenan en PostgreSQL BC03; no ocupan el volumen de PDF.
9. Respuestas no-store, sin IDs de participantes o rutas privadas en el DTO público.
   Se expone rol del remitente y propio según la cuenta que consulta.

## Flujo principal

1. Participante abre Conversaciones y selecciona un informe enviado en CU11.
2. GET valida propiedad/Escuela/envío y devuelve los últimos 50 mensajes ordenados.
   Antes del primer envío devuelve lista vacía; leer no crea conversación ni mensajes.
3. Escribe texto y confirma Enviar. Angular conserva un mensajeId mientras no hay cargo.
4. Backend valida contenido, inicia TX local y toma el bloqueo del expediente/Escuela.
5. Revalida participación, recupera un replay o crea una conversación si no existe,
   inserta el mensaje y el evento MensajeInformeEnviado en outbox, y confirma la TX.
6. Devuelve 201 para nuevo y 200 para replay. El frontend vuelve a consultar desde su
   último cursor conocido; no adelanta el cursor solo con el cargo del POST.
7. El otro participante consulta los mensajes nuevos y ve la respuesta.

Si la persistencia falla, conversación/mensaje/outbox se revierten juntos. Las escrituras
se serializan con el mismo bloqueo de expediente que usa el contexto. La secuencia se
asigna dentro de ese bloqueo para que un mensaje posterior de esa conversación no
pueda confirmar antes que uno de menor secuencia. No se usa fecha/UUID como cursor.
Los eventos quedan pendientes; no se afirma notificación externa entregada.

## Historial, actualización y fallos

GET sin cursor devuelve últimos 50; antes=N devuelve hasta 50 anteriores; despues=N
devuelve hasta 50 nuevos en orden ascendente. hayMas indica si quedan registros en la
dirección consultada. Los cursores son excluyentes y pertenecen a la consulta de un
informe autorizado; conocer una secuencia no permite consultar mensajes ajenos.
La API ordena por secuencia y Angular mezcla sin duplicados por ID.

El frontend consulta novedades cada 8 segundos solo con conversación abierta y pestaña
visible. No inicia otra consulta incremental mientras una está en curso; si hay más
de 50 nuevos, continúa por lotes. Al destruir la pantalla cancela suscripciones.
La lista de conversaciones se actualiza manualmente; no se incluye contador de no leídos.

Error de conexión o 5xx al enviar: texto e identificador se conservan y se bloquea la
edición para reintentar exactamente el mismo mensaje. El borrador permanece en memoria
mientras la pantalla siga abierta; no se promete recuperarlo tras navegar/recargar.
Un fallo al actualizar muestra aviso y mantiene los mensajes ya cargados.

401 sin sesión; 403 otro rol; 404 fuera de ámbito o antes de envío; 400 para texto,
cursores/paginación inválidos; 409 ID utilizado con otros datos; 503 persistencia no disponible.
La lista usa página 0..10000 y tamaño 1..50, con 20 por defecto en la interfaz.

## Contratos y componentes

| Método | Ruta | Resultado |
|---|---|---|
| GET | /api/evaluacion/chat?pagina=0&tamanio=20 | Conversaciones autorizadas, incluso sin mensajes |
| GET | /api/evaluacion/chat/expedientes/{id} | Últimos 50 mensajes y metadatos |
| GET | Misma ruta ?despues=N o ?antes=N | Mensajes posteriores o anteriores |
| POST | /api/evaluacion/chat/expedientes/{id}/mensajes | JSON mensajeId, contenido; cargo nuevo/replay |

Historial: conversacion, mensajes, hayMas. Mensaje: id, secuencia, contenido, fecha,
propio y rolRemitente. La secuencia es global en la tabla, pero el acceso y la consulta
siempre se restringen a la conversación; no se exige que los números sean consecutivos.

ChatInformeController → ChatInformeUseCase → ChatInformePort/JdbcChatInformeAdapter.
TX local BC03 y tablas conversacion/mensaje existentes. V11 añade secuencia identity,
unicidad, validación de longitud y el índice conversación/secuencia. Antes de migrar
se verificó que la tabla de mensajes estaba vacía; la migración se aplicó en Docker.
Angular ChatService y ChatComponent, chatGuard y menú por roles. Mismos Gateway,
evaluacion-service y PostgreSQL; sin nuevo microservicio, base, almacenamiento o puerto.

## Trazabilidad y pruebas esenciales

| Requisito | Diseño | Evidencia |
|---|---|---|
| Chat privado por informe | Propiedad/rol/Escuela/asignación/envío | Unitaria ajeno + HTTP otros roles/cuentas/Escuela y antes CU11 |
| Texto válido sin sustituir revisión | Validación + mensajes separados | Unitaria texto + HTTP vacío/exceso/controles y estado intacto |
| Evitar mensajes duplicados | ID cliente, bloqueo y TX | Unitaria replay + HTTP simultáneos 201/200 y conflictos |
| Historial recuperable | Secuencia, lotes de 50, cursores | Unitaria límite/orden + HTTP después/antes/perspectiva |
| Mensaje/evento atómicos | TransactionTemplate y outbox | Unitaria rollback + HTTP una conversación, 2 mensajes, 2 eventos |
| Conversación en portal | Angular, guard y actualización periódica | Compilación de producción y contratos HTTP |

5 pruebas unitarias y 13 escenarios HTTP correctos. Java 21 y Angular producción
compilados en Docker. Sin regresión completa ni prueba visual/polling en navegador.
La prueba HTTP de cursores usa dos mensajes; el límite de 50 se verifica unitariamente.
La fixture y una cuenta ajena se retiraron con respaldo de sus datos y 7 PDF del flujo
previo. CU19 no creó PDF. No se enviaron correos ni se publicaron eventos.
Evidencia en 2026-12-13/. El siguiente incremento es CU20/CU21, análisis preliminar IA,
seguido de CU22, incorporación de hallazgos a la revisión del docente.

## Diagramas

Instrucciones en ../../diagramas-pendientes.md, sección CU19. Mantener el estilo de
ARCHIVOS PRACTIA y los cinco contextos originales al generar las imágenes después.
