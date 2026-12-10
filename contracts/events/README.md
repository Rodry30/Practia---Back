# Contratos preliminares

Los JSON Schema definen el sobre, no el payload definitivo. Versionar los contratos
cuando se implementen productores y consumidores. No compartir clases de dominio.
Los eventos van a `practia.events`; el trabajo `analisis-solicitado` va a
`practia.jobs` con routing key `analisis.solicitado.v1`.
No publicar contenido de mensajes ni informes completos en eventos de aviso.
