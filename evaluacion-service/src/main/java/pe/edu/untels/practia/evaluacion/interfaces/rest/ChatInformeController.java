package pe.edu.untels.practia.evaluacion.interfaces.rest;
import java.util.UUID;import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;import org.springframework.web.bind.annotation.*;
import pe.edu.untels.practia.evaluacion.application.usecase.*;
@RestController @RequestMapping("/api/evaluacion/chat")
public class ChatInformeController {
 private final ChatInformeUseCase caso;public ChatInformeController(ChatInformeUseCase c){caso=c;}
 private ChatInformeUseCase.Contexto contexto(Jwt jwt){String rol=jwt.getClaimAsStringList("roles").contains("DOCENTE")?"DOCENTE":"ESTUDIANTE";var c=EnvioInformeController.contexto(jwt,rol);return new ChatInformeUseCase.Contexto(c.actor(),c.escuela(),rol.equals("DOCENTE"));}
 @GetMapping public ResponseEntity<ChatInformeUseCase.Conversaciones> listar(@AuthenticationPrincipal Jwt jwt,@RequestParam(defaultValue="0") int pagina,@RequestParam(defaultValue="20") int tamanio){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(caso.listar(contexto(jwt),pagina,tamanio));}
 @GetMapping("/expedientes/{id}") public ResponseEntity<ChatInformeUseCase.Historial> consultar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@RequestParam(required=false) Long despues,@RequestParam(required=false) Long antes){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(caso.consultar(contexto(jwt),id,despues,antes));}
 @PostMapping("/expedientes/{id}/mensajes") public ResponseEntity<ChatInformeUseCase.Resultado> enviar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@RequestBody ChatInformeUseCase.Comando cmd){var r=caso.enviar(contexto(jwt),id,cmd);return ResponseEntity.status(r.nuevo()?201:200).cacheControl(CacheControl.noStore()).body(r);}
}
