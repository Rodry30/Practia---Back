package pe.edu.untels.practia.expedientes.interfaces.rest;
import java.util.*;import org.springframework.web.bind.annotation.*;import org.springframework.http.*;import org.springframework.security.core.annotation.AuthenticationPrincipal;import org.springframework.security.oauth2.jwt.Jwt;import pe.edu.untels.practia.expedientes.application.usecase.*;
@RestController @RequestMapping("/api/expedientes/referencias") public class ReferenciasTramiteController {
 private final ConsultarReferenciasTramite caso;public ReferenciasTramiteController(ConsultarReferenciasTramite c){caso=c;}
 public record Consulta(List<UUID> ids){}
 @PostMapping public ResponseEntity<Map<String,Object>> consultar(@AuthenticationPrincipal Jwt j,@RequestBody Consulta c){try{var roles=j.getClaimAsStringList("roles");if(roles==null||roles.size()!=1||c==null)throw new IllegalArgumentException();var ctx=new ConsultarReferenciasTramite.Contexto(UUID.fromString(j.getSubject()),UUID.fromString(j.getClaimAsString("escuela_id")),roles.getFirst(),j.getTokenValue());return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of("referencias",caso.consultar(ctx,c.ids())));}catch(IllegalArgumentException|NullPointerException e){throw new SolicitudException(400,"REFERENCIAS_INVALIDAS","Revisa los expedientes de la consulta.");}}
}
