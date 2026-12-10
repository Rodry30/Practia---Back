# Verificación inicial — 10 de diciembre de 2026

- Backend: `mvn verify` completado; los seis módulos generan sus JAR ejecutables.
- Pruebas unitarias: 4 correctas, 0 fallidas. Incluyen emisión y validación JWT, persistencia de claves, rechazo de firma ajena y credenciales inválidas, y contrato del proveedor de IA simulado.
- Gateway ejecutado temporalmente en localhost: salud UP, ruta privada sin JWT devuelve 401 y preflight CORS acepta el origen configurado.
- Frontend: `npm run build` completado en modo producción; se generó el sitio estático y se comprobó config.json.
- Ambos archivos Compose: `docker compose config --quiet` correcto.
- POM y contratos JSON: sintaxis válida.
- Entorno de verificación: JDK 25 compilando con release 21, Maven 3.9.11, Node 24.18.0. Imágenes backend configuradas con Java 21.

## Límite de la verificación

No se construyeron imágenes ni se ejecutó el conjunto Docker porque el motor de Docker Desktop no está iniciado. Quedan pendientes la verificación de migraciones contra PostgreSQL, arranque conjunto de servicios y login HTTP de extremo a extremo. El script scripts/smoke-test.ps1 está disponible para esta comprobación después de iniciar Compose.

No hay implementación completa de los casos de negocio, chat ni worker de IA. Esta entrega es la estructura inicial de la aplicación.
