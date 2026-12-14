# Ampliación: Administrador opera todos los casos — 13/12/2026

Por instrucción posterior del usuario, el Administrador puede operar las funciones de
todos los actores y Escuelas. Esta entrega reemplaza la restricción inicial de CU23
sobre ejecución académica. Se mantienen las reglas de titularidad, asignación y etapa.

## Operación en la aplicación

Administrador → Operar en todos los casos (/admin/operar) → seleccionar usuario activo.
La lista incluye estudiantes, Secretaría, Comisión y Docente de cualquier Escuela.
El servidor emite un token contextual firmado por hasta 5 minutos y acotado a la
expiración de la sesión administradora. Incluye rol/Escuela/identidad del usuario
seleccionado y administrador_id/version_administrador del Administrador real.

La interfaz muestra un aviso permanente Modo Administrador, el usuario/rol de operación
y Volver al Administrador. Los menús se actualizan al cambiar el contexto. El token
administrador original se conserva solo en memoria, sin localStorage. Al vencer el
contexto retorna a selección si la sesión administradora sigue vigente. Logout elimina
ambas sesiones; recargar requiere ingresar otra vez.

El Administrador puede cambiar de usuario/Escuela para intervenir en cualquier trámite.
Cada operación mantiene el dueño del expediente y el docente asignado; no se mezclan
datos de titulares para conseguir acceso global. El chat usa el mismo participante
contextual; la intervención administrativa queda identificada en la auditoría de acceso.
La IA estará accesible en contexto de Docente cuando CU20–CU22 estén implementados.

## Seguridad y auditoría

GET /api/auth/admin/operadores lista usuarios activos con búsqueda/rol/paginación.
POST /api/auth/admin/operadores/{id} requiere una sesión ADMINISTRADOR sin cambio de
clave pendiente. Revalida versión y estado antes de emitir; no permite anidar contexto
desde una sesión de estudiante/docente o seleccionar otra cuenta administradora.

Un contexto verifica en BC01 las dos cuentas: Administrador y usuario seleccionado,
sus versiones, estados, rol/Escuela y sesión firmada. Revocar cualquiera invalida el
token contextual en las siguientes peticiones por Gateway. Las contraseñas iniciales
pendientes del personal no bloquean la intervención del Administrador; la bandera en
la cuenta no se elimina y su propietario sigue obligado a cambiarla al entrar normalmente.

Registrar aperturas y los intentos de POST/PUT/PATCH/DELETE contextualizados en
auditoria_operacion_admin. Gateway transmite método y ruta a BC01 al verificar sesión;
sin cuerpos, contraseñas o tokens en auditoría. Son intentos de operación antes del
resultado del servicio destino, no un registro de éxito confirmado. Los registros de
negocio mantienen el participante seleccionado y esta auditoría conserva el Administrador
real, usuario, método, ruta y fecha. No se añadió pantalla de auditoría o contador de lecturas.

Cambios personales de contraseña no se hacen desde un contexto ajeno: volver a la cuenta
administradora para cambiar la propia, o usar CU23 para restablecer la de personal.
El registro CU24 también puede abrirse desde /admin/operar; asigna siempre ESTUDIANTE.
No existe todavía gestor de edición/desactivación de estudiantes en CU23.

V3 crea auditoría contextual. No se cambiaron roles de negocio de las cuentas seleccionadas
ni se añadió una base/microservicio. Gateway sigue siendo la entrada externa; los otros
servicios permanecen privados. Una petición ya autorizada puede terminar tras revocación.
La vigencia requiere BC01 disponible; fallo de comprobación deniega acceso.

## Validación

Evidencia conjunta en ../CU24/2026-12-13: 10 unitarias (5 nuevas/5 gestión) y 17 HTTP.
Un Administrador técnico presentó/revisó/derivó/asignó/envió/dio conformidad/validó/emitió
y descargó una constancia cambiando entre los cuatro actores; también abrió otra Escuela
y se verificó la revocación del usuario y del Administrador. No es una regresión completa
de cada alternativa, una prueba visual o una prueba de IA todavía pendiente.
