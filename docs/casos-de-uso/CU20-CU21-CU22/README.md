# CU20 / CU21 / CU22 — Revisión asistida por IA

Implementado el 13/12/2026. Actor: Docente calificador asignado. Administrador puede
operar mediante su contexto de Docente. BC03 Evaluación autoriza e integra la revisión;
BC05 Asistencia IA conserva el análisis y ejecuta el proveedor. TA_2 sin cambios.

## Estado real y decisión de proveedor

Gemini es el proveedor predeterminado, con modelo configurable gemini-3.5-flash-lite.
En instalaciones nuevas la clave GEMINI_API_KEY queda pendiente; en el entorno local
ya está configurada y el análisis real con Flash-Lite se completó (ver FLASH-LITE.md). OpenAI se conserva como alternativa explícita.
BC05 depende de RevisionIaPort; los adaptadores se seleccionan por AI_PROVIDER.
No hay análisis simulado como respaldo automático cuando falta clave o falla la API.
Ver [configuración Gemini](GEMINI.md) y sus pruebas esenciales.

## Acceso y reglas comunes

Docente → Asistente de revisión, o Informes recibidos → Revisar informe → Primera revisión
con IA. Solo informe efectivamente enviado al docente, de su Escuela. Se toma la última
versión remitida al docente, no una subsanación aún sin entregar. La consulta puede
recuperar hasta 20 análisis anteriores del mismo informe; solo se incorporan hallazgos
de la versión actual pendiente de revisión.

La IA es opcional: su configuración, caída o fallo no bloquean la revisión manual ni
producen conformidad/aprobación automática. No analiza firmas ni certifica plagio.
Los criterios son generales versionados (estructura, claridad, coherencia, evidencia,
referencias), sin presentarlos como rúbrica institucional. La Guía de Comisión retirada
de requisitos no reaparece como adjunto, criterio oficial o archivo exigido al estudiante.

## CU20 — Solicitar revisión preliminar con IA

Precondiciones: sesión DOCENTE, asignación/escuela, envío existente, versión actual
PENDIENTE_REVISION sin resultado formal, proveedor con clave/modelo y confirmación de
envío del texto al proveedor. El formulario muestra consentimiento y destinatario.

1. Angular confirma versión y solicitud con analisisId UUID.
2. BC03 valida propiedad, versión y etapa; llama al contrato privado de BC05 con el JWT.
3. BC05 vuelve a consultar el informe autorizado en BC03 y descarga el PDF íntegro.
   BC03 verifica tamaño/hash del archivo original antes de entregarlo.
4. PDFBox extrae texto con marcas de página. Hasta 10 MB, 100 páginas y 100000 caracteres;
   mínimo 200 caracteres extraíbles. PDF cifrado/no extraíble/escaneado o límite se rechaza
   con 422 y orientación a revisión manual; no hay OCR ni truncamiento silencioso.
5. BC05 conserva snapshot: informe, expediente, versión/número, docente/Escuela, nombre,
   SHA-256 del PDF, criterios/prompt/modelo y texto acotado. Persiste PENDIENTE y devuelve 202.
6. Worker independiente reclama trabajo, pasa EN_PROCESO y llama al proveedor fuera de TX.
7. Valida estado completed y hasta 12 hallazgos, criterios permitidos, sugerencia hasta
   1000 y referencia hasta 200 caracteres. Refusal, salida incompleta/malformada o error
   no generan hallazgos utilizables. Guarda COMPLETADO o FALLIDO con error público genérico.

Una solicitud por versión/docente. Repetir el POST recupera el trabajo existente, sin
otra llamada al modelo; el UUID no reutilizable con otra versión produce conflicto.
Si falta clave/modelo devuelve 503, sin crear trabajo o resultado ficticio.

## Trabajo durable y reintentos

Decisión de implementación: cola durable en PostgreSQL BC05 y worker programado cada
3 segundos con FOR UPDATE SKIP LOCKED. Se reutiliza el servicio existente. RabbitMQ
permanece disponible para eventos; no se presenta un consumidor/publicador Rabbit como
implementado para estos trabajos. Esto evita guardar JWT del docente para ejecución tardía:
el worker consume el snapshot ya autorizado, nunca credenciales de usuario.

