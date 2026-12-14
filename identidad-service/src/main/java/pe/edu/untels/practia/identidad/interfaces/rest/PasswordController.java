package pe.edu.untels.practia.identidad.interfaces.rest;
import java.util.*;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;import org.springframework.security.oauth2.jwt.Jwt;
import pe.edu.untels.practia.identidad.application.usecase.GestionUsuariosUseCase;
@RestController public class PasswordController {
 private final GestionUsuariosUseCase caso;public PasswordController(GestionUsuariosUseCase c){caso=c;}
 public record Cambio(String actual,String nueva){}
 @PostMapping("/api/auth/password") public ResponseEntity<Void> cambiar(@AuthenticationPrincipal Jwt jwt,@RequestBody Cambio cmd){Number v=jwt.getClaim("version_token");caso.cambiarPassword(UUID.fromString(jwt.getSubject()),v==null?0:v.longValue(),cmd.actual(),cmd.nueva());return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();}
 @GetMapping("/api/auth/sesion") public ResponseEntity<Map<String,Boolean>> sesion(@AuthenticationPrincipal Jwt jwt){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of("cambiarPassword",Boolean.TRUE.equals(jwt.getClaim("cambiar_password"))));}
}
