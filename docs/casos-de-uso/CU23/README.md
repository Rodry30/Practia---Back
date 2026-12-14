# CU23 — Gestionar usuarios del personal

Implementado el 13/12/2026. Actor: Administrador global. Contexto: BC01 Identidad y
Accesos. TA_2 no se modifica; instrucciones de diagramas conservadas para después.

## Decisiones confirmadas

El Administrador gestiona cuentas de todas las Escuelas. Crea SECRETARIA, DOCENTE y
COMISION; entrega personalmente una contraseña inicial. La opción «Pedir cambiar
contraseña al iniciar sesión» aparece marcada por defecto y puede desmarcarse.
El backend también aplica true cuando se omite la opción en el alta.

ESTUDIANTE no se crea desde este gestor: su registro corresponde a CU24, pendiente.
No se crean otros administradores por esta API ni se conceden al Administrador los
permisos académicos de Secretaría, Comisión o Docente. Son cinco roles diferentes,
con un rol por cuenta. El administrador inicial se provisiona de forma controlada.

## Funcionalidad y pantallas

- /admin/usuarios: crear, buscar por nombre/correo, filtrar por rol, paginar y editar.
- Editar nombre/correo, activar/desactivar y restablecer contraseña; sin borrado físico.
- Rol y Escuela se fijan al crear. Se conservan en la edición para no romper asignaciones
  o trazabilidad de expedientes; no se implementó traslado/reasignación entre Escuelas.
- Campo de contraseña inicial obligatorio en creación, opcional en edición (vacío conserva).
- /cambiar-clave: contraseña actual, nueva y confirmación, disponible a cuentas autenticadas.
  Cuando el cambio es obligatorio, login redirige allí y bloquea las funciones hasta completarlo.
- Después de cambiar la contraseña, se cierra la sesión y se solicita ingresar de nuevo.
- Si el alta tiene respuesta incierta se conserva ID/datos para replay. Una edición usa
  versión esperada; ante incertidumbre se debe actualizar el listado para comprobar el resultado.

El catálogo escuela_acceso se inicializa con UUID de las cuentas existentes. La Escuela
del prototipo usa una etiqueta explícita, sin inventar nombres oficiales. Las demás
mantienen etiqueta basada en UUID hasta configurar sus nombres. No se incluyó CRUD de
Escuelas; una nueva Escuela debe registrarse antes de crear sus cuentas de personal.

## Precondiciones y reglas

1. ADMINISTRADOR activo, JWT vigente y cambio obligatorio de contraseña completado.
2. Nombre 2..255, correo válido hasta 255 normalizado a minúsculas y único sin distinguir caso.
3. Rol permitido y Escuela registrada. No acepta ESTUDIANTE o ADMINISTRADOR en el alta.
4. Contraseña al menos 12 unidades de longitud Java/JS y hasta 72 bytes UTF-8, sin controles.
   BCrypt almacena el hash; las respuestas y la auditoría no incluyen contraseña o hash.
5. Cuenta nueva activa, versión 0 y cambio requerido según casilla (true por defecto).
6. Edición con versión esperada: bloqueo de fila y conflicto 409 si está desactualizada.
7. Todo cambio efectivo aumenta version_token y conserva rol/Escuela. Un no-op no escribe.
8. Alta, modificación y auditoría se confirman en una TX local BC01. Alta repetida con
   mismo ID y datos iniciales recupera 200, sin nueva auditoría. Un alta diferente con
   ese ID o un correo ya registrado produce 409. Primera alta 201.

## Flujo de alta y primer ingreso

1. Administrador selecciona Crear usuario, completa identidad, rol, Escuela y contraseña.
2. Deja marcada o desmarca la exigencia de cambio inicial y confirma la creación.
3. API verifica rol y sesión, valida datos, bloquea clave de alta y comprueba replay.
4. Persiste usuario con BCrypt y auditoría CREAR, confirma la TX y devuelve DTO sin secretos.
5. Administrador entrega el acceso al usuario fuera de la aplicación; no se envía correo.
6. Login comprueba cuenta activa, contraseña y emite JWT con rol/Escuela/version_token/
   cambiar_password; respuesta incluye cambiarPassword para orientar la navegación.
7. Si cambiar_password=true, solo permite me, sesion y password. Gateway rechaza otras
   operaciones con 403 CAMBIO_PASSWORD_REQUERIDO; Identidad aplica igual restricción local.
8. El usuario indica contraseña actual y nueva diferente. BC01 revalida versión/activo,
   verifica la actual, actualiza hash, quita exigencia e incrementa versión con auditoría.
9. El JWT anterior deja de ser válido. Reingresa con nueva contraseña y accede según su rol.

Sin casilla marcada puede usar sus funciones desde el primer ingreso. El cambio personal
también queda disponible posteriormente a todos los roles (incluido futuro estudiante).

## Revocación y arquitectura

CuentaVigenteValidator consulta el usuario en BC01 y comprueba activo, versión, rol,
Escuela y bandera de cambio contra el JWT. Para compatibilidad de despliegue, ausencia
de version_token equivale a 0 y de cambiar_password a false: solo sirven si coinciden
con la cuenta actual. El primer cambio incrementa versión e invalida esos tokens.

SesionVigenteFilter del Gateway consulta /api/auth/sesion en Identidad antes de enrutar
cada solicitud protegida. Login/JWKS se excluyen. Aplica timeout de 3 segundos y deniega
el acceso si no puede comprobar la sesión; una caída de Identidad afecta a las APIs
protegidas. No se añadió caché para evitar una ventana adicional de revocación.