Reclamo atómico, intento_id y máximo 3 intentos. Una llamada del proveedor tiene timeout
de conexión 5s/lectura 90s. Trabajo EN_PROCESO interrumpido más de 5 minutos pasa FALLIDO;
no se reenvía automáticamente con riesgo de repetir consumo. Reintento explícito solo
con versión aún pendiente, texto disponible, menos de 3 intentos y antigüedad menor a
7 días. Conserva snapshot/modelo original; cambiar modelo de configuración requiere revisar
los trabajos previos, no reetiquetarlos como si se hubieran ejecutado con otro modelo.

Resultado se confirma solo si coincide intento_id. Hallazgos, COMPLETADO y outbox
AnalisisPreliminarCompletado en TX local. Texto de entrada se elimina al completar;
en fallo se conserva para reintento y se elimina al agotar intentos o tras 7 días.
Metadatos/hallazgos quedan como evidencia; no se almacena el PDF en BC05.
Los eventos se guardan sin publicación/correo implementados.

## CU21 — Consultar análisis preliminar

La pantalla consulta estado, errores, fecha, versión, proveedor/modelo y hallazgos.
Mientras hay PENDIENTE/EN_PROCESO consulta cada 5s con pantalla visible, sin solapar
consultas. Al destruirse se cancela la suscripción. Puede actualizar manualmente.
Versiones anteriores quedan para consulta, con aviso de que no se pueden incorporar.
Sin sugerencias no equivale a informe conforme. Las referencias de la IA se muestran
como sugeridas y requieren comprobación humana. Texto de entrada y claves no se exponen.

## CU22 — Incorporar hallazgos a revisión formal

1. Docente selecciona hallazgos de un análisis COMPLETADO de la versión actual.
2. Adapta texto hasta 4000 caracteres y confirma que los revisó; la pantalla indica
   explícitamente que usar el texto reemplaza el borrador actual.
3. BC03 recupera el análisis en BC05 y valida informe/versión/hash del PDF y pertenencia
   de los IDs seleccionados. Verifica nuevamente estado pendiente bajo bloqueo local.
4. Guarda una selección inmutable con proveedor, modelo, criterios/prompt, hash, hallazgos,
   texto adaptado y huella de reintento. Es un borrador, no un resultado académico.
5. El docente lo utiliza en el formulario de observaciones, puede editarlo y adjunta
   obligatoriamente su PDF de observaciones firmadas. Puede desvincular la selección.
6. CU14/CU15 reciben incorporacionIaId opcional. En la misma TX de revisión se vincula
   esa selección a revision_id y al resumen formal. Debe corresponder a versión/docente
   y no estar utilizada. Si no corresponde, revierte revisión y retira solo su PDF nuevo.
7. Comisión consulta la procedencia de las sugerencias efectivamente vinculadas, sin
   acceso a todo el análisis privado. Las selecciones sin registrar no se muestran allí.

Se conservan original, versiones, asignación y flujo de formalización/comunicación.
No se genera el PDF firmado ni se registra conformidad por aceptar sugerencias.
La rama CONFORME de CU16 sigue bajo confirmación manual y no incorpora automáticamente
la selección IA. La revisión formal continúa siendo responsabilidad del docente.

## API pública por Gateway (BC03)

| Método | Ruta | Función |
|---|---|---|
| GET | /api/evaluacion/docente/informes/{id}/ia | Configuración, análisis versionados y última selección |
| POST | Misma ruta | CU20: analisisId,versionId,envioConfirmado |
| POST | /api/evaluacion/docente/informes/{id}/ia/{analisis}/reintento | Reintento explícito |
| POST | /api/evaluacion/docente/informes/{id}/ia/incorporaciones | CU22: selección y texto adaptado confirmado |
| GET | /api/evaluacion/comision/expedientes/{id}/revision/ia | Procedencia vinculada a revisión formal |

