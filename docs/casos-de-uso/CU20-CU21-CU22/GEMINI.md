# Gemini en CU20, CU21 y CU22

## Configuración pendiente

En Practia - Back/.env (no versionado):

```dotenv
AI_PROVIDER=gemini
GEMINI_API_KEY=
GEMINI_MODEL=gemini-3.5-flash-lite
GEMINI_BASE_URL=https://generativelanguage.googleapis.com/v1beta
```

Crear la clave en https://aistudio.google.com/api-keys y completar GEMINI_API_KEY
solo en el backend. No enviarla al frontend ni incluirla en commits.
Desde la carpeta backend, después de completar la clave:

```powershell
docker compose up -d --build asistencia-ia-service
```

Gemini se selecciona aunque la clave esté vacía: la configuración devuelve
disponible=false y permite continuar manualmente. Con la clave local configurada se verificó una llamada real y un análisis completo
con Flash-Lite; ver FLASH-LITE.md. En instalaciones nuevas la clave queda pendiente. La disponibilidad depende de modelo,
país, cuenta y cuotas de AI Studio; no se activa facturación automáticamente.
El nivel gratuito puede usar contenido para mejorar productos: utilizar informes
anonimizados en demostraciones y revisar las condiciones antes de enviar datos reales.

## Implementación y trazabilidad

- CU20: BC03 conserva la autorización de docente/escuela/versión. BC05 extrae texto
  del original y encola el análisis; el worker llama a generateContent con esquema JSON.
- CU21: el resultado se valida (STOP, sin bloqueo, máximo 12 hallazgos, criterios y
  tamaños permitidos). Se conserva GEMINI/modelVersion como procedencia. La pantalla
  consulta resultados mediante el contrato existente.
- CU22: conserva la selección y edición explícitas del docente y la trazabilidad
  de hallazgos. La revisión formal aún requiere el PDF de observaciones firmadas.
- Sin cambios en documentos, roles, permisos ni decisiones formales. Los originales
  y los análisis previos conservan su proveedor registrado. Trabajos pendientes y
  reintentos no se envían a un proveedor/modelo diferente del originalmente elegido.
- Clave en cabecera x-goog-api-key, nunca en URL. Timeouts 5/90 segundos; respuesta
  limitada a 8192 tokens incluyendo razonamiento. No se registran textos ni claves
  en errores. Cuota/bloqueo/truncamiento siguen el estado FALLIDO y reintento explícito.
- OpenAI sigue disponible con AI_PROVIDER=openai, OPENAI_API_KEY, AI_MODEL y AI_BASE_URL.

## Diagramas para elaborar después (TA_2 sin cambios)

Mantener colores y estilo de diagramas anteriores. En C4 nivel 2 representar Gemini
API como sistema externo conectado únicamente con BC05 por HTTPS. En componentes,
RevisionIaPort con adaptadores Gemini/OpenAI seleccionables. En secuencia CU20 agregar
worker -> Gemini generateContent -> validación -> persistencia, alternativas clave
ausente, cuota 429, bloqueo y respuesta truncada. En CU21 mostrar proveedor/modelo.
En CU22 conservar incorporación manual y PDF firmado. No modificar mapa de contextos:
Gemini es proveedor externo detrás del adaptador de BC05, no un nuevo contexto de negocio.

## Pruebas esenciales

GeminiRevisionAdapterTest: clave ausente, contrato HTTP local con esquema y cabecera,
429, rechazo de bloqueo/truncamiento/datos inválidos y selección de adaptadores.
También se ejecutan las pruebas existentes del módulo IA. No consumen API real.
Compilación Angular para validar el aviso y consentimiento. Resultados en RESULTADOS-GEMINI.md.

Fuentes: https://aistudio.google.com/docs/structured-output y
https://generativelanguage.googleapis.com/$discovery/rest?version=v1beta


Actualización verificada: FLASH-LITE.md registra el análisis real completado y
los cinco hallazgos visibles. Las pruebas de integración iniciales sin clave son
evidencia histórica, no el estado actual del entorno local.
