package pe.edu.untels.practia.evaluacion.interfaces.rest;
import java.util.UUID;import org.springframework.http.*;import org.springframework.security.core.annotation.AuthenticationPrincipal;import org.springframework.security.oauth2.jwt.Jwt;import org.springframework.web.bind.annotation.*;import pe.edu.untels.practia.evaluacion.application.usecase.*;
@RestController @RequestMapping("/api/evaluacion/docente/informes/{informeId}/conformidad")
public class ConformidadInformeController {
 private final DarConformidadUseCase caso;public ConformidadInformeController(DarConformidadUseCase c){caso=c;}
 @PostMapping public ResponseEntity<RevisarInformeUseCase.Resultado> registrar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID informeId,@RequestBody DarConformidadUseCase.Comando cmd){var c=EnvioInformeController.contexto(jwt,"DOCENTE");var r=caso.ejecutar(new DarConformidadUseCase.Contexto(c.actor(),c.escuela()),informeId,cmd);return ResponseEntity.status(r.nuevo()?201:200).cacheControl(CacheControl.noStore()).body(r);}
}
