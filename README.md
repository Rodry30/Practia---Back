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

Implementados los casos del flujo de solicitud, evaluación, subsanación, emisión y
descarga, incluido seguimiento CU03. Estado vigente: [catálogo CU](docs/estado-casos-de-uso.md).
Disponibles CU19 chat privado y CU20–CU22 revisión IA versionada. IA real pendiente de clave/modelo. Pendiente: publicación Outbox, consumo idempotente,
entrega de notificaciones y política de reintentos. Los módulos pendientes son una base.
No se consumen ni descartan trabajos con un consumidor ficticio.

Las referencias entre contextos usan UUID; no hay claves foráneas entre bases.
El único volumen de archivos separa expedientes e informes por subdirectorios.
La IA no tiene acceso directo al volumen. Existe adaptador real OpenAI configurable; su activación requiere clave y modelo. No se hicieron llamadas reales durante las pruebas.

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

## CU01 — Consultar requisitos y formatos

Implementado: catálogo por Escuela del JWT, acceso exclusivo de ESTUDIANTE y
descarga autenticada de formatos publicados. Incluye migración V2 y adaptadores
JDBC y de archivos. El catálogo demo es BORRADOR, con seis referencias del BPMN;
Secretaría debe confirmar requisitos y proporcionar los formatos oficiales.
Evidencias y límites: [CU01](docs/casos-de-uso/CU01/README.md).
Verificado: 10 pruebas unitarias, 15 HTTP y cuatro comprobaciones de interfaz.

## CU02 — Presentar solicitud de constancia

Implementado: seis PDFs obligatorios (CU17), cargo PRESENTADO, descarga propia,
aislamiento por titular/Escuela e idempotencia. Se conserva un volumen privado.
La revisión por Secretaría y la entrega del evento siguen pendientes.
Consulta [CU02: contrato, reglas, pruebas y límites](docs/casos-de-uso/CU02/README.md).

## CU06 — Revisar requisitos

CU06 permite a Secretaría listar expedientes de su Escuela, recuperar documentos y
finalizar una revisión administrativa con conformidad o rechazo motivado. La revisión
es inmutable y guarda auditoría. Véase docs/casos-de-uso/CU06/README.md; instrucciones
de diagramación futura en docs/diagramas-pendientes.md. CU07 y CU08 pendientes.

## CU07 — Derivar expediente a la Comisión

CU07 deriva expedientes conformes a la Comisión de la misma Escuela, con control de
versión, idempotencia e historial. Incluye consulta y descarga por Comisión. Detalles
en docs/casos-de-uso/CU07/README.md; instrucciones de figuras en docs/diagramas-pendientes.md.
Se conserva el outbox pendiente de publicación. CU10 será el siguiente incremento.

## CU10 — Asignar docente calificador

CU10 registra en Evaluación al docente calificador de un expediente derivado, validando
por API el expediente y al docente activo de la misma Escuela. Incluye directorio
de docentes para Comisión. Detalles en docs/casos-de-uso/CU10/README.md e instrucciones
de diagramas en docs/diagramas-pendientes.md. CU11 y la entrega de avisos pendientes.


## CU11 — Derivar informe al docente asignado

La Comisión envía el primer entregable RQ-03 al docente asignado sin volver a adjuntarlo.
El docente lo recibe en /docente/informes y puede descargar el PDF original.
RQ-03 ahora se denomina Informe de prácticas (primer entregable); la estructura
es REF-01, material de consulta, no un adjunto. Cinco unitarias y doce comprobaciones
HTTP esenciales correctas; contenedores actualizados. Documentación y diagramas
pendientes: Practia - Back/docs/casos-de-uso/CU11 y docs/diagramas-pendientes.md.


## CU14 — Revisar informe y registrar observaciones

Docente: Evaluaciones → Revisar informe. Permite descargar el original, registrar un
resumen y adjuntar un PDF con observaciones firmadas declaradas (10 MB). Se conserva
el original; la Comisión consulta la evidencia para CU12. Estado OBSERVADO_DOCENTE;
la autenticidad de la firma no se certifica automáticamente. Cinco unitarias y diez
HTTP esenciales correctas; contenedores actualizados. Detalle y diagramas pendientes:
Practia - Back/docs/casos-de-uso/CU14 y docs/diagramas-pendientes.md.


## CU12 — Formalizar observaciones por la Comisión

