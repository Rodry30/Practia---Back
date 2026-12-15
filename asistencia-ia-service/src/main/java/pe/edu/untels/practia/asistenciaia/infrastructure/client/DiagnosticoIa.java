package pe.edu.untels.practia.asistenciaia.infrastructure.client;

import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.ResourceAccessException;

/** Never exposes exception messages, provider bodies, request URLs or report content. */
public record DiagnosticoIa(String codigo, int http, String mensaje) {
    public static DiagnosticoIa de(Exception error) {
        if (error instanceof RestClientResponseException response) {
            int status = response.getStatusCode().value();
            return switch (status) {
                case 402 -> new DiagnosticoIa("CREDITOS_AGOTADOS", status,
                    "El proveedor de IA requiere saldo o créditos de facturación (HTTP 402). Revisa el proyecto asociado a la clave en Google AI Studio. Reintenta solo después de resolver la configuración de facturación o seleccionar un proyecto con nivel gratuito disponible.");
                case 401, 403 -> new DiagnosticoIa("ACCESO_DENEGADO", status,
                    "El proveedor de IA rechazó la clave o sus permisos. Solicita al administrador revisar el acceso al modelo.");
                case 404 -> new DiagnosticoIa("MODELO_NO_DISPONIBLE", status,
                    "El modelo de IA configurado no está disponible para este proyecto. Revisa el modelo en el backend.");
                case 429 -> new DiagnosticoIa("CUOTA_AGOTADA", status,
                    "Se alcanzó la cuota o el límite de solicitudes del proveedor de IA (HTTP 429). Revisa los límites del proyecto antes de reintentar.");
                case 400 -> new DiagnosticoIa("SOLICITUD_RECHAZADA", status,
                    "El proveedor de IA rechazó el formato o los parámetros del análisis (HTTP 400). Solicita al administrador revisar la integración.");
                default -> new DiagnosticoIa("ERROR_HTTP_PROVEEDOR", status,
                    "El proveedor de IA no pudo atender el análisis (HTTP " + status + "). Puedes continuar manualmente.");
            };
        }
        if (error instanceof ResourceAccessException)
            return new DiagnosticoIa("CONEXION_PROVEEDOR", 0,
                "No se pudo conectar con el proveedor de IA o se agotó el tiempo de espera. Revisa la conectividad del servicio.");
        if (error instanceof IllegalStateException) {
            String code = error.getMessage();
            if ("RESPUESTA_INCOMPLETA".equals(code)) return new DiagnosticoIa(code, 0,
                "El proveedor devolvió una respuesta incompleta o bloqueada. El análisis no se guardó como completado; continúa manualmente o solicita revisar los límites del modelo.");
            if ("RESPUESTA_RECHAZADA".equals(code)) return new DiagnosticoIa(code, 0,
                "El proveedor bloqueó la respuesta del análisis. Continúa con la revisión manual.");
            if ("MODELO_CAMBIO".equals(code)) return new DiagnosticoIa(code, 0,
                "El proveedor o modelo cambió desde la solicitud. Restaura la configuración original antes de reintentar.");
        }
        return new DiagnosticoIa("ERROR_ANALISIS", 0,
            "No se pudo completar el análisis. Solicita al administrador revisar el diagnóstico del servicio o continúa manualmente.");
    }
}
