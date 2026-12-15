# Flujograma del proceso en Inicio — 2026-12-15

Se reemplaza la ilustración introductoria de tres etapas por un flujograma del
trámite de constancia. Componente compartido ProcesoConstanciaComponent, incluido
sin condición de rol en Inicio; las tarjetas de tareas siguen limitadas por rol.

Presentación: Estudiante presenta solicitud y primer informe -> Secretaría revisa
requisitos y deriva expediente conforme -> Comisión asigna docente y remite informe
-> Docente evalúa. Se mantiene la denominación Comisión de Prácticas del proyecto.

Decisión: ¿El informe es conforme?
- Sí: Comisión valida y adjunta informe firmado -> Secretaría registra y pone a
  disposición la constancia -> Estudiante consulta y descarga.
- No: Docente adjunta observaciones firmadas -> Comisión formaliza -> Secretaría
  comunica -> Estudiante presenta solo una nueva versión del informe. La corrección
  vuelve por Secretaría y Comisión al mismo docente; los demás documentos se conservan.

Diseño: fondo blanco, tipografía y componentes de Practia, cuatro responsables con
colores, flechas y etapas numeradas. Rutas de resultado verde/ámbar con texto explícito
(no dependen solo del color). Listas ordenadas y encabezados accesibles. En móvil,
etapas y bifurcaciones en una columna; sin imagen rasterizada ni scroll horizontal
del diagrama. Es guía general, sin simular estados actuales de expedientes.

Comprobaciones esenciales: compilación Angular correcta, imagen Docker reconstruida,
inspección visual del recorrido y ambos resultados en escritorio, adaptación vertical
en viewport de 390 px. Una cuenta temporal retirada tras la verificación; sin cambios
en documentos ni expedientes. Sin nuevas pruebas de backend por ser ajuste informativo.

Diagramas del informe: reutilizar esta secuencia para una figura introductoria del
proceso; conservar el BPMN detallado para decisiones, responsabilidades y excepciones
no representadas aquí (como requisitos administrativos rechazados). No sustituye el
BPMN ni agrega nuevos casos de uso. TA_2 sin cambios.