Comisión: abrir expediente → Revisión del informe → Formalización. Ratifica la revisión
del docente y su PDF, con nota administrativa opcional, responsable y fecha. Preserva
ambos archivos y cambia el informe a OBSERVACIONES_FORMALIZADAS; la comunicación al
estudiante corresponde al siguiente CU08. Cinco unitarias y diez HTTP esenciales
correctas; contenedores actualizados. Detalle: Practia - Back/docs/casos-de-uso/CU12.
Instrucciones de diagramas: docs/diagramas-pendientes.md. TA_2 no se modifica.


## CU08 — Comunicar observaciones

Secretaría: Comunicar observaciones → pendientes/comunicadas. Estudiante: Mis observaciones.
La comunicación pone el texto y PDF formalizados a disposición del titular en Practia;
conserva originales, responsable y fecha, con reintento sin duplicados. Correo pendiente.
Cinco unitarias y ocho escenarios HTTP esenciales correctos; Docker actualizado.
Detalle: Practia - Back/docs/casos-de-uso/CU08. Diagramas: docs/diagramas-pendientes.md.
TA_2 sin cambios. Siguiente caso: CU04/CU18 Subsanar informe.


## CU04/CU18 — Subsanar informe

Estudiante: Mis observaciones → Subsanar el informe. Envía solo un PDF corregido
(hasta 10 MB), conserva los documentos y el docente, con cargo e historial de versiones.
Secretaría consulta la nueva versión en la bandeja Comunicadas. Estado SUBSANACION_PRESENTADA,
pendiente de remisión Secretaría → Comisión → mismo docente conforme al BPMN. Cinco
unitarias y nueve escenarios HTTP esenciales correctos; Docker actualizado. Detalle:
Practia - Back/docs/casos-de-uso/CU04-CU18. Diagramas: docs/diagramas-pendientes.md. TA_2 sin cambios.


## CU07/CU11 — Remitir informe corregido

Secretaría y Comisión tienen Correcciones pendientes para remitir cada versión al
siguiente actor, conservando el docente. Tras la segunda remisión, Evaluaciones abre
la última versión entregada y conserva las anteriores. Se verificaron dos ciclos:
v1 observada, v2 remitida y revisada, v3 remitida; 5 unitarias y 10 HTTP esenciales
correctos. Docker actualizado. Detalle: Practia - Back/docs/casos-de-uso/CU07-CU11-remisiones.
Diagramas: docs/diagramas-pendientes.md. TA_2 sin cambios. Siguiente caso: CU16 conformidad.


## CU16 — Conformidad del docente

Evaluaciones → Revisar informe → Dar conformidad. Se confirma la última versión
entregada y un comentario opcional, sin PDF adicional; queda CONFORME_DOCENTE,
pendiente de validación CU13. Los originales y resultados previos se conservan.
Cinco unitarias y diez escenarios HTTP esenciales correctos; Docker actualizado.
Detalle: Practia - Back/docs/casos-de-uso/CU16. Diagramas: docs/diagramas-pendientes.md.
TA_2 sin cambios. Siguiente caso: CU13 y luego CU09.


## CU13 — Validación de Comisión

Comisión: Validar informes → revisar conformidad y adjuntar informe firmado (10 MB).
Conserva el original y deja INFORME_VALIDADO; Secretaría consulta Informes validados
y descarga el firmado para continuar CU09. Firmas declaradas, sin certificación automática.
Cinco unitarias y diez HTTP esenciales correctos; Docker actualizado. Detalle:
Practia - Back/docs/casos-de-uso/CU13. Diagramas: docs/diagramas-pendientes.md. TA_2 sin cambios.


### CU09 — Emisión de constancia

Secretaría registra el número oficial y adjunta el PDF definitivo desde Informes validados.
La sección Constancias permite consultar y descargar lo emitido. Requiere requisitos conformes
y validación de Comisión; conserva documentos, versiones y docente. Descarga del estudiante
(CU05) pendiente. Detalle, evidencia e instrucciones de diagramas: backend docs/casos-de-uso/CU09/.
TA_2 no fue modificado.


### CU05 — Mis constancias

El estudiante consulta y descarga sus constancias emitidas desde /constancias y el
cargo de su solicitud. Acceso por titular y Escuela, PDF íntegro y privado, sin
alterar documentos, versiones o la emisión. Sin servicios ni almacenamiento nuevos.
Detalle, pruebas e instrucciones de diagramas en backend docs/casos-de-uso/CU05/.
TA_2 sin cambios. La descarga de estudiante indicada como pendiente en CU09 ya está implementada.


### CU03 — Mis solicitudes y seguimiento

