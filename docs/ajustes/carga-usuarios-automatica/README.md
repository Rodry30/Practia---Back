# Carga inicial automática de usuarios

Con Docker Compose, `INITIAL_USERS_ENABLED` está habilitado por defecto. Al iniciar `identidad-service`, después de aplicar Flyway y antes de las cargas demo, se procesa el archivo local `infrastructure/postgres/seeds/usuarios-actuales.local.json`. Compose lo monta en `/app/seed` como solo lectura.

## Primera ejecución
Se crean o inicializan las nueve cuentas del listado con `DEMO_PASSWORD`, BCrypt con sal individual y `cambiar_password=true`. Se conservan los correos, roles, Escuelas y habilitación del listado. Si una cuenta ya existe por UUID o correo, se conserva su UUID de destino y se inicializa el acceso una sola vez. Una cuenta con rol o Escuela incompatibles detiene la carga para no trasladar su historial.

La carga y la marca `usuarios-actuales-v1` en `inicializacion_usuarios` se confirman en una misma transacción. Un bloqueo de PostgreSQL coordina posibles arranques simultáneos. Si falla el archivo, los datos o la contraseña inicial, se revierte todo y la marca no se registra; un arranque posterior puede reintentar.

## Arranques siguientes
La marca se consulta antes de leer el archivo o validar la contraseña inicial. La carga se omite y no restablece contraseñas, no reactiva cuentas y no cambia nombres, roles o Escuelas. Tampoco vuelve a crear un perfil eliminado. Mientras esté habilitada esta carga, los inicializadores demo y bootstrap de Administrador quedan omitidos, incluso si sus banderas están activadas.

La marca pertenece a la base de Identidad: sobrevive a reinicios y reconstrucciones de contenedores. Una base nueva representa una instalación nueva y vuelve a realizar su propia primera carga. Actualizar el JSON después de aplicar la carga no agrega ni modifica cuentas; se utiliza la gestión de usuarios del Administrador.

## Uso
Desde el backend:

```powershell
docker compose up -d --build
```

En otra máquina, copiar expresamente el JSON local antes del primer inicio: contiene nombres y correos y continúa excluido de Git. El archivo no se incorpora a la imagen. La ausencia del listado en una instalación todavía sin inicializar detiene la carga con un mensaje que indica cómo configurarlo. Puede desactivarse para otra modalidad de instalación con `INITIAL_USERS_ENABLED=false`.

El script manual `scripts/cargar-usuarios.ps1` permanece como herramienta explícita de carga/restablecimiento. Su ejecución sigue restableciendo contraseñas; no se invoca durante los reinicios automáticos. `-Validar` utiliza una copia temporal y revierte los cambios.

## Diagramas y documentación para después
No se modifica TA_2. Actualizar el despliegue de Identidad para mostrar el montaje de perfiles iniciales y la marca persistente de instalación. En la secuencia de inicio: migración, bloqueo, consulta de marca, carga o salida sin cambios, confirmación transaccional. CU01 conserva el cambio obligatorio de contraseña en el primer ingreso. La inicialización no agrega transacciones académicas ni modifica los cinco contextos DDD.

## Comprobación esencial
Dos pruebas unitarias comprueban que una marca existente evita leer archivos o generar hashes y que un fallo de lectura no escribe cuentas ni marca. La comprobación aislada de dos arranques verifica carga inicial, conservación de una contraseña y perfil modificados, conservación de una cuenta eliminada y ausencia de nuevas cuentas demo. Se contrasta la base real antes y después de la prueba; las cuentas reales no se inicializan durante esta comprobación.
