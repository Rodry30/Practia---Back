package pe.edu.untels.practia.notificaciones.interfaces.rest;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/notificaciones")
public class EstadoController {
    @GetMapping("/estado")
    public Map<String, String> estado() { return Map.of("servicio", "notificaciones-service", "estado", "AVISOS_INTERNOS", "alcance", "Bandeja, contador y lectura por usuario y Escuela; correo pendiente"); }
}
