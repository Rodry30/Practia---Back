# CU10 — Asignar docente calificador

Actor: Comisión de Prácticas. Continúa CU07 y prepara CU11 Derivar informe al docente.
Se accede desde /comision/expedientes, abriendo un expediente derivado y la sección
Docente calificador. Incluye búsqueda por nombre, paginación, selección y cargo de asignación.

## Reglas y arquitectura

Solo COMISION de la misma Escuela puede asignar. El expediente debe estar derivado
a esa Comisión y conservar la versión esperada. Identidad ofrece solo docentes activos
de esa Escuela; el backend verifica nuevamente al docente elegido al registrar.
No se acepta un docente arbitrario, inactivo, ajeno ni un cambio sobre la asignación inicial.

BC-03 Evaluación registra la asignación. Consulta BC-02 para comprobar la derivación
y BC-01 para comprobar la disponibilidad del docente, mediante REST con el JWT del
usuario validado. No accede a bases de otros contextos. Las consultas tienen tiempos
máximos de conexión/lectura. Si fallan, no se crea la asignación.

La migración V2 de Evaluación crea asignacion_calificador e historial_informe, y asegura
una cabecera de informe por expediente. Se conserva docente, nombre a fecha de asignación,
responsable, fecha, derivación de origen y versión del expediente. En una transacción
local se crean cabecera DOCENTE_ASIGNADO, asignación, historial y outbox; bloqueo por
expediente y restricciones únicas impiden duplicados concurrentes. La elegibilidad remota
se comprueba antes de esa transacción; no se afirma una transacción distribuida entre bases.

Un reintento con el mismo id, actor, docente y versión devuelve el registro existente.
Una desactivación posterior del docente conserva esa evidencia histórica; no habilita
una reasignación implícita. Reasignar requiere una regla y caso explícitos futuros.

## Contratos

| Método | Ruta | Uso |
|---|---|---|
| GET | /api/auth/docentes | Docentes activos de la Escuela; busqueda, pagina y tamanio |
| GET | /api/auth/docentes/{id} | Verificar elegibilidad del docente |
| GET | /api/evaluacion/comision/expedientes/{id}/asignacion | Registro existente o asignacion:null |
| POST | /api/evaluacion/comision/expedientes/{id}/asignacion | Asignar con asignacionId, docenteId y versionExpedienteEsperada |

Todos requieren COMISION; el directorio no expone correo ni contraseña. POST devuelve
201 nuevo o 200 repetido; 400 datos, 401 sesión, 403 rol, 404 recurso/Docente/Escuela,
409 asignación existente o versión, y 503 dependencia/persistencia no disponible.
Directorio: pagina desde 0, tamanio 1..50 (20 por defecto), busqueda hasta 80 caracteres.

## Límites del incremento

La cabecera de informe aún no tiene versiones ni archivo académico. CU10 no transmite
el informe al docente, no abre su revisión, no califica ni genera constancia. CU11 será
el siguiente incremento. El outbox DocenteCalificadorAsignado está persistido; su
publicación y notificación al docente continúan pendientes. Se conservan los cinco
contextos, los contenedores y el único almacenamiento privado.

## Verificación

Maven verify: 81 unitarias correctas (17 nuevas: 14 de asignación y 3 de directorio;
64 anteriores de Identidad y Expedientes). HTTP CU10: 34/34, incluidos rol/Escuela,
docente inactivo/ajeno, concurrencia con igual y distinta clave, rollback real por
identificador reutilizado y conservación histórica tras desactivar una cuenta técnica.
Las fixtures recorrieron también CU02, CU06 y CU07. Interfaz: seis comprobaciones
correctas, incluida asignación desde navegador y recuperación posterior.
Angular superó tipos y compilación de producción; Docker actualizado.

Se comprobaron tres asignaciones, cada una con cabecera, historial y outbox, sin
versiones de informe. Cuatro expedientes y cuatro cuentas técnicas respaldados/retirados.
No se modificaron cuentas ni expedientes anteriores. Los fallos de dependencia se
ejercitaron con un puerto de prueba, sin detener los servicios del usuario.

Pruebas desde la raíz backend:
mvn -pl identidad-service,evaluacion-service,expedientes-service -am verify

Instrucciones para diagramas en ../../diagramas-pendientes.md. TA_2 no se modificó.
