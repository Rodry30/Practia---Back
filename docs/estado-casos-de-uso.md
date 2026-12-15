# Estado actual de casos de uso — Practia

Actualizado el 15/12/2026 tras habilitar los avisos internos y verificar Gemini real. Implementado significa alcance de negocio
documentado y comprobado en cada entrega, sin implicar puesta en producción o avisos externos.
Las referencias a pendientes en entregas antiguas se conservan como registro histórico.

| CU | Funcionalidad | Estado |
|---|---|---|
| CU00 | Iniciar sesión | Implementado |
| CU01 | Consultar requisitos y formatos | Implementado; formatos oficiales pendientes de provisión |
| CU02 / CU17 | Presentar solicitud y adjuntar expediente completo | Implementado |
| CU03 | Consultar estado y observaciones | Implementado |
| CU04 / CU18 | Subsanar informe adjuntando solo nueva versión | Implementado |
| CU05 | Descargar constancia emitida | Implementado |
| CU06 | Revisar requisitos del expediente | Implementado |
| CU07 | Derivar expediente a Comisión | Implementado, incluida remisión de correcciones |
| CU08 | Comunicar observaciones al estudiante | Implementado en portal; correo pendiente |
| CU09 | Emitir y poner a disposición constancia | Implementado con número y PDF oficial aportados por Secretaría |
| CU10 | Asignar docente calificador | Implementado |
| CU11 | Derivar informe al docente asignado | Implementado, incluidas correcciones |
| CU12 | Registrar observaciones formalizadas por Comisión | Implementado |
| CU13 | Registrar validación de Comisión | Implementado |
| CU14 / CU15 | Revisar informe y registrar observaciones | Implementado con PDF de observaciones firmado declarado |
| CU16 | Registrar conformidad del informe | Implementado |
| CU19 | Intercambiar mensajes sobre el informe | Implementado: texto privado por informe |
| CU20 | Solicitar revisión preliminar con IA | Implementado; Gemini Flash-Lite verificado en entorno local |
| CU21 | Consultar análisis preliminar de IA | Implementado; estados y resultados versionados |
| CU22 | Incorporar hallazgos de IA a revisión formal | Implementado; selección humana y procedencia en revisión |
| CU23 | Gestionar cuentas de Secretaría, Comisión y Docente | Implementado; Administrador global |
| CU24 | Registrarse como estudiante | Implementado; dominio exacto @untels.edu.pe |

Total CU00–CU24: 25 con alcance principal implementado. IA real verificada con Gemini Flash-Lite; nuevas instalaciones deben configurar su clave.
CU20/CU21/CU22 implementados con adaptador real configurable; se verificó un análisis real con cinco hallazgos. Administrador opera todos los casos implementados mediante selección contextual de usuario y Escuela. Cambio de contraseña personal implementado como soporte de autenticación en CU23.

Avisos internos: implementados mediante outbox, RabbitMQ y consumo idempotente; bandeja, contador y lectura.
Complementos pendientes: correo y avisos externos, formatos oficiales, configuración de despliegue
productivo. Firmas registradas como declaración/PDF; no certificación criptográfica.
TA_2 no se modifica; figuras pendientes registradas en diagramas-pendientes.md.

Detalle transversal y diagramas de avisos: ajustes/notificaciones-internas/README.md.
