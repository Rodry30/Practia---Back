package pe.edu.untels.practia.identidad.interfaces.rest;
import java.util.*;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;import org.springframework.security.oauth2.jwt.Jwt;
import pe.edu.untels.practia.identidad.application.usecase.RegistrarEstudianteUseCase;
import pe.edu.untels.practia.identidad.application.port.GestionUsuariosPort;
@RestController @RequestMapping("/api/auth/registro")
public class RegistroEstudianteController {
 private final RegistrarEstudianteUseCase caso;private final GestionUsuariosPort repo;
 public RegistroEstudianteController(RegistrarEstudianteUseCase c,GestionUsuariosPort r){caso=c;repo=r;}
 @GetMapping("/escuelas") public ResponseEntity<List<GestionUsuariosPort.Escuela>> escuelas(){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(repo.escuelas());}
 @PostMapping("/estudiantes") public ResponseEntity<RegistrarEstudianteUseCase.Recibo> registrar(@AuthenticationPrincipal Jwt jwt,@RequestBody RegistrarEstudianteUseCase.Comando cmd){UUID admin=null;if(jwt!=null){String origen=jwt.getClaimAsString("administrador_id");if(origen!=null)admin=UUID.fromString(origen);else if(jwt.getClaimAsStringList("roles").contains("ADMINISTRADOR"))admin=UUID.fromString(jwt.getSubject());}var r=caso.ejecutar(cmd,admin);return ResponseEntity.status(r.nuevo()?201:200).cacheControl(CacheControl.noStore()).body(r);}
}