El estudiante abre Expedientes → Mis solicitudes para consultar estado, revisión de
requisitos, docente, observaciones comunicadas e historial administrativo y académico.
Acceso por titular/Escuela; consultas sin mutaciones. Ruta /mis-solicitudes.
Detalle y evidencia en backend docs/casos-de-uso/CU03/. Estado actualizado de todos
los CU en backend docs/estado-casos-de-uso.md. Restan CU19 y CU20–CU22. TA_2 sin cambios.


### CU19 — Chat privado sobre el informe

Estudiante y docente asignado pueden intercambiar texto desde Conversaciones (/chat)
después del envío CU11. Historial con anteriores/novedades, actualización periódica
cada 8 segundos en pantalla visible y reintentos sin duplicar mensajes. Solo participantes
de la misma Escuela; las observaciones formales se mantienen en Revisión. Texto en
PostgreSQL BC03, sin archivos nuevos. Detalle y evidencia: backend docs/casos-de-uso/CU19/.
Diagramas registrados para después; TA_2 sin cambios. Quedan CU20–CU22 y notificaciones.


### CU23 — Gestión de usuarios del personal

ADMINISTRADOR gestiona cuentas de Secretaría/Comisión/Docente de todas las Escuelas
en /admin/usuarios. Crear/editar datos, activar/desactivar y restablecer contraseña.
Casilla Pedir cambiar contraseña al iniciar sesión marcada por defecto y desmarcable;
si está activa debe completarse /cambiar-clave antes de las funciones. Los cambios de
acceso invalidan los JWT anteriores mediante versión y verificación viva del Gateway.
No crea estudiantes ni concede permisos académicos al Administrador. CU24 pendiente.
Demo local: administrador@practia.local con DEMO_PASSWORD del .env, sin exponerla aquí.
Producción: bootstrap explícito, documentado en backend docs/casos-de-uso/CU23/.
Detalle, evidencia e instrucciones guardados; TA_2 sin cambios.


### CU24 y acceso global del Administrador

Registro público /registro desde Login: nombre, Escuela y contraseña propia; el backend
acepta únicamente dominio exacto @untels.edu.pe y fija el rol ESTUDIANTE. No verifica
propiedad del buzón por correo. El Administrador puede operar todos los CU implementados
mediante /admin/operar, seleccionando usuario/Escuela con contexto firmado y auditado,
aviso visible y retorno a su cuenta. Esta ampliación sustituye su restricción académica
inicial. Detalle/pruebas: backend docs/casos-de-uso/CU24/ y CU23/OPERACION-GLOBAL.md.
Diagramas pendientes guardados; TA_2 sin cambios. Quedan CU20–CU22 de IA.


### Requisitos vigentes: cinco adjuntos

La Guía de la Comisión (RQ-04) fue retirada del formulario y de la página de requisitos.
Se adjuntan RQ-01/02/03/05/06; estructura REF-01 como consulta. Documentos históricos
conservados. Detalle/evidencia en backend docs/ajustes/retirar-guia-comision/.


### CU20/CU21/CU22 — Asistente IA por versión

Docente → Asistente de revisión o Revisar informe → Primera revisión con IA. Solicitud,
estados/resultados, selección y texto adaptado; la revisión formal conserva procedencia
de hallazgos cuando el docente la registra con su PDF firmado. Sin aprobación automática.
Proveedor real Gemini configurable, clave pendiente: GEMINI_API_KEY (modelo GEMINI_MODEL).
Configuración: docs/casos-de-uso/CU20-CU21-CU22/GEMINI.md
en .env del backend y recrear asistencia-ia-service. Sin resultados simulados como reales.
Detalle, activación, límites, pruebas y diagramas: backend docs/casos-de-uso/CU20-CU21-CU22/.
8 unitarias,16 HTTP y1 worker aislado; cero llamadas externas. TA_2 sin cambios.

## Carga automática de las cuentas iniciales

Docker Compose habilita la carga automática del listado local de nueve cuentas durante el primer inicio de Identidad. Usa DEMO_PASSWORD y exige cambiarla al ingresar. Una marca persistente en inicializacion_usuarios evita repetir la carga y conserva las contraseñas, habilitación y cambios posteriores.

```powershell
docker compose up -d --build
```

En otra máquina, copia también infrastructure/postgres/seeds/usuarios-actuales.local.json antes del primer arranque. INITIAL_USERS_ENABLED=false permite desactivar esta modalidad. Detalle y diagramas pendientes: [carga automática de usuarios](docs/ajustes/carga-usuarios-automatica/README.md).

El script manual de restablecimiento sigue disponible por separado; no se ejecuta en cada arranque. Consulta [sus instrucciones](infrastructure/postgres/seeds/README.md).
