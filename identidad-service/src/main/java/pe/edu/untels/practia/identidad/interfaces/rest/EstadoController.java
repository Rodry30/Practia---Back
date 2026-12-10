package pe.edu.untels.practia.identidad.interfaces.rest;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/identidad")
public class EstadoController {
    @GetMapping("/estado")
    public Map<String, String> estado() { return Map.of("servicio", "identidad-service", "estado", "BASE_DISPONIBLE", "alcance", "Estructura inicial; casos de negocio pendientes"); }
}
