> Actualización: la Guía de la Comisión fue retirada. Ahora se exigen cinco adjuntos; ver [ajuste vigente](../../ajustes/retirar-guia-comision/README.md). La evidencia original se conserva como historial.

# CU01 — Consultar requisitos y formatos

Implementado el 13/12/2026 en Expedientes y Constancias (BC-02).
El estudiante consulta el catálogo de su Escuela autenticada y descarga únicamente
formatos publicados. La Escuela procede del JWT; otro rol recibe 403.

## API

- GET /api/expedientes/requisitos
- GET /api/expedientes/requisitos/{requisitoId}/formato

Ambas rutas requieren JWT y rol ESTUDIANTE. El DTO no expone referencias privadas.
Un catálogo BORRADOR no publica ni permite descargar formatos, incluso si existen
archivos físicos. La descarga comprueba pertenencia y ruta real en el directorio
formatos del volumen privado practia_files; rechaza rutas externas y directorios.

## Datos demostrativos y operación

La migración V2 crea catalogo_requisitos y requisito_documental. Con DEMO_ENABLED
se habilita CATALOGO_DEMO_ENABLED para sembrar seis referencias del BPMN en la
Escuela demo, sin sobrescribir datos previos. El catálogo es BORRADOR y no contiene
formatos oficiales. Su validación y publicación requieren confirmación de Secretaría;
no se implementó una pantalla de administración en este incremento.

## Verificación

- Maven verify: 10 unitarias correctas, sin fallos, errores ni omisiones.
- HTTP por Gateway: 15/15 comprobaciones correctas.
- Interfaz: cuatro comprobaciones correctas; búsqueda sin tildes y estados vacíos.
- Angular: tipos y compilación de producción correctos; contenedores reconstruidos.

Desde la raíz backend: mvn -pl expedientes-service -am verify
La prueba ConsultarRequisitosTest reside en expedientes-service/src/test/java.
probar_http.py consulta la API local; lee la configuración demo sin registrar tokens
ni contraseñas. Revisar su ruta de evidencia antes de reutilizarlo fuera del workspace.

La descarga positiva se probó con un archivo técnico aislado, no con un formulario
oficial. Los usuarios demo pertenecen a una Escuela; el aislamiento se ejercita
con pruebas unitarias y el parámetro de Escuela del cliente no cambia el ámbito.
H-CU00-01 (validación de entradas del login) sigue abierto.

## Documentación

TA_2 contiene especificación, flujos, reglas, criterios, trazabilidad y resultados,
además de diagramas de caso de uso, secuencia y clases del incremento.
El C4 conserva sus contenedores y los cinco contextos permanecen sin cambios.
Los archivos gráficos editables están en ARCHIVOS PRACTIA/CU01 - requisitos y formatos.