BC05 expone solo dentro de Docker /api/asistencia-ia/docente/configuracion,
/informes/{id}, /analisis, /analisis/{id} y /analisis/{id}/reintento, protegidas por JWT
DOCENTE. Gateway no publica rutas de BC05. BC03 valida titularidad y consulta BC05;
BC05 autoriza el PDF de entrada consultando BC03 con el mismo JWT. No hay consultas SQL
entre bases ni claves foráneas entre contextos.

## Despliegue y activación

BC05 V2 amplía analisis_preliminar; BC03 V12 incorpora selecciones locales y vínculo
con revision/version_informe. Compose configura ASISTENCIA_IA_URL y EVALUACION_URL.
IA conecta a las redes internal y edge para alcanzar el proveedor; no publica puertos.
Gateway conserva control de sesión/Administrador de las entregas anteriores.

En .env del backend (sin compartir ni confirmar claves en Git):

    AI_PROVIDER=gemini
    GEMINI_API_KEY=<clave privada de tu proyecto>
    GEMINI_MODEL=<modelo de tu cuenta compatible con Responses y Structured Outputs>
    GEMINI_BASE_URL=https://generativelanguage.googleapis.com/v1beta

Después de completar clave y modelo:

    docker compose up -d --no-deps --force-recreate asistencia-ia-service

Volver al informe y Actualizar análisis. El docente confirma el envío antes de solicitar.
No se eligió un modelo por defecto ni se probó acceso real/cuota de una cuenta externa.
El límite de salida solicitado es 2500 tokens; la disponibilidad real depende del modelo
y cuenta configurados. No se ofrecen estimaciones de coste o garantías de exactitud.

## Trazabilidad y validación esencial

| Requisito | Implementación | Evidencia |
|---|---|---|
| Analizar versión autorizada | BC03 permiso/etapa y fuente BC05→BC03, snapshot/hash | Unitarias y HTTP ajeno/versión/hash |
| Sin clave no simular | Configuración explícita y 503 | Unitaria sin clave y HTTP sin trabajo |
| PDF real y texto acotado | PDFBox, marcas de página, límites y no OCR | Unitarias PDF válido/vacío/inválido; worker aislado |
| Procesar durable sin duplicar | Estado, intento_id, reclamo SQL, replay | Worker aislado: fallo, reintento, completado y replay |
| Resultados verificables | Gemini generateContent + JSON Schema y validación; OpenAI Responses alternativo | Contrato HTTP local, bloqueo, cuota y respuesta incompleta/inválida |
| Selección humana trazable | Snapshot BC03 + incorporación/revisión en TX | HTTP selección, replay, inválida409 con rollback y registro201 |
| Original y revisión manual conservados | Archivos separados y procedencia local | HTTP descarga original intacta y procedencia Comisión |

Validación histórica del flujo (2026-12-13; OpenAI con servidor local):
8 unitarias nuevas, 16 escenarios HTTP de aplicación y 1 flujo completo de worker
aislado correctos; compilación Java21 y Angular producción en Docker. Sin regresión
completa ni prueba visual de navegador. Cero llamadas a OpenAI real y cero consumo API.
La consulta/incorporación HTTP se probó con una fixture COMPLETADO identificada
PRUEBA_HTTP, no una respuesta real; el adaptador y worker se probaron con servidor
local, contenedor/base separados y PDF técnico generado. Se verificaron fallo controlado,
reintento explícito, una ejecución final, borrado del texto, un resultado/outbox y replay.

Se retiraron la solicitud técnica, cinco cuentas, siete PDF, análisis y selección con
respaldo sin contraseñas/hashes de cuentas. El contenedor y bases temporales del worker
también se retiraron. Los informes reales no se analizaron ni modificaron.
Evidencia en 2026-12-13/. La validación con cuenta/modelo OpenAI real queda pendiente
de credenciales, no se presenta como comprobación ya realizada.

## Diagramas pendientes

Instrucciones en ../../diagramas-pendientes.md. Se mantienen cinco contextos, un solo
volumen de PDF y decisiones finales humanas; no se modifica TA_2.

Actualización Gemini (2026-12-14): 11 pruebas del módulo IA y compilación Angular
correctas. Sin llamadas a proveedores reales. Ver RESULTADOS-GEMINI.md.
