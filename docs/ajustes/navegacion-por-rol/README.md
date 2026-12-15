# Depuración de navegación por rol — 2026-12-14

## Problema y cambio

El menú y las tarjetas de Inicio agregaban Constancias y Evaluaciones sin limitar
el rol. En Docente, Evaluaciones e Informes recibidos apuntaban a la misma ruta.
La nueva política role-navigation.ts define ambos espacios desde una única fuente.

| Rol | Funciones visibles |
|---|---|
| Estudiante | Requisitos, presentar solicitud, mis solicitudes, observaciones, constancias, conversaciones |
| Secretaría | Expedientes recibidos, comunicar observaciones, correcciones, informes validados, constancias emitidas |
| Comisión | Expedientes derivados, correcciones, validar informes |
| Docente | Informes recibidos, conversaciones, asistente de revisión IA |
| Administrador | Operar en todos los casos y gestionar usuarios |

Todos conservan Inicio y cambiar contraseña; si el cambio de contraseña es
obligatorio solo se ofrece esa opción. El Administrador conserva todas las
funciones mediante su contexto auditado de usuario/Escuela. El menú se adapta
al rol activo y se mantiene el botón Volver al Administrador.

Se retira Evaluaciones del menú y de Inicio. Su antigua URL redirige a la bandeja
pertinente del Docente/Comisión, al modo de operación del Administrador o a Inicio
para los demás roles; no abre un módulo genérico sin control de rol.
Notificaciones se retira de menú e Inicio porque su ruta actual es una pantalla
Próximamente. La ruta histórica sigue disponible; esta entrega no implementa avisos.
El asistente IA sigue siendo exclusivo de Docente y accesible desde cada revisión.

## Autorización

Se conservan los guards existentes de Estudiante, Secretaría, Comisión, Docente,
chat y Administrador. Por ejemplo /constancias sigue limitado a Estudiante y
/secretaria/constancias a Secretaría. Ocultar enlaces no reemplaza estos controles
ni las autorizaciones del backend, que esta entrega no modifica.

## Pruebas esenciales

`npm run test:navigation`: matriz de cinco roles correcta, menú e Inicio coherentes,
sin destinos duplicados, rol inválido sin opciones y cambio de contraseña obligatorio.
`npm run build`: compilación Angular de producción correcta.
No se ejecuta una batería backend ni se modifican datos de usuarios o expedientes.
No se verifican visualmente sesiones de los cinco roles en navegador.

## Diagramas y documentación posterior

No se crean nuevos CU. En la matriz actor/CU conservar las asignaciones vigentes;
representar Inicio como acceso a las funciones del rol, no como permiso universal.
En CU00/CU23, navegación según rol activo y modo contextual del Administrador.
No cambiar los cinco contextos, C4 ni TA_2 por este ajuste de presentación.
