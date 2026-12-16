# Interfaz del expediente de la Comisión

Reorganización de la consulta del expediente en tres pestañas: Documentos, Docente y envío, Revisión y validación. El número, asunto, estado y siguiente paso se muestran en una cabecera común. La conformidad de Secretaría, derivación, fechas e identificador del estudiante quedan plegados, sin ocupar el espacio de las acciones académicas.

Documentos conserva la descarga autenticada de todos los originales. Docente y envío conserva CU10 y CU11 y diferencia asignar de enviar. Solo se consulta la remisión de una corrección después de existir un envío de informe: un expediente nuevo ya no muestra «La subsanación no está disponible para tu cuenta» por esa consulta anticipada.

Revisión y validación conserva CU12/CU13, los PDF firmados, las confirmaciones, la procedencia IA y las versiones. Solo se monta la revisión al abrir su pestaña y cuando existe un informe enviado. Antes de eso se explica el siguiente paso. La plantilla Word y los antecedentes se despliegan bajo demanda. Los formularios permanecen montados al cambiar de pestaña para conservar notas, selección y archivos. Las pestañas tienen semántica ARIA y navegación por flechas, Inicio y Fin.

La remisión de una corrección actualiza la consulta académica sin recargar todo el expediente. Los cambios de formalización y validación actualizan el estado común. No cambian contratos HTTP, permisos, firmas ni estados del negocio. No se modifica TA_2.

## Diagramas para después
Actualizar el boceto de Comisión con cabecera y tres pestañas. En las secuencias CU10/CU11 separar asignación, confirmación del envío y disponibilidad de la revisión. En CU12/CU13 ubicar formalización/validación después del resultado docente y mantener la intervención humana y PDFs firmados. En el ciclo de subsanación conservar la remisión al mismo docente y las versiones anteriores. Sin cambios de contextos DDD, clases de dominio ni C4.

## Comprobaciones esenciales
- Inspección visual previa de un expediente real recién derivado: consulta de subsanación anticipada y bloques administrativos extensos.
- npm run build y reconstrucción Docker: correctos.
- Comprobación visual posterior pendiente de autenticación: Practia mantiene el token en memoria y pide iniciar sesión al recargar. No se asignó docente ni se envió o validó un informe real durante la comprobación.
