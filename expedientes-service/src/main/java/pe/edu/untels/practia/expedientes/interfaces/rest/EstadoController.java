package pe.edu.untels.practia.expedientes.interfaces.rest;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/expedientes")
public class EstadoController {
    @GetMapping("/estado")
    public Map<String, String> estado() { return Map.of("servicio", "expedientes-service", "estado", "BASE_DISPONIBLE", "alcance", "Estructura inicial; casos de negocio pendientes"); }
}
