package pe.edu.untels.practia.expedientes.interfaces.rest;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pe.edu.untels.practia.expedientes.application.usecase.ConsultarSeguimientoSolicitudUseCase;
@RestController
public class SeguimientoSolicitudController {
    private final ConsultarSeguimientoSolicitudUseCase caso;
    public SeguimientoSolicitudController(ConsultarSeguimientoSolicitudUseCase c){caso=c;}
    @GetMapping("/api/expedientes/solicitudes")
    public ResponseEntity<ConsultarSeguimientoSolicitudUseCase.Pagina> listar(@AuthenticationPrincipal Jwt jwt,@RequestParam(defaultValue="0") int pagina,@RequestParam(defaultValue="20") int tamanio){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(caso.listar(SolicitudesController.contexto(jwt),pagina,tamanio));}
    @GetMapping("/api/expedientes/solicitudes/{id}/seguimiento")
    public ResponseEntity<ConsultarSeguimientoSolicitudUseCase.Detalle> consultar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(caso.consultar(SolicitudesController.contexto(jwt),id));}
}
