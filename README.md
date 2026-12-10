# Practia — Backend

Estructura inicial ejecutable del sistema de gestión de prácticas preprofesionales.
Proyecto independiente de `Practia - front`: no necesita su código ni sus archivos
para compilar, ejecutar o desplegarse.

## Stack

- Java 21, Spring Boot 4.0.10 y Spring Cloud 2025.1.5.
- Maven, Spring Security, JWT RS256, Spring Data JPA y Flyway.
- PostgreSQL 17: cinco bases y usuarios independientes en una instancia.
- RabbitMQ: topología de eventos, trabajos de IA y colas de errores.
- Docker Compose v2 con soporte de subdirectorios de volúmenes.

## Inicio local con Docker

Se ha generado un `.env` local con contraseñas aleatorias. No subirlo a Git.
Si clonas el proyecto sin ese archivo, ejecuta `./scripts/setup-env.ps1`.

```powershell
docker compose up -d --build
docker compose ps
docker compose logs -f api-gateway identidad-service
```

Gateway: `http://localhost:8080`. Salud: `GET /actuator/health`.
El primer arranque tarda por descargas de imágenes, compilación y migraciones.
PostgreSQL y RabbitMQ no publican puertos al host.

Para detener sin eliminar datos: `docker compose down`.
Los volúmenes conservan las bases, los archivos y las claves de firma.
No eliminar volúmenes si necesitas conservar esa información.

## Cuentas de demostración

Con `DEMO_ENABLED=true`, el primer inicio crea estas cuentas:

| Correo | Rol |
|---|---|
| estudiante@practia.local | ESTUDIANTE |
| secretaria@practia.local | SECRETARIA |
| comision@practia.local | COMISION |
| docente@practia.local | DOCENTE |

La contraseña está en `DEMO_PASSWORD` dentro del `.env` local.
No hay contraseñas fijas en el repositorio. Cambiar DEMO_PASSWORD después del primer
arranque no modifica usuarios existentes. Desactivar DEMO_ENABLED evita crear
nuevos usuarios demo, pero no elimina los ya creados.

## API disponible

| Método | Ruta | Acceso |
|---|---|---|
| POST | /api/auth/login | Público; email y password |
| GET | /api/auth/jwks.json | Público; solo claves públicas |
| GET | /api/auth/me | JWT válido |
| GET | /api/identidad/estado | JWT válido |
| GET | /api/expedientes/estado | JWT válido |
| GET | /api/evaluacion/estado | JWT válido |
| GET | /api/notificaciones/estado | JWT válido |

Asistencia IA tiene `/api/asistencia-ia/estado` solo en la red interna. El Gateway
no publica ese servicio: Evaluación será quien coordine sus operaciones.

```powershell
$credenciales = @{ email = 'estudiante@practia.local'; password = '<DEMO_PASSWORD>' } | ConvertTo-Json
$sesion = Invoke-RestMethod 'http://localhost:8080/api/auth/login' -Method Post -ContentType 'application/json' -Body $credenciales
Invoke-RestMethod 'http://localhost:8080/api/auth/me' -Headers @{Authorization="Bearer $($sesion.accessToken)"}
```

Los JWT expiran en 30 minutos por defecto. No se implementan renovación,
recuperación de contraseña ni registro público en esta primera estructura.

## Organización de cada contexto DDD

```text
domain/          Modelo, reglas, eventos y contratos de repositorio
application/     Casos de uso, DTO y puertos
infrastructure/  PostgreSQL, seguridad, RabbitMQ y adaptadores externos
interfaces/rest/ Controladores y contratos HTTP
```

Cada microservicio tiene su Dockerfile, pom.xml, configuración y migraciones.
El pom raíz agrupa la compilación; no crea una aplicación única ni comparte
entidades de dominio entre servicios. Los repositorios JPA pertenecen a cada BC.

La autenticación inicial utiliza un repositorio JPA directamente desde el caso de
uso de login; al extender el dominio de Identidad, extraer el puerto correspondiente.

## Implementado y pendiente

Disponible: aplicaciones arrancables, login local con bcrypt, JWT y JWKS, validación
de tokens en Gateway y APIs, CORS configurable, migraciones iniciales, topología
RabbitMQ, adaptador de IA simulado, volúmenes persistentes y pruebas unitarias.

Pendiente: casos de negocio de expedientes, constancias y evaluación; envío y
consulta de mensajes; consulta periódica del chat; autorización por participante y
Escuela; APIs de análisis; worker de IA; publicación Outbox, consumo idempotente y
política de reintentos. Las tablas y carpetas son una base para desarrollarlos.
No se consumen ni descartan trabajos con un consumidor ficticio.

Las referencias entre contextos usan UUID; no hay claves foráneas entre bases.
El único volumen de archivos separa expedientes e informes por subdirectorios.
La IA no tiene acceso directo al volumen. No se usa un proveedor de IA real.

## Compilación y pruebas sin Docker

Requiere JDK 21 o posterior. El wrapper descarga Maven al primer uso.

```powershell
.\mvnw.cmd verify
```

Para ejecutar un servicio fuera de Compose debes proporcionar sus variables de
conexión a PostgreSQL y RabbitMQ. El JDK 8 no es compatible con este proyecto.

## Despliegue del backend en una VM

La base está orientada a contenedores persistentes en una VM Linux, por ejemplo
EC2. EC2 ejecuta máquinas virtuales; Docker ejecuta los contenedores dentro de ella.
No contiene un adaptador para AWS Lambda.

1. Instalar Docker Engine y Compose y copiar solo este proyecto.
2. Generar `.env` con credenciales propias y definir `CORS_ALLOWED_ORIGINS` con
   el origen HTTPS exacto del frontend, sin barra final; separar varios con coma.
3. Desactivar demos y preparar usuarios propios antes de exponer el sistema.
   Para un entorno nuevo de producción, usar volúmenes nuevos sin cuentas demo.
4. Mantener `GATEWAY_BIND_ADDRESS=127.0.0.1` si el proxy HTTPS está en la misma VM.
   Si el proxy o balanceador necesita acceso por red, configurar la interfaz y el
   firewall correspondientes; publicar únicamente el Gateway.
5. Terminar TLS en un proxy o balanceador y dirigirlo al Gateway en el puerto 8080.
6. Ejecutar `docker compose up -d --build`; comprobar salud, login y CORS.
7. Configurar respaldos de PostgreSQL, archivos y claves de identidad.

App Service u otra plataforma de contenedores requerirá adaptar redes, secretos,
volúmenes y, preferiblemente, usar PostgreSQL y RabbitMQ externos. Este Compose
no equivale a una plantilla de despliegue para todos los proveedores.

Las claves privadas solo se guardan en el volumen identity_keys. Para producción
con varias réplicas debe utilizarse una gestión de claves y rotación apropiadas.
Configurar límites de intentos de login y monitoreo en el acceso público.

Las versiones se fijaron consultando los registros oficiales. Referencias:
[Spring Cloud](https://spring.io/projects/spring-cloud/) y
[Spring Boot](https://github.com/spring-projects/spring-boot/wiki).
