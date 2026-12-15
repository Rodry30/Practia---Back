# Pruebas esenciales Gemini — 2026-12-14

- `mvnw.cmd -B -pl asistencia-ia-service test`: BUILD SUCCESS, 11 pruebas,
  cero fallos/errores (5 existentes reales/PDF, 4 Gemini y 2 simuladas).
- `npm.cmd run build` en frontend: compilación de producción correcta.
- Servidor HTTP local: ruta generateContent, clave ficticia en cabecera, esquema
  JSON, procedencia GEMINI, respuesta válida y cuota HTTP 429.
- Falta de clave: disponible=false, sin llamada ni análisis inventado.
- Bloqueo, MAX_TOKENS, criterio inválido, JSON inválido y tamaño excesivo rechazados.
- Selección Spring de un solo adaptador Gemini/OpenAI validada.
- Sin migraciones de base de datos, cambios en PDF ni pruebas sobre informes reales.
- Clave real pendiente: no se certifica conectividad, disponibilidad de cuenta/modelo,
  calidad de sugerencias ni cuotas reales del proyecto de Google.
- Comprobación Java con JDK 25 y target release 21; imagen Docker conserva Java 21.
  No se reconstruyeron ni reiniciaron contenedores activos en esta actualización.
