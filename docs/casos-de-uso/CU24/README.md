# CU24 — Registrarse como estudiante

Implementado el 13/12/2026 junto con la ampliación de permisos del Administrador.
Actor: Estudiante que todavía no tiene cuenta; Administrador puede acceder al mismo
registro desde Operar como usuario. Contexto BC01 Identidad y Accesos. TA_2 sin cambios.

## Decisiones y alcance

Usuario solicitó: el Administrador puede utilizar todos los casos de uso y el registro
de estudiantes solo admite correos con dominio @untels.edu.pe. Se mantiene CU23 para
gestionar personal y CU24 como operación independiente de registro de estudiantes.
Se actualiza la restricción anterior de CU23 que excluía al Administrador de las funciones
académicas; el comportamiento nuevo se describe en ../CU23/OPERACION-GLOBAL.md.

## Reglas de registro

- Acceso público desde Login → Crear cuenta de estudiante, ruta /registro.
- Nombre 2..255, Escuela existente, contraseña propia y confirmación en la interfaz.
- Correo normalizado quitando espacios exteriores y pasando a minúsculas. Dominio
  exactamente untels.edu.pe; no acepta Gmail, subdominios o sufijos como
  alumno@untels.edu.pe.otro.com. Se comprueba en backend además de la interfaz.
- Parte local ASCII con caracteres de correo admitidos; no vacía, sin puntos dobles
  o puntos al inicio/final. Correo hasta 255 y único sin distinguir mayúsculas.
- Rol fijado a ESTUDIANTE por el servidor, cuenta activa, versión de sesión 0,
  sin cambio obligatorio inicial: el estudiante ya elige su contraseña.
- Usa la política de contraseña existente: al menos 12 unidades Java/JS, hasta 72 bytes
  UTF-8, sin controles; BCrypt persistido, sin secretos en recibo o auditoría.
- ID de registro UUID para reintentos: misma alta inicial devuelve 200; primera 201;
  cambio de datos/estado con ese ID o correo ocupado devuelve 409.
- TX BC01 con bloqueo de clave, cuenta y auditoría REGISTRAR_ESTUDIANTE. No crea
  expediente, informe, requisitos, PDF o notificaciones; el trámite comienza en CU02.

La validación comprueba formato y dominio. No demuestra propiedad del buzón ni matrícula:
no se envía enlace/código de verificación. No se presenta el correo como verificado.
Verificación de correo y controles operativos contra abuso quedan fuera de esta entrega.

## Flujo principal

1. Persona abre Registrarse como estudiante desde el login.
2. Selecciona Escuela y escribe nombre, correo institucional y contraseña/confirmación.
3. Angular comprueba campos; BC01 repite validaciones y obliga el rol ESTUDIANTE.
4. Guarda cuenta y auditoría en una transacción local y devuelve id/email/nuevo.
5. Se limpia la contraseña del formulario y se ofrece Iniciar sesión.
6. CU00 autentica la cuenta; puede consultar requisitos y ejecutar sus casos propios.

Errores: 400 dominio/datos/Escuela/clave, 409 duplicado, 503 indisponibilidad.
No inicia sesión automáticamente. Ante respuesta incierta conserva datos/ID en memoria
para repetir exactamente el alta mientras la pantalla permanezca abierta.

## API y componentes

| Método | Ruta | Respuesta |
|---|---|---|
| GET | /api/auth/registro/escuelas | Catálogo público id/nombre |
| POST | /api/auth/registro/estudiantes | id,email,nuevo; 201 o 200 |

Comando: id,nombre,email,escuelaId,password. No tiene campo rol ni permisos elegibles.
RegistroEstudianteController → RegistrarEstudianteUseCase → GestionUsuariosPort/JDBC.
Reutiliza catálogo, tabla usuario, BCrypt y auditoría de CU23. Gateway e Identidad
permiten esos dos endpoints sin login. Respuestas no-store; no hay servicio nuevo.
Si registra un Administrador autenticado, la auditoría conserva su identificador real;
en el autorregistro el actor es la propia cuenta creada.

## Trazabilidad y pruebas esenciales

| Requisito | Diseño | Evidencia |
|---|---|---|
| Solo dominio institucional exacto | correoInstitucional en use case | Unitaria de dominios + HTTP dominios/subdominios rechazados |
| Rol estudiante fijo | Construcción de cuenta en backend | Unitaria + HTTP envío de rol ADMINISTRADOR sin elevar permisos |
| Alta repetible y sin duplicados | UUID/bloqueo/unicidad correo | Unitaria replay + HTTP replay200 y duplicado409 |
| Acceso tras registro | Cuenta activa y clave propia | HTTP login y requisitos200 |
| Administrador usa casos de todos | Contextos firmados y auditoría | Unitaria + flujo HTTP de cuatro actores hasta constancia |
| Revocación del contexto | Verificar cuenta origen y destino | Unitaria y HTTP revocación de cualquiera |

Se ejecutaron 5 unitarias nuevas y 5 esenciales de gestión existente (10 total),
17 escenarios HTTP y compilación Java21/Angular producción en Docker. Sin regresión
completa o prueba visual de navegador. El flujo de prueba administrativo llegó de
presentación a emisión/descarga, sin recorrer todas las alternativas de cada CU.
Se retiró con respaldo una solicitud técnica, sus 9 PDF, seis cuentas y una Escuela;
los respaldos de cuentas omiten contraseñas/hashes. Ningún dato de usuario real se cambió.
Evidencia en 2026-12-13/. No correo, publicación de eventos o certificación de firmas.

## Diagramas para después

Ver ../../diagramas-pendientes.md, sección CU24 y ampliación Administrador. Mantener
el estilo de ARCHIVOS PRACTIA y los cinco contextos. Restan CU20/CU21/CU22 de IA.
