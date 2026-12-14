# Retirar Guía de la Comisión de Prácticas

Por aclaración del responsable, RQ-04 no es un adjunto obligatorio ni una referencia
que deba mostrarse en la página informativa. Se desactiva en el catálogo y se retira
de politica_presentacion. No se renumeran los códigos ni se borran documentos previos.

Requisitos vigentes: RQ-01 Pago de caja; RQ-02 Solicitud de prácticas; RQ-03 Primer
entregable del informe; RQ-05 Historial académico; RQ-06 Constancia o constancia de
servicios legalizada. REF-01 Estructura sigue como material informativo, sin adjunto.

V8 añade activo al catálogo, desactiva RQ-04 y cambia la versión de la política.
Un formulario cargado con la política anterior debe actualizarse antes de enviar.
Las instalaciones nuevas también se inicializan sin guía, conservando los UUID/códigos.
La validación usa los tipos vigentes; requisitos y formulario se alimentan de esas APIs.
Los recibos, descargas y revisiones de expedientes antiguos conservan sus documentos.

Compilación Java21/Angular producción en Docker correcta. Cinco comprobaciones HTTP:
catálogo/política, faltante400, versión anterior409, guía extra400 y alta201 con cinco PDF.
Una solicitud técnica, una cuenta y cinco PDF se retiraron con respaldo. No había
expedientes ni documentos anteriores en esta base antes de la migración. Sin regresión
completa ni prueba visual; TA_2 sin cambios. Evidencia en resultados-http.json.

Diagramas pendientes: actualizar lista de requisitos de CU01/CU02/CU17 a cinco,
retirar la guía del material informativo y conservar el informe como RQ-03. No cambiar
la estructura como referencia REF-01 ni los identificadores RQ-05/RQ-06. Mantener estilo
de ARCHIVOS PRACTIA cuando se elaboren las imágenes posteriormente.
