# Escuelas y habilitación de usuarios

## Objetivo y alcance
Completar la operación de Practia para varias Escuelas, manteniendo cinco contextos DDD. No se modifica TA_2. Se amplían CU23 (gestión administrativa de cuentas y Escuelas), CU24 (registro del estudiante) y la elegibilidad de CU10; la recepción y derivación conservan la Escuela del expediente.

## Funcionalidad
- Cinco Escuelas iniciales: ingeniería de sistemas; ingeniería ambiental; ingeniería electrónica y telecomunicaciones; ingeniería mecánica y eléctrica; Administración de empresas. Se conserva el UUID histórico de Sistemas.
- Administrador: crear, consultar, renombrar y habilitar/deshabilitar Escuelas desde `/admin/escuelas`. La deshabilitación es una baja lógica para nuevos registros, sin borrar usuarios ni expedientes. Los accesos existentes se administran en las cuentas.
- Registro público: Escuela obligatoria y correo exacto `@untels.edu.pe`. Solo muestra Escuelas habilitadas.
- Administrador: crea estudiantes, Secretaría, Comisión y docentes con Escuela obligatoria y contraseña inicial. Puede crear una cuenta ya deshabilitada y conserva la opción de exigir cambio de contraseña, marcada por defecto.
- Gestión de cuentas: filtros de Escuela, rol y habilitación aplicados en el servidor. Muestra el nombre de la Escuela. Rol y Escuela de una cuenta existente no se trasladan, para preservar la trazabilidad de sus expedientes.
- Una sola Secretaría y una sola Comisión habilitadas por Escuela, según confirmación del responsable. Habilitar un reemplazo deshabilita la cuenta anterior del mismo rol y Escuela; incrementa su versión de token y registra auditoría. Los expedientes pertenecen a la Escuela: el reemplazo accede a la bandeja escolar, sin reasignar ni borrar el historial.
- Puede haber varios docentes habilitados por Escuela. Deshabilitarlos impide iniciar sesión, invalida sus sesiones y los retira del directorio y de la consulta individual usada para asignar calificador. Las asignaciones anteriores se conservan: no se trasladan automáticamente.
- Secretaría y Comisión solo consultan y operan en expedientes de su Escuela. Se comprueba también el acceso directo por identificador, no solo la visibilidad del menú.

## Consistencia y seguridad
La sustitución del responsable es transaccional: bloqueo por Escuela y rol, deshabilitación auditada del anterior y guardado del nuevo. Un índice único parcial en PostgreSQL impide dos responsables habilitados del mismo rol y Escuela incluso ante accesos concurrentes. La edición mantiene control optimista de versión y las altas conservan su identificador idempotente.

El campo de cuenta `activo` es la habilitación funcional. Se reutilizan la validación de cuenta vigente en Identidad y la comprobación de sesión del Gateway en cada operación. Un token previo de una cuenta sustituida/deshabilitada ya no autoriza transacciones. El administrador conserva sus intervenciones mediante contexto de usuario habilitado y auditoría.

La Escuela se obtiene de la cuenta autenticada y del JWT firmado, no de un filtro que el usuario pueda cambiar para presentar o consultar expedientes ajenos. Los UUID actuales se mantienen. La migración V4 de Identidad agrega Escuela con estado y versión, auditoría escolar, clave foránea de cuenta e índice único de responsables. En una instalación con responsables activos duplicados, la migración falla: hay que resolver explícitamente el responsable, sin eliminar ni elegir cuentas arbitrariamente. La instalación revisada tenía solo un responsable habilitado por rol en Sistemas.

## Requisitos en Escuelas nuevas
Expedientes inicializa bajo demanda un catálogo y una política propios para una Escuela habilitada consultada en el directorio de Identidad, antes de consultar requisitos o la política de presentación. Usa los cinco PDF acordados y REF-01 informativo, sin Guía de Comisión. Se identifica como BORRADOR pendiente de validación institucional. No copia la aprobación institucional ni referencias a formatos oficiales de otra Escuela y no sobrescribe los catálogos existentes. La inicialización es transaccional e idempotente por Escuela.

Configuración: `IDENTIDAD_URL` de Expedientes apunta a Identidad; Docker Compose ya lo incluye. No hay una base de datos compartida entre contextos. Las Escuelas se crean y administran en Identidad; el catálogo de requisitos pertenece a Expedientes. El nombre del catálogo ya creado es una referencia local; un cambio posterior de nombre de Escuela se refleja inmediatamente en la administración de cuentas, sin alterar el catálogo histórico.

## API
- GET/POST `/api/auth/admin/escuelas`: listar todas y crear; acceso Administrador.
- PUT `/api/auth/admin/escuelas/{id}`: nombre, activo y versión; acceso Administrador.
- GET `/api/auth/registro/escuelas`: solo Escuelas habilitadas para registro público.
- GET `/api/auth/admin/usuarios`: filtros opcionales `escuelaId`, `activo`, además de rol, búsqueda y paginación.
- POST `/api/auth/admin/usuarios`: incluye ESTUDIANTE y estado inicial `activo`; conserva la contraseña inicial y la opción de cambio.
- PUT `/api/auth/admin/usuarios/{id}`: habilitación, datos personales y acceso; conserva rol y Escuela.

## Diagramas e informe para después
1. Casos de uso: ampliar CU23 con gestión de Escuelas, creación de estudiantes y habilitación. CU24 incluye seleccionar Escuela habilitada. CU10 consulta docentes habilitados de la misma Escuela.
2. Clases de BC01: Escuela (id, nombre, activo, versión) se relaciona con cuentas; una Escuela tiene varias cuentas. Invariante de máximo una Secretaría y una Comisión habilitadas. No modelar una única cuenta total: se conserva el historial de reemplazos.
3. Secuencia de registro: consultar Escuelas habilitadas, seleccionar Escuela, validar dominio y estado escolar, guardar cuenta. En registro administrativo, conservar contraseña inicial y obligación opcional de cambio.
4. Secuencia de reemplazo: Administrador solicita habilitar, Identidad bloquea Escuela/rol, verifica versión, deshabilita responsable anterior y audita, activa reemplazo, confirma. Gateway rechaza el token anterior en la siguiente operación.
5. Secuencia del trámite: estudiante presenta con Escuela del JWT; bandejas de Secretaría y Comisión filtran por esa Escuela; asignación consulta docente activo de la misma Escuela. La recepción es escolar y no depende del UUID de una secretaria histórica.
6. Mapa DDD y C4: conservar los cinco contextos; señalar la consulta del directorio de Escuelas de BC01 desde BC02 para preparar sus requisitos propios. No agregar microservicios ni almacenamiento común entre bases.
7. Interfaz: bocetos de gestión de Escuelas, filtros de cuentas y selector escolar del registro. Mantener el estilo azul y blanco de Practia.

## Validación
Pruebas esenciales de Identidad: 14 correctas, incluidas cuatro nuevas sobre sustitución, alta deshabilitada, alumno institucional y filtros. Compilación Angular y prueba de navegación correctas. Reconstrucción Docker de Identidad, Expedientes y frontend correcta. El resultado HTTP del flujo multiescuela se guarda junto a este detalle una vez completado.

La prueba HTTP completó diez verificaciones del flujo multiescuela. Se usaron dos Escuelas temporales, cuentas de prueba y dos expedientes de metadatos aislados para probar las bandejas; no se subieron PDFs ni se emitieron eventos de negocio. Se eliminaron únicamente esos datos temporales al finalizar. No se modificaron expedientes reales. Ver resultado-http.json.
