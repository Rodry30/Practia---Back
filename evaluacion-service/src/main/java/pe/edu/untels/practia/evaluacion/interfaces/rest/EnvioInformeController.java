package pe.edu.untels.practia.evaluacion.interfaces.rest;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pe.edu.untels.practia.evaluacion.application.usecase.*;
@RestController @RequestMapping("/api/evaluacion/comision/expedientes/{expedienteId}/envio")
public class EnvioInformeController {
 private final EnviarInformeUseCase caso;public EnvioInformeController(EnviarInformeUseCase c){caso=c;}
 static EnviarInformeUseCase.Contexto contexto(Jwt jwt,String rol){try{if(jwt==null||!jwt.getClaimAsStringList("roles").contains(rol))throw new IllegalArgumentException();return new EnviarInformeUseCase.Contexto(UUID.fromString(jwt.getSubject()),UUID.fromString(jwt.getClaimAsString("escuela_id")));}catch(IllegalArgumentException|NullPointerException e){throw new AsignacionException(403,"SIN_ACCESO","Tu cuenta no tiene acceso a esta operación.");}}
 @GetMapping public ResponseEntity<EnviarInformeUseCase.Consulta> consultar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID expedienteId){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(caso.consultar(contexto(jwt,"COMISION"),expedienteId,jwt.getTokenValue()));}
 @PostMapping public ResponseEntity<EnviarInformeUseCase.Resultado> enviar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID expedienteId,@RequestBody EnviarInformeUseCase.Comando cmd){var r=caso.ejecutar(contexto(jwt,"COMISION"),expedienteId,jwt.getTokenValue(),cmd);return ResponseEntity.status(r.nuevo()?201:200).cacheControl(CacheControl.noStore()).body(r);}
}