Desactivar, restablecer contraseña o editar una cuenta invalidan sus JWT anteriores.
Reactivar no recupera esos tokens: requiere nuevo login. El control se aplica a nuevas
peticiones por Gateway; una operación ya autorizada/en curso puede terminar. Los otros
servicios mantienen validación criptográfica local y sus reglas de rol/propiedad. Deben
seguir privados como en Compose: exponerlos directamente omitiría el control vivo del Gateway.

No se implementó sesión por dispositivo ni revocación selectiva: la versión invalida
todas las sesiones de esa cuenta. Logout del navegador elimina su token en memoria.
La auditoría local registra actor, destinatario, acción, fecha y datos públicos del
estado resultante, sin contraseñas/hashes. No es una pantalla de auditoría global.

## Contratos

| Método | Ruta | Alcance |
|---|---|---|
| GET | /api/auth/admin/escuelas | Catálogo, ADMINISTRADOR |
| GET | /api/auth/admin/usuarios | Lista personal global filtrada y paginada |
| POST | /api/auth/admin/usuarios | Alta: id,email,nombre,rol,escuelaId,password,pedirCambioPassword |
| PUT | /api/auth/admin/usuarios/{id} | Edición: version,email,nombre,activo,pedirCambioPassword,nuevaPassword |
| POST | /api/auth/password | Cambio personal: actual,nueva |
| GET | /api/auth/sesion | Estado de exigencia, con validación viva del JWT |

Lista: búsqueda hasta 80, página 0..10000, tamaño 1..50 (20 en UI). DTO usuario:
id,email,nombre,rol,escuelaId,activo,version,cambiarPassword. Sin secretos ni hash.
Errores: 400 datos/clave actual inválidos; 401 sesión revocada o login inválido;
403 rol o cambio pendiente; 404 objetivo fuera de gestión; 409 correo/ID/versión;
503 cuando no puede completarse/verificarse la operación. Fallo de validación viva
en Identidad deniega el JWT, incluso si su causa fue una indisponibilidad de datos.

## Provisionamiento del primer Administrador

En desarrollo con DEMO_ENABLED=true: administrador@practia.local usa DEMO_PASSWORD
del .env local, como las otras cuentas demo. No se registra contraseña literal en Git.
El sembrado demo no sobrescribe una cuenta existente y no exige cambio inicial.

En producción desactivar DEMO_ENABLED. Configurar temporalmente ADMIN_BOOTSTRAP_ENABLED=true,
ADMIN_BOOTSTRAP_EMAIL, ADMIN_BOOTSTRAP_PASSWORD y ADMIN_BOOTSTRAP_ESCUELA_ID antes de iniciar
Identidad. Bootstrap usa BCrypt, marca cambio obligatorio y solo crea si no existe ningún
Administrador, bajo bloqueo transaccional. Un correo ocupado causa fallo, sin promover
otra cuenta silenciosamente. Tras crear, deshabilitar bootstrap y retirar su contraseña
del entorno. Cambiar el entorno después no restablece una cuenta existente.

Compose y .env.example incorporan las variables sin credenciales reales. V2 añade rol,
versión, bandera, índice de correo, catálogo y auditoría; sin microservicio o storage nuevo.

## Trazabilidad y pruebas esenciales

| Regla | Diseño | Evidencia |
|---|---|---|
| Solo Administrador crea personal | Rol en API y roles permitidos | HTTP estudiante403, roles excluidos400 |
| Gestión de todas las Escuelas | Listado global y catálogo | HTTP Comisión de Escuela técnica distinta |
| Cambio inicial opcional, por defecto obligatorio | Bandera, login, guards y filtros | Unitaria default/replay + HTTP casilla marcada/desmarcada |
| Credenciales protegidas | BCrypt y DTO/auditoría sin secretos | Unitaria y HTTP respuesta/auditoría |
| Evitar duplicados y sobrescritura | Clave alta, unicidad y versión | HTTP replay, correo, ID y versión409 |
| Revocar acceso al modificar | version_token y Gateway→BC01 | Unitaria validador + HTTP token viejo en otro servicio401 |
| Cambio personal autenticado | Clave actual, TX y nueva versión | Unitaria + HTTP actual incorrecta, cambio y nuevo login |
| Mantener responsabilidades | ADMINISTRADOR sin permisos académicos | HTTP operación Secretaría403 |

7 unitarias esenciales: 5 nuevas de gestión y 2 de login. 15 escenarios HTTP correctos.
Compilación Java 21 y Angular producción en Docker correctas. Sin regresión completa
ni prueba visual de navegador o envío de correo. No se verificó bootstrap productivo
en una VM: se compiló y se documentó; el acceso local probado es el Administrador demo.
Se retiraron 3 cuentas y 1 Escuela técnicas, con respaldo local sin contraseñas/hashes;
ningún expediente, informe o PDF fue modificado por estas pruebas.

## Diagramas y continuación

Ver ../../diagramas-pendientes.md, sección CU23. En el esquema aportado, CU23 asociado
al Administrador es correcto. Renombrar CU24 Crear usuario a Registrarse como estudiante,
asociado al Estudiante. Son objetivos independientes, sin include entre ellos.
CU24 queda pendiente; CU20–CU22 de IA también. El cambio de contraseña es soporte de
autenticación y debe representarse con su condición de primer acceso, sin renumerar CU existentes.


## Cambio de alcance posterior

El Administrador ya puede operar todos los casos de los actores mediante selección
de usuario y Escuela. Esta regla reemplaza la restricción inicial descrita arriba.
Ver [Operación global](OPERACION-GLOBAL.md) y [CU24](../CU24/README.md), ya implementado.
