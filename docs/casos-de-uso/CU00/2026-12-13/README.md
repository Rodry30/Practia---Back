# Evidencias de CU00 — Iniciar sesión

La documentación principal se encuentra en TA_2 del informe de Practia.

## Resultados

- Pruebas unitarias de Identidad: 10 ejecuciones, 0 fallos y 0 errores.
- Comprobaciones HTTP del Gateway: 17; 15 conformes y 2 no conformes.
- HTTP-08 y HTTP-09 detectan 401 para entrada inválida, frente a 400 esperado.
  Se registran como H-CU00-01. No se declara el caso totalmente cerrado.

## Reproducir las pruebas unitarias

Desde la raíz del backend, con JDK 21 o posterior:

```powershell
.\mvnw.cmd -pl identidad-service -am test "-Dtest=LoginUseCaseTest,LoginDocumentationTest" "-Dsurefire.failIfNoSpecifiedTests=false"
```

LoginDocumentationTest.java está en src/test del microservicio de Identidad.
No requiere modificar usuarios persistidos.

## Reproducir la verificación HTTP

Con Docker Compose activo y las cuentas demo disponibles:

```powershell
python docs/casos-de-uso/CU00/2026-12-13/check_login_http.py
```

El script usa el .env local para las credenciales y no las imprime. Para ejecutarlo
desde otra ubicación, ajustar la ruta del backend y la URL del Gateway en el script.
Los resultados se guardan junto al script. No añade ni modifica usuarios.
La fecha exacta de la ejecución HTTP está dentro del JSON de resultados.

Los resultados registran comportamiento; no acreditan pruebas de carga, autorización
por expediente, renovación de tokens ni una auditoría de seguridad completa.
