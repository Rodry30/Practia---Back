# Carga inicial de los usuarios actuales

## Carga automática de una sola ejecución

Con Docker Compose, la carga automática está habilitada por defecto y se ejecuta al iniciar Identidad. Procesa este listado una vez y confirma la marca usuarios-actuales-v1 en la base de datos. Los siguientes arranques conservan cuentas y contraseñas; no necesitan ejecutar el script manual. El JSON local debe copiarse antes de la primera puesta en marcha en otra máquina. Consulta el [detalle de la carga automática](../../../docs/ajustes/carga-usuarios-automatica/README.md).

## Herramienta manual de carga y restablecimiento

El listado local `infrastructure/postgres/seeds/usuarios-actuales.local.json` contiene los nueve perfiles existentes al preparar esta carga: UUID, correo, nombre, rol, Escuela y habilitación. No contiene contraseñas, hashes, versiones de sesión ni transacciones. Los perfiles pertenecen a dos de las cinco Escuelas iniciales.

La contraseña inicial de todas las cuentas será la configurada en `DEMO_PASSWORD` de `.env` o del entorno. El SQL genera un hash BCrypt con sal diferente por cuenta y marca `cambiar_password=true`. Las cuentas deshabilitadas siguen deshabilitadas; deberán habilitarse para ingresar. Se conservan los correos del listado: la contraseña predeterminada no sustituye el nombre de usuario.

Desde la carpeta del backend, con PowerShell:

```powershell
# Comprobar la carga sobre una copia temporal de las cuentas, sin alterar las reales.
.\scripts\cargar-usuarios.ps1 -Validar

# Aplicar la carga de usuarios.
.\scripts\cargar-usuarios.ps1
```

Primero deben haberse aplicado las migraciones de Identidad mediante el arranque normal de Docker Compose. El script inicia únicamente PostgreSQL si está detenido. Puede usarse otro listado con `-Usuarios 'ruta\usuarios.json'`. En otra máquina, copia también el JSON local antes de ejecutar la carga.

Al aplicar la carga se crean las cuentas faltantes y se restablece la contraseña inicial de las cuentas del listado que ya existan. Estas últimas incrementan su versión de token, por lo que sus sesiones anteriores dejan de servir. Cada ejecución vuelve a exigir el cambio de contraseña; es una herramienta de inicialización y restablecimiento, no una tarea de cada arranque.

Una cuenta existente se reconoce por UUID o correo. Si el correo ya estaba registrado con otro UUID, se conserva el UUID de destino. No se cambia su rol ni su Escuela cuando difieren: se revierte la carga completa. Una instalación que ya generó cuentas demo conserva esos registros; solo se deshabilitan las cuentas demo conocidas que no forman parte del listado. Un responsable real habilitado que no esté en el listado no se reemplaza automáticamente.

La operación es transaccional y respeta la exclusividad de Secretaría y Comisión por Escuela. No carga expedientes, informes, documentos, mensajes, notificaciones ni historial del proceso. Necesita la extensión estándar `pgcrypto`, disponible en el contenedor PostgreSQL del proyecto; se instala en Identidad cuando haga falta.

El JSON de cuentas actuales queda local y excluido de Git. Los scripts genéricos y estas instrucciones se versionan. Así el código de inicialización se puede compartir sin publicar el listado de nombres y correos de la base actual. Para preparar otra distribución inicial, debe copiarse expresamente ese archivo.

## Detalle para la documentación posterior

Es una tarea de preparación del entorno; no cambia los casos de uso del trámite. En el diagrama de despliegue puede indicarse la carga inicial de cuentas en Identidad. En la secuencia de CU01 se conserva el cambio obligatorio antes de acceder a las funciones del rol. No se modifica TA_2.

Validación esencial: carga inicial de nueve perfiles en una tabla temporal vacía correcta, con BCrypt y cambio obligatorio. La comprobación del modo de actualización usa una copia temporal de las cuentas del destino y contrasta la huella de todas las cuentas reales antes y después.
