# Formatos Word editables de revisión — 2026-12-15

## Alcance confirmado

El usuario eligió descargar Word editable, completar y firmar fuera de Practia,
y después adjuntar el PDF firmado. Se recrea la estructura visible en dos fotos
del mismo tipo de informe: membrete textual, número, destinatario, remitente,
asunto, referencia, fecha, versión, datos de docente/estudiante, cuadro de revisión,
pronunciamiento, conclusión y firmas. Los documentos son Word nativo editable,
sin protección, sin macros y sin fotografías incrustadas como fondo.

## Archivos y puntos de acceso

- public/formatos/revision/formato-revision-docente.docx: revisión del docente,
  cuadro de diez aspectos editables y un espacio de firma.
- public/formatos/revision/formato-revision-comision.docx: informe de apoyo de
  Comisión, cuadro editable y tres espacios de firma (presidente y miembros).
- En Revisión del informe se muestra el botón correspondiente al contexto:
  Docente o Comisión. Disponible tras consultar un informe autorizado.
- Los archivos vacíos son recursos públicos estáticos; no contienen información
  de estudiantes, docentes reales, números de expedientes ni credenciales.

Los criterios de las filas ilegibles, artículos reglamentarios, numeración y lema
quedan como campos para completar. No es una transcripción íntegra ni se presenta
como formulario oficial ratificado. Se conservan las columnas Descripción,
Observación y Estado, adaptando la maquetación a una hoja A4 legible.
No se copian las firmas, nombres personales ni el sello RECIBIDO de las fotos.
La cantidad de firmantes y los criterios se pueden modificar en Word.

## Relación con los casos de uso

CU14/CU15: el docente puede usar el formato para documentar observaciones,
exportar y firmar el PDF y adjuntarlo en el campo existente. Practia conserva el
informe original y registra por separado las observaciones firmadas.
CU16: el formato puede apoyar la revisión; no se añade un PDF obligatorio a la
conformidad que actualmente se confirma en el sistema.
CU12/CU13: el formato de Comisión es un apoyo documental, no un reemplazo del
informe académico firmado que exige la validación. No se añaden endpoints ni
se cambian estados, permisos, formatos de subida o controles de firma declarada.
No se implementa firma electrónica ni validación criptográfica de firmas.

## Generación y comprobaciones esenciales

Fuente reproducible: scripts/generar-formatos-revision.py en frontend; requiere
python-docx para regenerar, sin nueva dependencia de ejecución Angular o backend.
Se generaron documentos nativos con Arial, tablas y campos de reemplazo.
Se exportaron ambos DOCX con Microsoft Word en modo de solo lectura para revisión
visual: una página A4 cada uno, sin celdas cortadas y con cada bloque de firma
unido y al menos 0,6 pulgadas de espacio libre para firmar.
La exportación sirve solo de comprobación; los PDF intermedios no se distribuyen
como documentos firmados. Se verifica compilación Angular y descarga HTTP de
ambos DOCX con comprobación ZIP/OOXML. No se hacen llamadas a Gemini.

## Diagramas pendientes

En secuencia CU14 agregar descarga de plantilla pública Word -> edición y firma
externas -> carga del PDF mediante el endpoint existente. En CU13 distinguir el
formato de apoyo del informe académico firmado exigido para la validación.
No hay nuevos actores, contextos, estados ni firma digital. TA_2 sin cambios.
