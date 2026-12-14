package pe.edu.untels.practia.evaluacion.interfaces.rest;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pe.edu.untels.practia.evaluacion.application.usecase.ConsultarSeguimientoInformeUseCase;
@RestController
public class SeguimientoInformeController {
    private final ConsultarSeguimientoInformeUseCase caso;
    public SeguimientoInformeController(ConsultarSeguimientoInformeUseCase c){caso=c;}
    @GetMapping("/api/evaluacion/estudiante/expedientes/{id}/seguimiento")
    public ResponseEntity<ConsultarSeguimientoInformeUseCase.Detalle> consultar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){var c=EnvioInformeController.contexto(jwt,"ESTUDIANTE");return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(caso.consultar(id,c.actor(),c.escuela()));}
}
