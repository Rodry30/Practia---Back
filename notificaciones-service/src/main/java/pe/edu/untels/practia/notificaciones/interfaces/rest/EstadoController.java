package pe.edu.untels.practia.notificaciones.interfaces.rest;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/notificaciones")
public class EstadoController {
    @GetMapping("/estado")
    public Map<String, String> estado() { return Map.of("servicio", "notificaciones-service", "estado", "BASE_DISPONIBLE", "alcance", "Estructura inicial; casos de negocio pendientes"); }
}
