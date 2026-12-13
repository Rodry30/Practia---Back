package pe.edu.untels.practia.evaluacion.interfaces.rest;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pe.edu.untels.practia.evaluacion.application.usecase.FormalizarObservacionesUseCase;
@RestController @RequestMapping("/api/evaluacion/comision/expedientes/{expedienteId}/formalizacion")
public class FormalizacionObservacionesController {
 private final FormalizarObservacionesUseCase caso;public FormalizacionObservacionesController(FormalizarObservacionesUseCase c){caso=c;}
 private FormalizarObservacionesUseCase.Contexto ctx(Jwt jwt){var c=EnvioInformeController.contexto(jwt,"COMISION");return new FormalizarObservacionesUseCase.Contexto(c.actor(),c.escuela());}
 @GetMapping public ResponseEntity<FormalizarObservacionesUseCase.Consulta> consultar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID expedienteId){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(caso.consultar(ctx(jwt),expedienteId));}
 @PostMapping public ResponseEntity<FormalizarObservacionesUseCase.Resultado> formalizar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID expedienteId,@RequestBody FormalizarObservacionesUseCase.Comando cmd){var r=caso.ejecutar(ctx(jwt),expedienteId,cmd);return ResponseEntity.status(r.nuevo()?201:200).cacheControl(CacheControl.noStore()).body(r);}
}
