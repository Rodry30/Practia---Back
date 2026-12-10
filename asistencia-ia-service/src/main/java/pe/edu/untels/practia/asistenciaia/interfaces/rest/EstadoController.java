package pe.edu.untels.practia.asistenciaia.interfaces.rest;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/asistencia-ia")
public class EstadoController {
    @GetMapping("/estado")
    public Map<String, String> estado() { return Map.of("servicio", "asistencia-ia-service", "estado", "BASE_DISPONIBLE", "alcance", "Estructura inicial; casos de negocio pendientes"); }
}
